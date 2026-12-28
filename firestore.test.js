const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid, nowPast) {
  return {
    userId: uid,
    displayName: "Berry Player",
    coins: 350,
    lives: 5,
    lastLifeLostAtMs: 0,
    unlockedLevel: 1,
    totalStars: 0,
    totalScore: 0,
    hammerCount: 3,
    shuffleCount: 2,
    bombBoosterCount: 2,
    colorBombCount: 1,
    extraMovesCount: 2,
    dailyStreak: 0,
    lastDailyClaimDay: 0,
    sfxEnabled: true,
    musicEnabled: true,
    hapticsEnabled: true,
    createdAt: nowPast,
    updatedAt: nowPast,
  };
}

function validLevelPayload(uid, levelNumber, nowPast) {
  return {
    userId: uid,
    levelNumber,
    bestScore: 2450,
    stars: 3,
    completed: true,
    plays: 1,
    createdAt: nowPast,
    updatedAt: nowPast,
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

test("Unauthenticated users cannot read or write profiles or levels", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, past))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("levels").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("levels")
      .doc("level_1")
      .set(validLevelPayload(ALICE_UID, 1, past))
  );
});

test("Owner can create and partially update profile; invalid/ghost/cross-user writes fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);

  // Create matches Kotlin FruityRepository.ensureProfile
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, created))
  );

  // Read own profile succeeds; listing /users is denied
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertFails(aliceDb.collection("users").get());

  // Partial update: coins, boosters, audio settings
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coins: 500,
      hammerCount: 2,
      sfxEnabled: false,
      musicEnabled: false,
      hapticsEnabled: true,
      updatedAt: updated,
    })
  );

  // Cross-user read & write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({ coins: 999999, updatedAt: updated })
  );

  // Immutable createdAt & userId mutation rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: updated,
      updatedAt: updated,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      userId: BOB_UID,
      updatedAt: updated,
    })
  );

  // Out-of-bounds lives (> 5), negative coins, ghost field, future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({ lives: 9, updatedAt: updated })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({ coins: -5, updatedAt: updated })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({ isAdmin: true, updatedAt: updated })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coins: 600,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Reject profile creation with extra @DocumentId 'id' field", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const badPayload = { ...validProfilePayload(ALICE_UID, created), id: ALICE_UID };
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).set(badPayload));
});

test("Owner can list empty levels, create and update level progress; cross-user & bad schema fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);

  // Empty subcollection list must succeed (no existing() check in allow list)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("levels").get()
  );

  // Create level_1
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("levels")
      .doc("level_1")
      .set(validLevelPayload(ALICE_UID, 1, created))
  );

  // Update bestScore and plays (immutable levelNumber, userId, createdAt)
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("levels")
      .doc("level_1")
      .update({
        bestScore: 3200,
        stars: 3,
        completed: true,
        plays: 2,
        updatedAt: updated,
      })
  );

  // Cross-user list/read/write denied
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("levels").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("levels").doc("level_1").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("levels")
      .doc("level_1")
      .update({ bestScore: 9999, updatedAt: updated })
  );

  // Invalid stars (> 3) & immutable levelNumber mutation fail
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("levels")
      .doc("level_1")
      .update({ stars: 4, updatedAt: updated })
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("levels")
      .doc("level_1")
      .update({ levelNumber: 2, updatedAt: updated })
  );
});
