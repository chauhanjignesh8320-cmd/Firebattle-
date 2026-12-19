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

test("Shop UPI Payment reward coins, anti-inflation cap, privacy & admin review", async () => {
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

  // Reject inflated rewardCoins (> amountInr / 10)
  const inflatedBatch = aliceDb.batch();
  inflatedBatch.update(aliceDb.collection("users").doc(ALICE_UID), { coins: 50, totalCoinsEarned: 50, updatedAt: now });
  inflatedBatch.set(aliceDb.collection("shop_payments").doc("CP_BAD1"), {
    userId: ALICE_UID,
    callsign: "Alice",
    gmail: "alice@gmail.com",
    shopName: "Kirana Store",
    shopUpiId: "kirana@okaxis",
    amountInr: 100,
    rewardCoins: 50,
    txnRef: "CP_BAD1",
    upiResponseStatus: "SUCCESS",
    utrRef: "UTR123",
    status: "CREDITED",
    adminNote: "",
    createdAt: now,
    updatedAt: now,
  });
  await assertFails(inflatedBatch.commit());

  // Valid verified UPI payment: ₹250 -> +25 Coins instant reward
  const validBatch = aliceDb.batch();
  validBatch.update(aliceDb.collection("users").doc(ALICE_UID), { coins: 25, totalCoinsEarned: 25, updatedAt: now });
  validBatch.set(aliceDb.collection("shop_payments").doc("CP_OK1"), {
    userId: ALICE_UID,
    callsign: "Alice",
    gmail: "alice@gmail.com",
    shopName: "Shree Kirana",
    shopUpiId: "shreekirana@okicici",
    amountInr: 250,
    rewardCoins: 25,
    txnRef: "CP_OK1",
    upiResponseStatus: "SUCCESS",
    utrRef: "4321987654",
    status: "CREDITED",
    adminNote: "",
    createdAt: now,
    updatedAt: now,
  });
  await assertSucceeds(validBatch.commit());

  // Privacy: Bob cannot read Alice's shop payment; Alice can query her own
  await assertFails(bobDb.collection("shop_payments").doc("CP_OK1").get());
  await assertSucceeds(aliceDb.collection("shop_payments").where("userId", "==", ALICE_UID).get());

  // Pending submission when UPI app didn't return status bundle
  await assertSucceeds(
    bobDb.collection("shop_payments").doc("CP_PEND1").set({
      userId: BOB_UID,
      callsign: "Bob",
      gmail: "bob@gmail.com",
      shopName: "Tea Stall",
      shopUpiId: "teastall@ybl",
      amountInr: 100,
      rewardCoins: 10,
      txnRef: "CP_PEND1",
      upiResponseStatus: "SUBMITTED",
      utrRef: "UTR9988",
      status: "PENDING",
      adminNote: "",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Admin approves Bob's pending payment & credits +10 Coins
  const approveBatch = adminDb.batch();
  approveBatch.update(adminDb.collection("shop_payments").doc("CP_PEND1"), {
    status: "CREDITED",
    adminNote: "Verified",
    updatedAt: now,
  });
  approveBatch.update(adminDb.collection("users").doc(BOB_UID), {
    coins: 10,
    totalCoinsEarned: 10,
    updatedAt: now,
  });
  await assertSucceeds(approveBatch.commit());

  // Admin can revoke a fake CREDITED payment
  await assertSucceeds(adminDb.collection("shop_payments").doc("CP_OK1").update({
    status: "REJECTED",
    adminNote: "Invalid UTR",
    updatedAt: now,
  }));
});

