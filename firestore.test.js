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

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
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

test("Unauthenticated user: cannot read or write any user syllabus data", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("chapters").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("chapters").doc("bk_1").set({
      userId: ALICE_UID,
      subjectCode: "BK",
      chapterNumber: 1,
      title: "Partnership Final Accounts",
      status: "NOT_STARTED",
      revised: false,
      oralReady: false,
      weightageMarks: 12,
      notes: "",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Authenticated owner: valid ExamConfig create and partial update succeed; ghost fields fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      oralExamEpochMillis: 1800415800000,
      writtenExamEpochMillis: 1802064600000,
      oralTitle: "HSC Oral & Practicals",
      writtenTitle: "HSC Written Board Exams",
      dailyGoalHours: 6.0,
      syllabusSeeded: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      dailyGoalHours: 7.5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Ghost field rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      dailyGoalHours: 8.0,
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // CreatedAt mutation rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Authenticated owner: chapter create, partial status update, and list query succeed; cross-user fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chapters").doc("bk_01").set({
      userId: ALICE_UID,
      subjectCode: "BK",
      chapterNumber: 1,
      title: "Introduction to Partnership & Partnership Final Accounts",
      status: "NOT_STARTED",
      revised: false,
      oralReady: false,
      weightageMarks: 12,
      notes: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chapters").doc("bk_01").update({
      status: "COMPLETED",
      revised: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chapters").get()
  );

  // Reject @DocumentId `id` field injection
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("chapters").doc("bk_02").set({
      id: "bk_02",
      userId: ALICE_UID,
      subjectCode: "BK",
      chapterNumber: 2,
      title: "NPO",
      status: "NOT_STARTED",
      revised: false,
      oralReady: false,
      weightageMarks: 12,
      notes: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Bob cannot read or update Alice's chapters
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("chapters").doc("bk_01").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("chapters").doc("bk_01").update({
      status: "NOT_STARTED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Authenticated owner: dailyLogs and subjectPrep payloads match Kotlin repository", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("dailyLogs").doc("2026-12-14").set({
      userId: ALICE_UID,
      dateKey: "2026-12-14",
      studyHours: 4.5,
      dailyStatus: "GOOD_PROGRESS",
      subjectsStudied: ["BK", "OCM"],
      chaptersCompletedToday: 2,
      totalChaptersDoneSnapshot: 15,
      totalChaptersSnapshot: 59,
      completionPercentSnapshot: 25.4,
      reflectionNote: "Solved Partnership Final Accounts adjustments.",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("dailyLogs").doc("2026-12-14").update({
      studyHours: 5.5,
      dailyStatus: "ON_TRACK",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("subjectPrep").doc("BK").set({
      userId: ALICE_UID,
      subjectCode: "BK",
      journalDone: true,
      oralPrepDone: true,
      mockPapersSolved: 2,
      targetScore: 92,
      paperDateText: "18 Feb 2027",
      createdAt: created,
      updatedAt: created,
    })
  );
});
