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

function buildProfile(uid, ts) {
  return {
    userId: uid,
    petName: "Morita",
    girlfriendName: "Mi amor",
    xp: 20,
    foodCount: 3,
    hunger: 75,
    happiness: 85,
    currentMood: "ENAMORADA",
    currentMoodNote: "Pensando en ti",
    currentEnergy: 4,
    lastMissionResetDate: "2026-12-25",
    streakDays: 1,
    rugOneClean: false,
    rugTwoClean: false,
    webOneClean: false,
    webTwoClean: false,
    webThreeClean: false,
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated user cannot read or write Morita data", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(buildProfile(ALICE_UID, ts)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("missions").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("notes").get());
});

test("Owner can create and partially update profile; rejects shadow field and future timestamp", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(buildProfile(ALICE_UID, ts))
  );

  // Partial update on feeding Morita
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 35,
      foodCount: 2,
      hunger: 95,
      happiness: 95,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 40,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Cross-user isolation blocks Bob from reading or modifying Alice's data", async () => {
  const ts = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set(buildProfile(ALICE_UID, ts));
    await db.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").set({
      title: "Mi nota",
      content: "Me siento feliz",
      moodTag: "RADIANTE",
      createdAt: ts,
      updatedAt: ts,
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notes").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").delete()
  );
});

test("Owner can CRUD missions, moods, notes, comforts, and frames", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 5000);
  const later = new Date(Date.now() - 1000);

  // Mission
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("missions").doc("m_piercing").set({
      title: "Lavar su piercing",
      detail: "Limpiar con suero fisiológico",
      category: "CUIDADO",
      actionType: "HYGIENE",
      xpReward: 15,
      foodReward: 2,
      completed: false,
      completedDate: "",
      customMission: false,
      sortOrder: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("missions").doc("m_piercing").update({
      completed: true,
      completedDate: "2026-12-25",
      updatedAt: later,
    })
  );
  // Reject extra id field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("missions").doc("m_bad").set({
      id: "m_bad",
      title: "Bad",
      detail: "",
      category: "CUIDADO",
      actionType: "CHECK",
      xpReward: 10,
      foodReward: 1,
      completed: false,
      completedDate: "",
      customMission: true,
      sortOrder: 1,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Mood
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("moods").doc("mood_1").set({
      mood: "TRANQUILA",
      energy: 4,
      note: "Día bonito",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Note
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").set({
      title: "Cómo me siento",
      content: "Con muchas ganas de abrazarte.",
      moodTag: "ENAMORADA",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").update({
      content: "Me siento mucho mejor después de hablar.",
      updatedAt: later,
    })
  );

  // Comfort
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("comforts").doc("c_1").set({
      title: "Un abrazo largo",
      detail: "Sin soltarme por un ratito",
      category: "CARINO",
      neededNow: true,
      fulfilled: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("comforts").doc("c_1").update({
      fulfilled: true,
      neededNow: false,
      updatedAt: later,
    })
  );

  // Frame
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("frames").doc("frame_0").set({
      slotIndex: 0,
      title: "Tarde de picnic",
      caption: "Nuestro atardecer favorito",
      presetArt: "SUNSET",
      localPhotoName: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("frames").doc("frame_0").update({
      caption: "Actualizado con amor",
      updatedAt: later,
    })
  );
  // Reject changing slotIndex on frame update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("frames").doc("frame_0").update({
      slotIndex: 2,
      updatedAt: later,
    })
  );

  // Owner list queries succeed (empty and populated)
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("missions").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("moods").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("notes").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("comforts").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("frames").get());
});
