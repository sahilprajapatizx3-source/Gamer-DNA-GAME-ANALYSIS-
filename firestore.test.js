const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_player_01";
const BOB_UID = "bob_player_02";
const ADMIN_UID = "admin_user_01";
const ADMIN_EMAIL = "sahilespofficial91@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function nowPast(msAgo = 2000) {
  return new Date(Date.now() - msAgo);
}

function makeInitialPlayer(uid, overrides = {}) {
  const ts = nowPast(5000);
  return {
    userId: uid,
    playerName: "ApexSniper",
    freeFireUid: "123456789",
    bio: "Free Fire MAX rusher",
    avatarData: "",
    bannerData: "preset_crimson",
    profilePublic: true,
    uidVisible: true,
    totalEliminations: 0,
    totalMatches: 0,
    totalWins: 0,
    highestSingleMatchElims: 0,
    kdRatio: 0,
    winRate: 0,
    consistencyScore: 0,
    weeklyImprovement: 0,
    monthlyImprovement: 0,
    performanceScore: 0,
    performanceRank: "UNRANKED",
    level: 1,
    totalXp: 0,
    verifiedDaysCount: 0,
    verifiedPlayer: false,
    eliteBadgeAwarded: false,
    journeyStatus: "NOT_STARTED",
    accountStatus: "ACTIVE",
    badges: [],
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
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
  await assertFails(unauthDb.collection("players").where("profilePublic", "==", true).get());
  await assertFails(unauthDb.collection("players").doc(ALICE_UID).set(makeInitialPlayer(ALICE_UID)));
  await assertFails(unauthDb.collection("clips").where("clipPublic", "==", true).get());
  await assertFails(unauthDb.collection("missionSubmissions").where("userId", "==", ALICE_UID).get());
  await assertFails(unauthDb.collection("performanceLogs").where("userId", "==", ALICE_UID).get());
  await assertFails(unauthDb.collection("certificates").doc(ALICE_UID).get());
});

test("Player profile creation enforces zeroed verified stats and rejects fake stats or extra id field", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Valid Kotlin-aligned initial creation succeeds
  await assertSucceeds(
    aliceDb.collection("players").doc(ALICE_UID).set(makeInitialPlayer(ALICE_UID))
  );

  // Attempting to inflate stats on create fails
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(
    bobDb.collection("players").doc(BOB_UID).set(
      makeInitialPlayer(BOB_UID, { totalEliminations: 999, verifiedPlayer: true })
    )
  );

  // Injecting redundant @DocumentId `id` field fails
  await assertFails(
    bobDb.collection("players").doc(BOB_UID).set({
      id: BOB_UID,
      ...makeInitialPlayer(BOB_UID),
    })
  );

  // Future timestamp tampering fails
  await assertFails(
    bobDb.collection("players").doc(BOB_UID).set(
      makeInitialPlayer(BOB_UID, { createdAt: new Date(Date.now() + 60000) })
    )
  );
});

test("Owner can edit profile metadata & privacy, but cannot tamper with verified stats or badges (Shadow Update Test)", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection("players").doc(ALICE_UID).set(makeInitialPlayer(ALICE_UID))
  );

  // Valid owner edit succeeds
  await assertSucceeds(
    aliceDb.collection("players").doc(ALICE_UID).update({
      playerName: "CrimsonAce",
      freeFireUid: "987654321",
      bio: "Competitive IGL",
      profilePublic: false,
      uidVisible: false,
      updatedAt: nowPast(1000),
    })
  );

  // Shadow update on verified stats or verifiedPlayer fails
  await assertFails(
    aliceDb.collection("players").doc(ALICE_UID).update({
      kdRatio: 12.5,
      performanceScore: 5000,
      updatedAt: nowPast(1000),
    })
  );
  await assertFails(
    aliceDb.collection("players").doc(ALICE_UID).update({
      verifiedPlayer: true,
      badges: ["Fake Pro"],
      updatedAt: nowPast(1000),
    })
  );
  await assertFails(
    aliceDb.collection("players").doc(ALICE_UID).update({
      createdAt: nowPast(500),
      updatedAt: nowPast(500),
    })
  );
});

test("Public vs private profile visibility, PII isolation, and leaderboard query alignment", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("players").doc(ALICE_UID).set(makeInitialPlayer(ALICE_UID, { profilePublic: true }));
    await db.collection("players").doc(BOB_UID).set(makeInitialPlayer(BOB_UID, { profilePublic: false }));
    await db.collection("users").doc(BOB_UID).collection("private").doc("account").set({
      userId: BOB_UID,
      email: "bob@example.com",
      createdAt: nowPast(5000),
      updatedAt: nowPast(5000),
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Filtered public leaderboard query succeeds
  await assertSucceeds(
    aliceDb.collection("players").where("profilePublic", "==", true).get()
  );

  // Unfiltered list query by non-admin fails
  await assertFails(aliceDb.collection("players").get());

  // Alice cannot read Bob's private profile or PII subcollection
  await assertFails(aliceDb.collection("players").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("private").doc("account").get());

  // Bob can read his own private profile & PII
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertSucceeds(bobDb.collection("players").doc(BOB_UID).get());
  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).collection("private").doc("account").get());
});

test("Mission submissions block self-approval, enforce terminal APPROVED lock, and allow admin verification", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection("players").doc(ALICE_UID).set(makeInitialPlayer(ALICE_UID))
  );

  const subId = `${ALICE_UID}_day_1`;
  const ts = nowPast(4000);
  const validSubmission = {
    userId: ALICE_UID,
    playerName: "ApexSniper",
    dayNumber: 1,
    missionTitle: "Sensitivity Calibration",
    xpReward: 150,
    proofSummary: "Completed 50 drag headshots in training grounds.",
    screenshotData: "",
    videoLink: "https://example.com/day1",
    reportedKills: 12,
    reportedMatches: 2,
    reportedWins: 1,
    status: "PENDING",
    reviewerNote: "",
    reviewedBy: "",
    createdAt: ts,
    updatedAt: ts,
  };

  // Creating directly as APPROVED fails
  await assertFails(
    aliceDb.collection("missionSubmissions").doc(subId).set({
      ...validSubmission,
      status: "APPROVED",
    })
  );

  // Creating as PENDING succeeds
  await assertSucceeds(
    aliceDb.collection("missionSubmissions").doc(subId).set(validSubmission)
  );

  // Player cannot self-approve
  await assertFails(
    aliceDb.collection("missionSubmissions").doc(subId).update({
      status: "APPROVED",
      updatedAt: nowPast(1000),
    })
  );

  // Email spoofing test: matching admin email with email_verified=false MUST FAIL
  const spoofAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  await assertFails(
    spoofAdminDb.collection("missionSubmissions").doc(subId).update({
      status: "APPROVED",
      reviewerNote: "Spoofed",
      reviewedBy: "spoof_uid",
      updatedAt: nowPast(1000),
    })
  );

  // Verified admin rejects -> player can resubmit -> verified admin approves -> player locked out
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  await assertSucceeds(
    adminDb.collection("missionSubmissions").doc(subId).update({
      status: "REJECTED",
      reviewerNote: "Upload clearer scoreboard",
      reviewedBy: ADMIN_UID,
      updatedAt: nowPast(2000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("missionSubmissions").doc(subId).update({
      proofSummary: "Re-uploaded crisp HD scoreboard and video clip.",
      status: "PENDING",
      reviewerNote: "",
      reviewedBy: "",
      updatedAt: nowPast(1500),
    })
  );

  await assertSucceeds(
    adminDb.collection("missionSubmissions").doc(subId).update({
      status: "APPROVED",
      reviewerNote: "Verified cleanly!",
      reviewedBy: ADMIN_UID,
      updatedAt: nowPast(1000),
    })
  );

  // Terminal state lock: owner cannot edit or delete APPROVED submission
  await assertFails(
    aliceDb.collection("missionSubmissions").doc(subId).update({
      proofSummary: "Tampered after approval",
      status: "PENDING",
      reviewerNote: "",
      reviewedBy: "",
      updatedAt: nowPast(500),
    })
  );
  await assertFails(aliceDb.collection("missionSubmissions").doc(subId).delete());
});

test("Clips, performance logs, and certificates enforce ownership and admin-only issuance", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  await assertSucceeds(aliceDb.collection("players").doc(ALICE_UID).set(makeInitialPlayer(ALICE_UID)));

  const ts = nowPast(4000);

  // Alice creates a private clip
  await assertSucceeds(
    aliceDb.collection("clips").doc("clip_priv").set({
      userId: ALICE_UID,
      playerName: "ApexSniper",
      title: "Private Scrim Vod",
      description: "Internal review",
      clipType: "TRAINING",
      videoUrl: "https://example.com/vod",
      thumbnailData: "",
      eliminations: 9,
      matchMode: "Custom Scrim",
      damageDealt: 3200,
      clipPublic: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Bob cannot read or delete Alice's private clip; Admin can delete inappropriate clip
  await assertFails(bobDb.collection("clips").doc("clip_priv").get());
  await assertFails(bobDb.collection("clips").doc("clip_priv").delete());
  await assertSucceeds(aliceDb.collection("clips").where("userId", "==", ALICE_UID).get());
  await assertSucceeds(bobDb.collection("clips").where("clipPublic", "==", true).get());
  await assertSucceeds(adminDb.collection("clips").doc("clip_priv").delete());

  // Performance log: Alice creates PENDING, cannot self-verify; Admin verifies
  await assertSucceeds(
    aliceDb.collection("performanceLogs").doc("log_1").set({
      userId: ALICE_UID,
      playerName: "ApexSniper",
      matchMode: "BR_RANKED",
      eliminations: 14,
      deaths: 1,
      wonMatch: true,
      damageDealt: 5800,
      placement: 1,
      screenshotData: "",
      notes: "Bermuda squad wipe final zone",
      status: "PENDING",
      reviewerNote: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    aliceDb.collection("performanceLogs").doc("log_1").update({
      status: "VERIFIED",
      updatedAt: nowPast(1000),
    })
  );
  await assertSucceeds(
    adminDb.collection("performanceLogs").doc("log_1").update({
      status: "VERIFIED",
      reviewerNote: "Verified scoreboard",
      updatedAt: nowPast(1000),
    })
  );

  // Certificates: player CANNOT self-issue; verified Admin CAN issue
  const certPayload = {
    userId: ALICE_UID,
    playerName: "ApexSniper",
    freeFireUid: "123456789",
    certificateCode: "GDNA-2026-ALICE1",
    completionDateLabel: "Dec 15, 2026",
    finalPerformanceScore: 3450,
    finalKdRatio: 5.4,
    verifiedDays: 30,
    issuedBy: ADMIN_UID,
    revoked: false,
    certificatePublic: true,
    createdAt: ts,
    updatedAt: ts,
  };
  await assertFails(aliceDb.collection("certificates").doc(ALICE_UID).set(certPayload));
  await assertSucceeds(adminDb.collection("certificates").doc(ALICE_UID).set(certPayload));
  await assertSucceeds(aliceDb.collection("certificates").doc(ALICE_UID).get());
});
