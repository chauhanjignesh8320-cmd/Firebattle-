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

function validUserPayload(uid, callsign, gmail) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    callsign,
    gmail,
    gameUid: "",
    coins: 0,
    totalCoinsEarned: 0,
    xp: 0,
    wins: 0,
    matchesPlayed: 0,
    bestWave: 0,
    totalKills: 0,
    dailyStreak: 0,
    lastCheckInEpochDay: -1,
    lastSpinEpochDay: -1,
    equippedSkinId: "skin_ember",
    blasterLevel: 1,
    shieldLevel: 1,
    magnetLevel: 1,
    referralCode: "FIRE-1234",
    referralClaimed: false,
    importanceNoticeEnabled: true,
    lastNotificationsReadAtMs: 0,
    createdAt: now,
    updatedAt: now,
  };
}

function validMatchPayload(createdBy) {
  const now = new Date(Date.now() - 2000);
  return {
    categoryId: "CLASH_SQUAD",
    title: "Clash Cup #1",
    mapName: "Volcanic Ridge",
    entryFeeCoins: 50,
    prizePoolCoins: 500,
    perKillCoins: 15,
    status: "UPCOMING",
    joinedPlayers: 0,
    maxPlayers: 20,
    arenaModeId: "inferno_blitz",
    visible: true,
    createdBy,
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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("matches").where("visible", "==", true).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID, "Alice", "alice@gmail.com")));
});

test("PII Isolation & Signup Invariants: player creates 0-coin profile, cannot spoof coins, cannot read other user PII", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@gmail.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@gmail.com", email_verified: true }).firestore();

  // Valid Kotlin create payload
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID, "Alice", "alice@gmail.com"))
  );

  // Reject creating profile with pre-loaded coins
  const inflated = validUserPayload(BOB_UID, "Bob", "bob@gmail.com");
  inflated.coins = 9999;
  await assertFails(bobDb.collection("users").doc(BOB_UID).set(inflated));

  // Reject @DocumentId `id` inside map or shadow ghost field
  const withId = validUserPayload(BOB_UID, "Bob", "bob@gmail.com");
  withId.id = BOB_UID;
  await assertFails(bobDb.collection("users").doc(BOB_UID).set(withId));

  // Bob creates valid profile
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).set(validUserPayload(BOB_UID, "Bob", "bob@gmail.com"))
  );

  // Cross-user PII read & user listing denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ callsign: "Hijacked", updatedAt: new Date(Date.now() - 1000) }));

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      callsign: "Future",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Email Spoofing Guard & Admin Coin/Match Control", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@gmail.com", email_verified: true }).firestore();
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID, "Alice", "alice@gmail.com")));

  // Spoofed admin with email_verified = false MUST FAIL
  const spoofAdminDb = testEnv.authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false }).firestore();
  await assertFails(spoofAdminDb.collection("users").get());
  await assertFails(spoofAdminDb.collection("matches").doc("m1").set(validMatchPayload("spoof_uid")));

  // Verified bootstrapped Admin CAN list users, add Coins to Alice, publish match, and send notification
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  await assertSucceeds(adminDb.collection("users").get());
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).update({
      coins: 500,
      totalCoinsEarned: 500,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx1").set({
      userId: ALICE_UID,
      title: "Admin: Bonus",
      amount: 500,
      earn: true,
      createdAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(adminDb.collection("matches").doc("m1").set(validMatchPayload(ADMIN_UID)));
  await assertSucceeds(
    adminDb.collection("notifications").doc("n1").set({
      title: "New Match Live",
      message: "Join Clash Cup #1 now!",
      visible: true,
      createdBy: ADMIN_UID,
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // Regular player CANNOT create matches or notifications or grant self >600 Coins
  await assertFails(aliceDb.collection("matches").doc("m2").set(validMatchPayload(ALICE_UID)));
  await assertFails(
    aliceDb.collection("notifications").doc("n2").set({
      title: "Fake",
      message: "Spam",
      visible: true,
      createdBy: ALICE_UID,
      createdAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coins: 50000,
      totalCoinsEarned: 50000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Client Query Alignment & Atomic Match Join Guarantee", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@gmail.com", email_verified: true }).firestore();

  await assertSucceeds(adminDb.collection("matches").doc("m1").set(validMatchPayload(ADMIN_UID)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID, "Alice", "alice@gmail.com")));

  // Filtered Kotlin queries succeed
  await assertSucceeds(aliceDb.collection("matches").where("visible", "==", true).get());
  await assertSucceeds(aliceDb.collection("notifications").where("visible", "==", true).get());
  await assertSucceeds(aliceDb.collection("leaderboard").where("visible", "==", true).get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("transactions").get());

  // Unfiltered query on top-level matches fails for regular user
  await assertFails(aliceDb.collection("matches").get());

  // Non-atomic increment of joinedPlayers without creating participant doc MUST FAIL
  await assertFails(
    aliceDb.collection("matches").doc("m1").update({
      joinedPlayers: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Atomic batch join (match increment + participant + joined_matches) SUCCEEDS
  const now = new Date(Date.now() - 1000);
  const batch = aliceDb.batch();
  batch.update(aliceDb.collection("matches").doc("m1"), {
    joinedPlayers: 1,
    updatedAt: now,
  });
  batch.set(aliceDb.collection("matches").doc("m1").collection("participants").doc(ALICE_UID), {
    userId: ALICE_UID,
    callsign: "Alice",
    gameUid: "12345678",
    createdAt: now,
  });
  batch.set(aliceDb.collection("users").doc(ALICE_UID).collection("joined_matches").doc("m1"), {
    userId: ALICE_UID,
    matchId: "m1",
    createdAt: now,
  });
  await assertSucceeds(batch.commit());
});

test("50-Coin Referral System: lookup, cross-user reward, self-referral block, and claim once", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@gmail.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@gmail.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 1000);

  // Alice creates profile & referral code
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID, "Alice", "alice@gmail.com")));
  await assertSucceeds(
    aliceDb.collection("referral_codes").doc("FIRE-1234").set({
      code: "FIRE-1234",
      ownerUid: ALICE_UID,
      ownerCallsign: "Alice",
      visible: true,
      createdAt: now,
    })
  );

  // Bob creates profile
  const bobPayload = validUserPayload(BOB_UID, "Bob", "bob@gmail.com");
  bobPayload.referralCode = "FIRE-5678";
  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).set(bobPayload));

  // Unfiltered listing of referral_codes is denied for non-admin
  await assertFails(bobDb.collection("referral_codes").get());

  // Bob looks up Alice's referral code by ID
  await assertSucceeds(bobDb.collection("referral_codes").doc("FIRE-1234").get());

  // Self-referral must fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("referral_rewards").doc(ALICE_UID).set({
      referrerUid: ALICE_UID,
      referredUid: ALICE_UID,
      referredCallsign: "Alice",
      codeUsed: "FIRE-1234",
      rewardCoins: 50,
      claimedByReferrer: false,
      createdAt: now,
    })
  );

  // Tampered rewardCoins (!= 50) must fail
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("referral_rewards").doc(BOB_UID).set({
      referrerUid: ALICE_UID,
      referredUid: BOB_UID,
      referredCallsign: "Bob",
      codeUsed: "FIRE-1234",
      rewardCoins: 500,
      claimedByReferrer: false,
      createdAt: now,
    })
  );

  // Valid 50-Coin referral reward creation by Bob for Alice succeeds
  await assertSucceeds(
    bobDb.collection("users").doc(ALICE_UID).collection("referral_rewards").doc(BOB_UID).set({
      referrerUid: ALICE_UID,
      referredUid: BOB_UID,
      referredCallsign: "Bob",
      codeUsed: "FIRE-1234",
      rewardCoins: 50,
      claimedByReferrer: false,
      createdAt: now,
    })
  );

  // Bob cannot claim or flip Alice's referral reward
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("referral_rewards").doc(BOB_UID).update({
      claimedByReferrer: true,
    })
  );

  // Alice claims her 50-Coin referral reward once
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("referral_rewards").doc(BOB_UID).update({
      claimedByReferrer: true,
    })
  );

  // Re-claiming same reward fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("referral_rewards").doc(BOB_UID).update({
      claimedByReferrer: true,
    })
  );
});

test("UPI Redeem System (10 Coins = 1 INR): valid atomic redeem, tier/ratio enforcement, privacy, and admin payout/refund", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@gmail.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@gmail.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID, "Alice", "alice@gmail.com")));
  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).set(validUserPayload(BOB_UID, "Bob", "bob@gmail.com")));

  // Admin gives Alice 1500 Coins (worth 150 INR)
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).update({
      coins: 1500,
      totalCoinsEarned: 1500,
      updatedAt: now,
    })
  );

  // Reject creating upi_redeem WITHOUT deducting user coins in the same batch
  await assertFails(
    aliceDb.collection("upi_redeems").doc("r_no_deduct").set({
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
    })
  );

  // Reject unsupported INR tier (e.g. 25 INR)
  const badTierBatch = aliceDb.batch();
  badTierBatch.update(aliceDb.collection("users").doc(ALICE_UID), { coins: 1250, updatedAt: now });
  badTierBatch.set(aliceDb.collection("upi_redeems").doc("r_bad_tier"), {
    userId: ALICE_UID,
    callsign: "Alice",
    gmail: "alice@gmail.com",
    upiId: "alice@ybl",
    amountInr: 25,
    coinsDeducted: 250,
    status: "PENDING",
    adminNote: "",
    createdAt: now,
    updatedAt: now,
  });
  await assertFails(badTierBatch.commit());

  // Reject wrong coin-to-rupee ratio (e.g. 100 INR for 100 Coins instead of 1000)
  const badRatioBatch = aliceDb.batch();
  badRatioBatch.update(aliceDb.collection("users").doc(ALICE_UID), { coins: 1400, updatedAt: now });
  badRatioBatch.set(aliceDb.collection("upi_redeems").doc("r_bad_ratio"), {
    userId: ALICE_UID,
    callsign: "Alice",
    gmail: "alice@gmail.com",
    upiId: "alice@ybl",
    amountInr: 100,
    coinsDeducted: 100,
    status: "PENDING",
    adminNote: "",
    createdAt: now,
    updatedAt: now,
  });
  await assertFails(badRatioBatch.commit());

  // Reject invalid UPI ID format
  const badUpiBatch = aliceDb.batch();
  badUpiBatch.update(aliceDb.collection("users").doc(ALICE_UID), { coins: 1400, updatedAt: now });
  badUpiBatch.set(aliceDb.collection("upi_redeems").doc("r_bad_upi"), {
    userId: ALICE_UID,
    callsign: "Alice",
    gmail: "alice@gmail.com",
    upiId: "not_a_upi_id",
    amountInr: 10,
    coinsDeducted: 100,
    status: "PENDING",
    adminNote: "",
    createdAt: now,
    updatedAt: now,
  });
  await assertFails(badUpiBatch.commit());

  // Valid atomic UPI Redeem: 100 INR = 1000 Coins
  const validBatch = aliceDb.batch();
  validBatch.update(aliceDb.collection("users").doc(ALICE_UID), { coins: 500, updatedAt: now });
  validBatch.set(aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_upi_1"), {
    userId: ALICE_UID,
    title: "UPI Redeem ₹100 (alice@ybl)",
    amount: 1000,
    earn: false,
    createdAt: now,
  });
  validBatch.set(aliceDb.collection("upi_redeems").doc("r_valid_1"), {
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
  await assertSucceeds(validBatch.commit());

  // Alice can list her own UPI redeems; unfiltered query fails for regular user; Bob cannot read Alice's redeem
  await assertSucceeds(aliceDb.collection("upi_redeems").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("upi_redeems").get());
  await assertFails(bobDb.collection("upi_redeems").doc("r_valid_1").get());

  // Player CANNOT self-approve as PAID
  await assertFails(
    aliceDb.collection("upi_redeems").doc("r_valid_1").update({
      status: "PAID",
      adminNote: "Self paid",
      updatedAt: now,
    })
  );

  // Admin can list all redeems and mark PAID
  await assertSucceeds(adminDb.collection("upi_redeems").get());
  await assertSucceeds(
    adminDb.collection("upi_redeems").doc("r_valid_1").update({
      status: "PAID",
      adminNote: "UTR 123456",
      updatedAt: now,
    })
  );

  // Cannot re-update once no longer PENDING
  await assertFails(
    adminDb.collection("upi_redeems").doc("r_valid_1").update({
      status: "REJECTED",
      adminNote: "Late reject",
      updatedAt: now,
    })
  );
});
