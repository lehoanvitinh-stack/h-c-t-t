const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_student_1";
const BOB_UID = "bob_student_2";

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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("dailyProgress").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("customFlashcards")
      .doc("card_1")
      .set({
        userId: ALICE_UID,
        subjectId: "math",
        grade: 6,
        front: "a^2 - b^2",
        back: "(a-b)(a+b)",
        hint: "Hằng đẳng thức",
        mastered: false,
        reviewCount: 0,
        createdAt: new Date(Date.now() - 1000),
        updatedAt: new Date(Date.now() - 1000),
      })
  );
});

test("UserProfile: owner can create and partially update, rejects ghost fields and future timestamps", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Minh Anh",
      gradeLevel: 8,
      dailyGoalExercises: 5,
      currentStreak: 1,
      totalXp: 20,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Partial update on allowed fields succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      gradeLevel: 9,
      totalXp: 50,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject shadow/ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      gradeLevel: 6,
      dailyGoalExercises: 5,
      currentStreak: 0,
      totalXp: 0,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Cross-user isolation: Bob cannot read or write Alice's profile, logs, or flashcards", async () => {
  const past = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      gradeLevel: 6,
      dailyGoalExercises: 5,
      currentStreak: 2,
      totalXp: 100,
      createdAt: past,
      updatedAt: past,
    });
    await db
      .collection("users")
      .doc(ALICE_UID)
      .collection("customFlashcards")
      .doc("card_1")
      .set({
        userId: ALICE_UID,
        subjectId: "english",
        grade: 7,
        front: "Perseverance",
        back: "Sự kiên trì",
        hint: "Danh từ",
        mastered: false,
        reviewCount: 1,
        createdAt: past,
        updatedAt: past,
      });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("dailyProgress").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("customFlashcards").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("customFlashcards")
      .doc("card_1")
      .update({ mastered: true, updatedAt: new Date(Date.now() - 1000) })
  );
});

test("DailyStudyLog: owner can create, update, and list daily logs", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 10000);
  const dateKey = "2026-12-09";

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("dailyProgress")
      .doc(dateKey)
      .set({
        userId: ALICE_UID,
        dateKey,
        exercisesCompleted: 3,
        correctAnswers: 2,
        totalQuestions: 3,
        flashcardsReviewed: 5,
        studyMinutes: 15,
        mathCount: 2,
        physicsCount: 1,
        chemistryCount: 0,
        englishCount: 0,
        literatureCount: 0,
        historyCount: 0,
        geographyCount: 0,
        createdAt: past,
        updatedAt: past,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("dailyProgress")
      .doc(dateKey)
      .update({
        exercisesCompleted: 4,
        correctAnswers: 3,
        totalQuestions: 4,
        studyMinutes: 20,
        mathCount: 3,
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("dailyProgress").get()
  );

  // Reject invalid dateKey format
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("dailyProgress")
      .doc("not-a-date")
      .set({
        userId: ALICE_UID,
        dateKey: "not-a-date",
        exercisesCompleted: 1,
        correctAnswers: 1,
        totalQuestions: 1,
        flashcardsReviewed: 0,
        studyMinutes: 5,
        mathCount: 1,
        physicsCount: 0,
        chemistryCount: 0,
        englishCount: 0,
        literatureCount: 0,
        historyCount: 0,
        geographyCount: 0,
        createdAt: past,
        updatedAt: past,
      })
  );
});

test("CustomFlashcard & CardProgress: valid payloads succeed, @DocumentId 'id' rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("customFlashcards")
      .doc("card_math_1")
      .set({
        userId: ALICE_UID,
        subjectId: "math",
        grade: 10,
        front: "Định lý Cosin",
        back: "a^2 = b^2 + c^2 - 2bc*cos(A)",
        hint: "Tam giác bất kỳ",
        mastered: false,
        reviewCount: 0,
        createdAt: past,
        updatedAt: past,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("customFlashcards")
      .doc("card_math_1")
      .update({
        mastered: true,
        reviewCount: 1,
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Reject extra 'id' field
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("customFlashcards")
      .doc("card_bad")
      .set({
        id: "card_bad",
        userId: ALICE_UID,
        subjectId: "math",
        grade: 10,
        front: "Bad",
        back: "Bad",
        hint: "",
        mastered: false,
        reviewCount: 0,
        createdAt: past,
        updatedAt: past,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("cardProgress")
      .doc("math_g6_fc1")
      .set({
        userId: ALICE_UID,
        cardKey: "math_g6_fc1",
        subjectId: "math",
        grade: 6,
        mastered: true,
        reviewCount: 2,
        createdAt: past,
        updatedAt: past,
      })
  );
});
