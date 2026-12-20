const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";
const ADMIN_UID = "admin_uid_789";
const ADMIN_EMAIL = "chauhanjignesh8320@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validUserPayload(uid, callsign, gmail, payHandle, referralCode) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    callsign,
    gmail,
    payHandle,
    coins: 0,
    totalCoinsEarned: 0,
    dailyStreak: 0,
    lastCheckInEpochDay: -1,
    referralCode,
    referralClaimed: false,
    importanceNoticeEnabled: true,
    lastNotificationsReadAtMs: 0,
    createdAt: now,
    updatedAt: now,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot read or write any CoinPay collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("pay_handles").where("visible", "==", true).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("coin_transfers").where("senderUid", "==", ALICE_UID).get());
});

test("Signup, PII isolation & pay_handles directory", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@gmail.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@gmail.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID, "Alice", "alice@gmail.com", "alice_123", "PAY-1111"))
  );
  await assertSucceeds(
    aliceDb.collection("pay_handles").doc("alice_123").set({
      handle: "alice_123",
      ownerUid: ALICE_UID,
      displayName: "Alice",
      visible: true,
      createdAt: now,
    })
  );

  // Inflated signup coins rejected
  const inflated = validUserPayload(BOB_UID, "Bob", "bob@gmail.com", "bob_456", "PAY-2222");
  inflated.coins = 500;
  await assertFails(bobDb.collection("users").doc(BOB_UID).set(inflated));

  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).set(validUserPayload(BOB_UID, "Bob", "bob@gmail.com", "bob_456", "PAY-2222"))
  );

  // Bob CANNOT read Alice's private user doc or list users
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());

  // Bob CAN list public visible pay_handles (no Gmail exposed)
  await assertSucceeds(bobDb.collection("pay_handles").where("visible", "==", true).get());
  await assertSucceeds(bobDb.collection("pay_handles").doc("alice_123").get());
  await assertFails(bobDb.collection("pay_handles").get());
});

test("Peer-to-Peer Coin Transfer with atomic deduction, cashback, privacy, and claim-once", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@gmail.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@gmail.com", email_verified: true }).firestore();
  const carolDb = testEnv.authenticatedContext("carol_uid_999", { email: "carol@gmail.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID, "Alice", "alice@gmail.com", "alice_123", "PAY-1111"))
  );
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).set(validUserPayload(BOB_UID, "Bob", "bob@gmail.com", "bob_456", "PAY-2222"))
  );

  // Admin seeds Alice with 500 Coins
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).update({
      coins: 500,
      totalCoinsEarned: 500,
      updatedAt: now,
    })
  );

  // Reject creating transfer without deducting sender coins
  await assertFails(
    aliceDb.collection("coin_transfers").doc("t_no_deduct").set({
      senderUid: ALICE_UID,
      senderName: "Alice",
      senderHandle: "alice_123",
      receiverUid: BOB_UID,
      receiverName: "Bob",
      receiverHandle: "bob_456",
      amount: 100,
      cashbackCoins: 5,
      note: "Lunch",
      claimedByReceiver: false,
      createdAt: now,
    })
  );

  // Reject self-transfer
  const selfBatch = aliceDb.batch();
  selfBatch.update(aliceDb.collection("users").doc(ALICE_UID), { coins: 405, totalCoinsEarned: 505, updatedAt: now });
  selfBatch.set(aliceDb.collection("coin_transfers").doc("t_self"), {
    senderUid: ALICE_UID,
    senderName: "Alice",
    senderHandle: "alice_123",
    receiverUid: ALICE_UID,
    receiverName: "Alice",
    receiverHandle: "alice_123",
    amount: 100,
    cashbackCoins: 5,
    note: "Self",
    claimedByReceiver: false,
    createdAt: now,
  });
  await assertFails(selfBatch.commit());

  // Valid atomic P2P Coin transfer: Alice sends 200 Coins to Bob and earns +10 cashback Coins
  const sendBatch = aliceDb.batch();
  sendBatch.update(aliceDb.collection("users").doc(ALICE_UID), {
    coins: 310, // 500 - 200 + 10
    totalCoinsEarned: 510,
    updatedAt: now,
  });
  sendBatch.set(aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_send_1"), {
    userId: ALICE_UID,
    title: "Sent to Bob (@bob_456)",
    amount: 200,
    earn: false,
    createdAt: now,
  });
  sendBatch.set(aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_cb_1"), {
    userId: ALICE_UID,
    title: "Transfer Cashback Reward",
    amount: 10,
    earn: true,
    createdAt: now,
  });
  sendBatch.set(aliceDb.collection("coin_transfers").doc("t_valid_1"), {
    senderUid: ALICE_UID,
    senderName: "Alice",
    senderHandle: "alice_123",
    receiverUid: BOB_UID,
    receiverName: "Bob",
    receiverHandle: "bob_456",
    amount: 200,
    cashbackCoins: 10,
    note: "Dinner split",
    claimedByReceiver: false,
    createdAt: now,
  });
  await assertSucceeds(sendBatch.commit());

  // Scoped queries succeed; third-party read fails
  await assertSucceeds(aliceDb.collection("coin_transfers").where("senderUid", "==", ALICE_UID).get());
  await assertSucceeds(bobDb.collection("coin_transfers").where("receiverUid", "==", BOB_UID).get());
  await assertFails(carolDb.collection("coin_transfers").doc("t_valid_1").get());

  // Alice cannot mark Bob's incoming transfer claimed
  await assertFails(
    aliceDb.collection("coin_transfers").doc("t_valid_1").update({ claimedByReceiver: true })
  );

  // Bob claims his 200 Coins atomically once
  const claimBatch = bobDb.batch();
  claimBatch.update(bobDb.collection("users").doc(BOB_UID), {
    coins: 200,
    totalCoinsEarned: 200,
    updatedAt: now,
  });
  claimBatch.update(bobDb.collection("coin_transfers").doc("t_valid_1"), {
    claimedByReceiver: true,
  });
  claimBatch.set(bobDb.collection("users").doc(BOB_UID).collection("transactions").doc("tx_recv_1"), {
    userId: BOB_UID,
    title: "Received from Alice (@alice_123)",
    amount: 200,
    earn: true,
    createdAt: now,
  });
  await assertSucceeds(claimBatch.commit());

  // Re-claiming same transfer fails
  await assertFails(
    bobDb.collection("coin_transfers").doc("t_valid_1").update({ claimedByReceiver: true })
  );
});

test("50-Coin Referral System & 10 Coins = 1 INR UPI Redeem System", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@gmail.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@gmail.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID, "Alice", "alice@gmail.com", "alice_123", "PAY-1111"))
  );
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).set(validUserPayload(BOB_UID, "Bob", "bob@gmail.com", "bob_456", "PAY-2222"))
  );
  await assertSucceeds(
    aliceDb.collection("referral_codes").doc("PAY-1111").set({
      code: "PAY-1111",
      ownerUid: ALICE_UID,
      ownerCallsign: "Alice",
      visible: true,
      createdAt: now,
    })
  );

  // Bob redeems Alice's referral code -> +50 Coins reward created for Alice
  await assertSucceeds(
    bobDb.collection("users").doc(ALICE_UID).collection("referral_rewards").doc(BOB_UID).set({
      referrerUid: ALICE_UID,
      referredUid: BOB_UID,
      referredCallsign: "Bob",
      codeUsed: "PAY-1111",
      rewardCoins: 50,
      claimedByReferrer: false,
      createdAt: now,
    })
  );

  // Admin gives Alice 1000 Coins, Alice redeems ₹100 (1000 Coins)
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).update({
      coins: 1000,
      totalCoinsEarned: 1000,
      updatedAt: now,
    })
  );
  const upiBatch = aliceDb.batch();
  upiBatch.update(aliceDb.collection("users").doc(ALICE_UID), { coins: 0, updatedAt: now });
  upiBatch.set(aliceDb.collection("upi_redeems").doc("r1"), {
    userId: ALICE_UID,
    callsign: "Alice",
    gmail: "alice@gmail.com",
    upiId: "alice@ybl",
    amountInr: 100,
    coinsDeducted: 1000,
    status: "PENDING",
    adminNote: "",
    createdAt: now,
    updatedAt: now,
  });
  await assertSucceeds(upiBatch.commit());
  await assertSucceeds(adminDb.collection("upi_redeems").doc("r1").update({
    status: "PAID",
    adminNote: "Paid via UPI",
    updatedAt: now,
  }));
});

test("Bank Account PII isolation & Admin-only Coin Awarding on Shop Payment / Recharge", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@gmail.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@gmail.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID, "Alice", "alice@gmail.com", "alice_123", "PAY-1111"))
  );
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).set(validUserPayload(BOB_UID, "Bob", "bob@gmail.com", "bob_456", "PAY-2222"))
  );

  // Alice adds her Bank Account
  await assertSucceeds(
    aliceDb.collection("bank_accounts").doc(ALICE_UID).set({
      userId: ALICE_UID,
      accountHolderName: "Alice Patel",
      bankName: "State Bank of India",
      accountNumber: "123456789012",
      ifscCode: "SBIN0001234",
      upiId: "alice@okaxis",
      phoneNumber: "9876543210",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bank Account PII isolation: Bob CANNOT read Alice's bank account or list bank_accounts
  await assertFails(bobDb.collection("bank_accounts").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("bank_accounts").get());
  // Admin CAN read bank accounts
  await assertSucceeds(adminDb.collection("bank_accounts").doc(ALICE_UID).get());

  // Unlinked user (Bob) CANNOT submit shop_payments
  await assertFails(
    bobDb.collection("shop_payments").doc("CP_NO_BANK").set({
      userId: BOB_UID,
      callsign: "Bob",
      gmail: "bob@gmail.com",
      shopName: "Store",
      shopUpiId: "store@okaxis",
      amountInr: 100,
      rewardCoins: 10,
      txnRef: "CP_NO_BANK",
      upiResponseStatus: "SUBMITTED",
      utrRef: "",
      status: "PENDING",
      adminNote: "",
      requestType: "SHOP_PAYMENT",
      bankSummary: "",
      targetInfo: "store@okaxis",
      createdAt: now,
      updatedAt: now,
    })
  );

  // User CANNOT fake CREDITED without UPI SUCCESS
  const fakeBatch = aliceDb.batch();
  fakeBatch.set(aliceDb.collection("shop_payments").doc("CP_FAKE"), {
    userId: ALICE_UID,
    callsign: "Alice",
    gmail: "alice@gmail.com",
    shopName: "Kirana Store",
    shopUpiId: "kirana@okaxis",
    amountInr: 100,
    rewardCoins: 10,
    txnRef: "CP_FAKE",
    upiResponseStatus: "SUBMITTED",
    utrRef: "UTR123",
    status: "CREDITED",
    adminNote: "",
    requestType: "SHOP_PAYMENT",
    bankSummary: "SBI ••9012",
    targetInfo: "kirana@okaxis",
    createdAt: now,
    updatedAt: now,
  });
  fakeBatch.update(aliceDb.collection("users").doc(ALICE_UID), {
    coins: 10,
    totalCoinsEarned: 10,
    updatedAt: now,
  });
  await assertFails(fakeBatch.commit());

  // User CANNOT inflate rewardCoins beyond 1 Coin per ₹10
  const inflatedBatch = aliceDb.batch();
  inflatedBatch.set(aliceDb.collection("shop_payments").doc("CP_INF"), {
    userId: ALICE_UID,
    callsign: "Alice",
    gmail: "alice@gmail.com",
    shopName: "Kirana Store",
    shopUpiId: "kirana@okaxis",
    amountInr: 100,
    rewardCoins: 100,
    txnRef: "CP_INF",
    upiResponseStatus: "SUCCESS",
    utrRef: "UTR999",
    status: "CREDITED",
    adminNote: "",
    requestType: "SHOP_PAYMENT",
    bankSummary: "SBI ••9012",
    targetInfo: "kirana@okaxis",
    createdAt: now,
    updatedAt: now,
  });
  inflatedBatch.update(aliceDb.collection("users").doc(ALICE_UID), {
    coins: 100,
    totalCoinsEarned: 100,
    updatedAt: now,
  });
  await assertFails(inflatedBatch.commit());

  // Valid instant Coins on verified UPI SUCCESS with linked Bank Account (₹100 -> +10 Coins atomically)
  const instantBatch = aliceDb.batch();
  instantBatch.set(aliceDb.collection("shop_payments").doc("CP_INSTANT"), {
    userId: ALICE_UID,
    callsign: "Alice",
    gmail: "alice@gmail.com",
    shopName: "Kirana Store",
    shopUpiId: "kirana@okaxis",
    amountInr: 100,
    rewardCoins: 10,
    txnRef: "CP_INSTANT",
    upiResponseStatus: "SUCCESS",
    utrRef: "UTR456",
    status: "CREDITED",
    adminNote: "",
    requestType: "SHOP_PAYMENT",
    bankSummary: "State Bank of India ••9012",
    targetInfo: "kirana@okaxis",
    createdAt: now,
    updatedAt: now,
  });
  instantBatch.update(aliceDb.collection("users").doc(ALICE_UID), {
    coins: 10,
    totalCoinsEarned: 10,
    updatedAt: now,
  });
  await assertSucceeds(instantBatch.commit());

  // Valid Recharge request submitted as PENDING (awaiting Admin approval)
  await assertSucceeds(
    aliceDb.collection("shop_payments").doc("CP_RECH1").set({
      userId: ALICE_UID,
      callsign: "Alice",
      gmail: "alice@gmail.com",
      shopName: "Jio Recharge",
      shopUpiId: "",
      amountInr: 299,
      rewardCoins: 29,
      txnRef: "CP_RECH1",
      upiResponseStatus: "SUBMITTED",
      utrRef: "435612349876",
      status: "PENDING",
      adminNote: "",
      requestType: "RECHARGE",
      bankSummary: "State Bank of India ••9012",
      targetInfo: "9876543210 • Jio",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob cannot approve Alice's request or read it
  await assertFails(bobDb.collection("shop_payments").doc("CP_RECH1").get());
  await assertFails(bobDb.collection("shop_payments").doc("CP_RECH1").update({
    status: "CREDITED",
    rewardCoins: 50,
    adminNote: "hacked",
    updatedAt: now,
  }));

  // Admin approves & awards custom 50 Coins atomically
  const approveBatch = adminDb.batch();
  approveBatch.update(adminDb.collection("shop_payments").doc("CP_RECH1"), {
    status: "CREDITED",
    rewardCoins: 50,
    adminNote: "Verified • +50 Coins by Admin",
    updatedAt: now,
  });
  approveBatch.update(adminDb.collection("users").doc(ALICE_UID), {
    coins: 60,
    totalCoinsEarned: 60,
    updatedAt: now,
  });
  await assertSucceeds(approveBatch.commit());
});

test("Admin-only app_config/games control: players can read, only Admin can write", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@gmail.com", email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const now = new Date(Date.now() - 1000);

  const validConfig = {
    maintenanceMode: false,
    disabledGames: ["vip_table", "lucky_gems"],
    tickerMessage: "Weekend Bonus Event Live!",
    starterChips: 1500,
    refillChips: 600,
    updatedBy: ADMIN_UID,
    updatedAt: now,
  };

  // Unauthenticated cannot read or write
  await assertFails(unauthDb.collection("app_config").doc("games").get());
  await assertFails(unauthDb.collection("app_config").doc("games").set(validConfig));

  // Regular player cannot write
  await assertFails(aliceDb.collection("app_config").doc("games").set({ ...validConfig, updatedBy: ALICE_UID }));

  // Admin can write valid config
  await assertSucceeds(adminDb.collection("app_config").doc("games").set(validConfig));

  // Invalid bonus cap rejected even for Admin
  await assertFails(adminDb.collection("app_config").doc("games").set({ ...validConfig, starterChips: 99999 }));

  // Signed-in player CAN read live config
  await assertSucceeds(aliceDb.collection("app_config").doc("games").get());
});

test("Admin-only app_config/ads control: players can read, only Admin can write", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@gmail.com", email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const now = new Date(Date.now() - 1000);

  const validAdConfig = {
    adsEnabled: true,
    bannerEnabled: true,
    interstitialEnabled: true,
    rewardedEnabled: true,
    bannerAdUnitId: "ca-app-pub-3940256099942544/6300978111",
    interstitialAdUnitId: "ca-app-pub-3940256099942544/1033173712",
    rewardedAdUnitId: "ca-app-pub-3940256099942544/5224354917",
    rewardChipsPerAd: 250,
    interstitialEveryRounds: 3,
    updatedBy: ADMIN_UID,
    updatedAt: now,
  };

  await assertFails(unauthDb.collection("app_config").doc("ads").get());
  await assertFails(aliceDb.collection("app_config").doc("ads").set({ ...validAdConfig, updatedBy: ALICE_UID }));
  await assertFails(adminDb.collection("app_config").doc("ads").set({ ...validAdConfig, rewardChipsPerAd: 99999 }));
  await assertSucceeds(adminDb.collection("app_config").doc("ads").set(validAdConfig));
  await assertSucceeds(aliceDb.collection("app_config").doc("ads").get());
});



