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

// ==================== CLOUD BACKUPS ====================

test("CloudBackups: unauthenticated user cannot read or write", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("cloudBackups").doc("latest").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("cloudBackups").doc("latest").set({
      userId: ALICE_UID,
      backupJson: '{"version":3}',
      summary: "Backup",
      deviceName: "Pixel",
      appVersion: "1.8",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("CloudBackups: owner can create, read, update, delete; other user is denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  const ref = aliceDb.collection("users").doc(ALICE_UID).collection("cloudBackups").doc("latest");
  await assertSucceeds(
    ref.set({
      userId: ALICE_UID,
      backupJson: '{"version":3,"tasbih_count":100}',
      summary: "Settings + Khatmah",
      deviceName: "Samsung Galaxy",
      appVersion: "1.8",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(ref.get());
  await assertSucceeds(
    ref.update({
      backupJson: '{"version":3,"tasbih_count":200}',
      summary: "Updated",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user isolation
  const bobRef = bobDb.collection("users").doc(ALICE_UID).collection("cloudBackups").doc("latest");
  await assertFails(bobRef.get());
  await assertFails(bobRef.update({ summary: "Hijacked" }));
  await assertFails(bobRef.delete());

  // Immutable createdAt rejection
  await assertFails(
    ref.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Future timestamp rejection
  await assertFails(
    ref.update({
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  await assertSucceeds(ref.delete());
});

// ==================== GROUP KHATMAHS ====================

test("GroupKhatmahs: unauthenticated user is denied all operations", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("groupKhatmahs").doc("KHATMAH_RAMADAN1").get());
  await assertFails(unauthDb.collection("groupKhatmahs").get());
  await assertFails(
    unauthDb.collection("groupKhatmahs").doc("KHATMAH_RAMADAN1").set({
      title: "ختمة العائلة",
      joinCode: "RAMADAN1",
      creatorUid: ALICE_UID,
      creatorName: "أحمد",
      memberUids: [ALICE_UID],
      juzAssignments: {},
      completedCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("GroupKhatmahs: creator creates, member joins & claims juz, scoped list query succeeds, unfiltered list fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  const docId = "KHATMAH_OMAR2026";
  await assertSucceeds(
    aliceDb.collection("groupKhatmahs").doc(docId).set({
      title: "ختمة عائلة عمر",
      joinCode: "OMAR2026",
      creatorUid: ALICE_UID,
      creatorName: "عمر",
      memberUids: [ALICE_UID],
      juzAssignments: { "1": `${ALICE_UID}|عمر|CLAIMED` },
      completedCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Scoped list query matches Kotlin repository
  await assertSucceeds(
    aliceDb.collection("groupKhatmahs").where("memberUids", "array-contains", ALICE_UID).get()
  );

  // Unfiltered list query must fail
  await assertFails(aliceDb.collection("groupKhatmahs").get());

  // Bob knows the joinCode -> can get & join by adding himself to memberUids
  await assertSucceeds(bobDb.collection("groupKhatmahs").doc(docId).get());
  await assertSucceeds(
    bobDb.collection("groupKhatmahs").doc(docId).update({
      memberUids: [ALICE_UID, BOB_UID],
      juzAssignments: {
        "1": `${ALICE_UID}|عمر|DONE`,
        "2": `${BOB_UID}|محمد|CLAIMED`,
      },
      completedCount: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot delete Alice's Group Khatmah
  await assertFails(bobDb.collection("groupKhatmahs").doc(docId).delete());

  // Bob cannot tamper with creatorUid or joinCode
  await assertFails(
    bobDb.collection("groupKhatmahs").doc(docId).update({
      creatorUid: BOB_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Creator can delete
  await assertSucceeds(aliceDb.collection("groupKhatmahs").doc(docId).delete());
});
