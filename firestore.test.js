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

function validUserProfile(uid, ts) {
  return {
    userId: uid,
    displayName: "Petra Nováková",
    activeLanguage: "EN",
    hobbies: ["Cestování", "Hudba"],
    xp: 250,
    streakDays: 4,
    dailyChallengesCompleted: 2,
    selectedEnvironment: "SCIFI",
    tutorVoiceGender: "FEMALE",
    tutorAgeGroup: "ADULT",
    humorEnabled: true,
    soundEffectsEnabled: true,
    socialShareEnabled: true,
    darkModeEnabled: true,
    onboardingCompleted: true,
    lastActiveEpochDay: 20780,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validLanguageProgress(uid, langCode, ts) {
  return {
    userId: uid,
    languageCode: langCode,
    currentLevel: "A2",
    adaptiveDifficulty: 1.0,
    xp: 180,
    wordsMastered: 14,
    grammarTenseScore: 72,
    grammarArticlesScore: 65,
    grammarPrepositionsScore: 58,
    grammarConditionalsScore: 40,
    grammarPhrasalScore: 52,
    vocabScore: 78,
    listeningScore: 68,
    speakingScore: 61,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validVocabDoc(uid, ts) {
  return {
    userId: uid,
    languageCode: "DE",
    foreignText: "Das ist mir Wurst",
    czech: "To je mi úplně jedno",
    phonetic: "/das ɪst miːɐ̯ vʊʁst/",
    exampleForeign: "Ob wir heute oder morgen fahren, das ist mir Wurst.",
    exampleCs: "Jestli pojedeme dnes nebo zítra, to je mi úplně fuk.",
    level: "B1",
    category: "Idiom",
    colloquial: true,
    customDeck: false,
    repetitions: 2,
    intervalDays: 6,
    easeFactor: 2.5,
    nextReviewMillis: 1800000000000,
    correctCount: 3,
    wrongCount: 0,
    createdAt: ts,
    updatedAt: ts,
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated access is denied everywhere", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).set(validUserProfile(ALICE_UID, ts)));
  await assertFails(unauth.collection("leaderboard").where("publicVisible", "==", true).get());
});

test("Owner can create/update profile and separate per-language evaluations", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserProfile(ALICE_UID, created))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("languageProgress").doc("EN").set(validLanguageProgress(ALICE_UID, "EN", created))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("languageProgress").doc("DE").set(validLanguageProgress(ALICE_UID, "DE", created))
  );

  // Switch activeLanguage and update DE progress independently
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      activeLanguage: "DE",
      selectedEnvironment: "MOTORSPORT",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("languageProgress").doc("DE").update({
      vocabScore: 84,
      currentLevel: "C2",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject invalid CEFR level
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("languageProgress").doc("DE").update({
      currentLevel: "C3",
      updatedAt: new Date(Date.now() - 800),
    })
  );

  // Reject invalid language code
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      activeLanguage: "JP",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read/write rejected
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("languageProgress").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ xp: 9999, updatedAt: new Date(Date.now() - 500) }));
});

test("VocabProgress and Certificates subcollections enforce languageCode and ownership", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("vocabProgress").doc("de_card_1").set(validVocabDoc(ALICE_UID, ts))
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("vocabProgress").doc("de_card_2").set({
      id: "de_card_2",
      ...validVocabDoc(ALICE_UID, ts),
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("vocabProgress").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("vocabProgress").get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("certificates").doc("DE_B1").set({
      userId: ALICE_UID,
      languageCode: "DE",
      level: "B1",
      recipientName: "Petra Nováková",
      scorePercent: 92,
      certificateCode: "SLOV-DE-B1-9941",
      issuedDateLabel: "01.12.2026",
      createdAt: ts,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("certificates").doc("DE_B1").update({ scorePercent: 100 })
  );
});

test("Leaderboard enforces publicVisible filter and owner-only writes", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Petra N.",
      activeLanguage: "DE",
      xp: 310,
      streakDays: 4,
      currentLevel: "B1",
      wordsMastered: 18,
      publicVisible: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(bobDb.collection("leaderboard").where("publicVisible", "==", true).get());
  await assertFails(bobDb.collection("leaderboard").get());
  await assertFails(bobDb.collection("leaderboard").doc(ALICE_UID).update({ xp: 0, updatedAt: new Date(Date.now() - 500) }));
});
