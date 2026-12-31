const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const MOTHER_UID = "mother_uid_101";
const FATHER_UID = "father_uid_202";
const OUTSIDER_UID = "outsider_uid_999";
const JOURNEY_ID = "journey_lotus_1";
const INVITE_CODE = "VEDA84";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastTime(msAgo = 5000) {
  return new Date(Date.now() - msAgo);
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
  await assertFails(unauthDb.collection("users").doc(MOTHER_UID).get());
  await assertFails(unauthDb.collection("journeys").doc(JOURNEY_ID).get());
  await assertFails(unauthDb.collection("invites").doc(INVITE_CODE).get());
  await assertFails(
    unauthDb.collection("users").doc(MOTHER_UID).set({
      userId: MOTHER_UID,
      displayName: "Ananya",
      role: "MOTHER",
      calmSoundEnabled: true,
      warmHapticsEnabled: true,
      dailyScreenFreeGoalMins: 45,
      createdAt: pastTime(),
      updatedAt: pastTime(),
    })
  );
});

test("User profile enforces strict owner isolation and rejects shadow fields & future timestamps", async () => {
  const motherDb = testEnv.authenticatedContext(MOTHER_UID).firestore();
  const outsiderDb = testEnv.authenticatedContext(OUTSIDER_UID).firestore();
  const created = pastTime(10000);

  await assertSucceeds(
    motherDb.collection("users").doc(MOTHER_UID).set({
      userId: MOTHER_UID,
      displayName: "Ananya",
      role: "MOTHER",
      journeyId: JOURNEY_ID,
      calmSoundEnabled: true,
      warmHapticsEnabled: true,
      dailyScreenFreeGoalMins: 45,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update allowed
  await assertSucceeds(
    motherDb.collection("users").doc(MOTHER_UID).update({
      dailyScreenFreeGoalMins: 60,
      updatedAt: pastTime(1000),
    })
  );

  // Outsider cannot read or modify mother's profile
  await assertFails(outsiderDb.collection("users").doc(MOTHER_UID).get());
  await assertFails(outsiderDb.collection("users").get());
  await assertFails(
    outsiderDb.collection("users").doc(MOTHER_UID).update({
      displayName: "Hacked",
      updatedAt: pastTime(1000),
    })
  );

  // Shadow field & future timestamp rejected
  await assertFails(
    motherDb.collection("users").doc(MOTHER_UID).update({
      isAdmin: true,
      updatedAt: pastTime(1000),
    })
  );
  await assertFails(
    motherDb.collection("users").doc(MOTHER_UID).update({
      dailyScreenFreeGoalMins: 50,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Couple end-to-end flow: Mother creates journey & invite, Father connects, both sync subcollections", async () => {
  const motherDb = testEnv.authenticatedContext(MOTHER_UID).firestore();
  const fatherDb = testEnv.authenticatedContext(FATHER_UID).firestore();
  const outsiderDb = testEnv.authenticatedContext(OUTSIDER_UID).firestore();
  const created = pastTime(15000);

  // 1. Mother creates journey
  await assertSucceeds(
    motherDb.collection("journeys").doc(JOURNEY_ID).set({
      creatorUid: MOTHER_UID,
      memberUids: [MOTHER_UID],
      motherName: "Ananya",
      fatherName: "",
      babyNickname: "Little Lotus",
      dueDateEpochDay: 20900,
      inviteCode: INVITE_CODE,
      latestBlessing: "Welcome to our sanctuary",
      latestBlessingFrom: "Ananya",
      triviaScore: 0,
      completedStoriesCount: 0,
      screenFreeMinutesTotal: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // 2. Mother creates partner invite
  await assertSucceeds(
    motherDb.collection("invites").doc(INVITE_CODE).set({
      journeyId: JOURNEY_ID,
      creatorUid: MOTHER_UID,
      creatorName: "Ananya",
      creatorRole: "MOTHER",
      claimed: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Invites cannot be listed
  await assertFails(fatherDb.collection("invites").get());

  // 3. Mother creates a starter health log & reminder before Father joins
  await assertSucceeds(
    motherDb.collection("journeys").doc(JOURNEY_ID).collection("health_logs").doc("2026-12-13").set({
      journeyId: JOURNEY_ID,
      memberUids: [MOTHER_UID],
      dateKey: "2026-12-13",
      waterGlasses: 4,
      kickCount: 3,
      sleepHours: 8,
      mood: "SERENE",
      vitaminsTaken: true,
      screenFreeMinutes: 20,
      updatedByUid: MOTHER_UID,
      createdAt: created,
      updatedAt: created,
    })
  );

  // 4. Father looks up invite code and joins journey
  await assertSucceeds(fatherDb.collection("invites").doc(INVITE_CODE).get());
  await assertSucceeds(
    fatherDb.collection("journeys").doc(JOURNEY_ID).update({
      memberUids: [MOTHER_UID, FATHER_UID],
      fatherName: "Rohan",
      updatedAt: pastTime(5000),
    })
  );
  await assertSucceeds(
    fatherDb.collection("invites").doc(INVITE_CODE).update({
      claimed: true,
      updatedAt: pastTime(4000),
    })
  );

  // Outsider cannot join after Father claimed / 2 members already present
  await assertFails(
    outsiderDb.collection("journeys").doc(JOURNEY_ID).update({
      memberUids: [MOTHER_UID, OUTSIDER_UID],
      fatherName: "Eve",
      updatedAt: pastTime(3000),
    })
  );

  // 5. Mother propagates 2-member UID list to existing health log
  await assertSucceeds(
    motherDb.collection("journeys").doc(JOURNEY_ID).collection("health_logs").doc("2026-12-13").update({
      memberUids: [MOTHER_UID, FATHER_UID],
      updatedAt: pastTime(3000),
    })
  );

  // 6. Father reads & lists shared health logs using exact Kotlin query filter
  await assertSucceeds(
    fatherDb.collection("journeys").doc(JOURNEY_ID).collection("health_logs")
      .where("memberUids", "array-contains", FATHER_UID)
      .get()
  );

  // Unfiltered list query MUST be rejected
  await assertFails(
    fatherDb.collection("journeys").doc(JOURNEY_ID).collection("health_logs").get()
  );

  // Father sends warm blessing on shared journey
  await assertSucceeds(
    fatherDb.collection("journeys").doc(JOURNEY_ID).update({
      latestBlessing: "Rest your eyes love, thinking of you both!",
      latestBlessingFrom: "Rohan",
      updatedAt: pastTime(2000),
    })
  );

  // Father adds shared doctor appointment & milestone note
  await assertSucceeds(
    fatherDb.collection("journeys").doc(JOURNEY_ID).collection("appointments").doc("appt_1").set({
      journeyId: JOURNEY_ID,
      memberUids: [MOTHER_UID, FATHER_UID],
      title: "20-Week Anomaly Scan",
      doctorName: "Dr. Meera Sharma",
      clinicLocation: "Lotus Maternity Clinic",
      dateText: "22 Dec",
      timeText: "10:30 AM",
      epochMillis: 1798000000000,
      notes: "Ask about iron dosage",
      completed: false,
      createdByUid: FATHER_UID,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    fatherDb.collection("journeys").doc(JOURNEY_ID).collection("milestones").doc("note_1").set({
      journeyId: JOURNEY_ID,
      memberUids: [MOTHER_UID, FATHER_UID],
      title: "Heard Baby's Heartbeat",
      content: "So grateful to share this peaceful journey together.",
      pregnancyWeek: 18,
      category: "SCAN",
      authorUid: FATHER_UID,
      authorName: "Rohan",
      authorRole: "FATHER",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Mother reads appointments & milestones with Kotlin query filters
  await assertSucceeds(
    motherDb.collection("journeys").doc(JOURNEY_ID).collection("appointments")
      .where("memberUids", "array-contains", MOTHER_UID)
      .get()
  );
  await assertSucceeds(
    motherDb.collection("journeys").doc(JOURNEY_ID).collection("milestones")
      .where("memberUids", "array-contains", MOTHER_UID)
      .get()
  );

  // Outsider denied everywhere
  await assertFails(outsiderDb.collection("journeys").doc(JOURNEY_ID).get());
  await assertFails(
    outsiderDb.collection("journeys").doc(JOURNEY_ID).collection("milestones").doc("note_1").get()
  );
  await assertFails(
    outsiderDb.collection("journeys").doc(JOURNEY_ID).collection("appointments").doc("appt_1").get()
  );
});

test("Rejects @DocumentId 'id' inside write payloads and immutable createdAt tampering", async () => {
  const motherDb = testEnv.authenticatedContext(MOTHER_UID).firestore();
  const created = pastTime(10000);

  await assertSucceeds(
    motherDb.collection("journeys").doc(JOURNEY_ID).set({
      creatorUid: MOTHER_UID,
      memberUids: [MOTHER_UID],
      motherName: "Ananya",
      fatherName: "",
      babyNickname: "Little Lotus",
      dueDateEpochDay: 20900,
      inviteCode: INVITE_CODE,
      latestBlessing: "",
      latestBlessingFrom: "",
      triviaScore: 0,
      completedStoriesCount: 0,
      screenFreeMinutesTotal: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Writing extra `id` field fails hasOnly check
  await assertFails(
    motherDb.collection("journeys").doc(JOURNEY_ID).collection("reminders").doc("rem_1").set({
      id: "rem_1",
      journeyId: JOURNEY_ID,
      memberUids: [MOTHER_UID],
      title: "Morning almonds",
      timeLabel: "08:00 AM",
      hourOfDay: 8,
      minuteOfHour: 0,
      category: "NUTRITION",
      lastCompletedDate: "",
      soundCue: "CHIMES",
      enabled: true,
      createdByUid: MOTHER_UID,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid reminder create & toggle
  await assertSucceeds(
    motherDb.collection("journeys").doc(JOURNEY_ID).collection("reminders").doc("rem_1").set({
      journeyId: JOURNEY_ID,
      memberUids: [MOTHER_UID],
      title: "Morning almonds",
      timeLabel: "08:00 AM",
      hourOfDay: 8,
      minuteOfHour: 0,
      category: "NUTRITION",
      lastCompletedDate: "",
      soundCue: "CHIMES",
      enabled: true,
      createdByUid: MOTHER_UID,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Mutating immutable createdAt must fail
  await assertFails(
    motherDb.collection("journeys").doc(JOURNEY_ID).collection("reminders").doc("rem_1").update({
      createdAt: pastTime(1000),
      updatedAt: pastTime(1000),
    })
  );
});

test("Prenatal tablets support couple CRUD, member sync, Kotlin list query, and reject unauthorized or malformed writes", async () => {
  const motherDb = testEnv.authenticatedContext(MOTHER_UID).firestore();
  const fatherDb = testEnv.authenticatedContext(FATHER_UID).firestore();
  const outsiderDb = testEnv.authenticatedContext(OUTSIDER_UID).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const created = pastTime(12000);

  // Setup journey with both partners
  await assertSucceeds(
    motherDb.collection("journeys").doc(JOURNEY_ID).set({
      creatorUid: MOTHER_UID,
      memberUids: [MOTHER_UID],
      motherName: "Ananya",
      fatherName: "",
      babyNickname: "Little Lotus",
      dueDateEpochDay: 20900,
      inviteCode: INVITE_CODE,
      latestBlessing: "",
      latestBlessingFrom: "",
      triviaScore: 0,
      completedStoriesCount: 0,
      screenFreeMinutesTotal: 0,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    motherDb.collection("invites").doc(INVITE_CODE).set({
      journeyId: JOURNEY_ID,
      creatorUid: MOTHER_UID,
      creatorName: "Ananya",
      creatorRole: "MOTHER",
      claimed: false,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    fatherDb.collection("journeys").doc(JOURNEY_ID).update({
      memberUids: [MOTHER_UID, FATHER_UID],
      fatherName: "Rohan",
      updatedAt: pastTime(6000),
    })
  );

  // Mother creates a tablet schedule
  await assertSucceeds(
    motherDb.collection("journeys").doc(JOURNEY_ID).collection("tablets").doc("tab_iron").set({
      journeyId: JOURNEY_ID,
      memberUids: [MOTHER_UID, FATHER_UID],
      name: "Iron + Vitamin C",
      dosage: "1 tablet",
      mealTiming: "AFTER_MEAL",
      timeLabel: "09:00 PM",
      hourOfDay: 21,
      minuteOfHour: 0,
      notes: "Keep 2 hrs away from calcium",
      soundCue: "CHIMES",
      reminderEnabled: true,
      lastTakenDate: "",
      createdByUid: MOTHER_UID,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Father lists tablets using exact Kotlin query filter & marks it taken today
  await assertSucceeds(
    fatherDb.collection("journeys").doc(JOURNEY_ID).collection("tablets")
      .where("memberUids", "array-contains", FATHER_UID)
      .get()
  );
  await assertSucceeds(
    fatherDb.collection("journeys").doc(JOURNEY_ID).collection("tablets").doc("tab_iron").update({
      lastTakenDate: "2026-12-13",
      updatedAt: pastTime(2000),
    })
  );

  // Mother edits dosage and timing
  await assertSucceeds(
    motherDb.collection("journeys").doc(JOURNEY_ID).collection("tablets").doc("tab_iron").update({
      dosage: "1 tablet (60mg)",
      timeLabel: "08:30 PM",
      hourOfDay: 20,
      minuteOfHour: 30,
      updatedAt: pastTime(1000),
    })
  );

  // Unfiltered list, outsider read/write, unauthenticated read, invalid enum, and extra id field all rejected
  await assertFails(
    fatherDb.collection("journeys").doc(JOURNEY_ID).collection("tablets").get()
  );
  await assertFails(
    outsiderDb.collection("journeys").doc(JOURNEY_ID).collection("tablets").doc("tab_iron").get()
  );
  await assertFails(
    unauthDb.collection("journeys").doc(JOURNEY_ID).collection("tablets").doc("tab_iron").get()
  );
  await assertFails(
    motherDb.collection("journeys").doc(JOURNEY_ID).collection("tablets").doc("tab_bad").set({
      journeyId: JOURNEY_ID,
      memberUids: [MOTHER_UID, FATHER_UID],
      name: "Bad Tablet",
      dosage: "1 tab",
      mealTiming: "INVALID_TIMING",
      timeLabel: "08:00 AM",
      hourOfDay: 8,
      minuteOfHour: 0,
      notes: "",
      soundCue: "CHIMES",
      reminderEnabled: true,
      lastTakenDate: "",
      createdByUid: MOTHER_UID,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    motherDb.collection("journeys").doc(JOURNEY_ID).collection("tablets").doc("tab_extra").set({
      id: "tab_extra",
      journeyId: JOURNEY_ID,
      memberUids: [MOTHER_UID, FATHER_UID],
      name: "Extra Id",
      dosage: "1 tab",
      mealTiming: "AFTER_MEAL",
      timeLabel: "08:00 AM",
      hourOfDay: 8,
      minuteOfHour: 0,
      notes: "",
      soundCue: "CHIMES",
      reminderEnabled: true,
      lastTakenDate: "",
      createdByUid: MOTHER_UID,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Member can delete tablet
  await assertSucceeds(
    motherDb.collection("journeys").doc(JOURNEY_ID).collection("tablets").doc("tab_iron").delete()
  );
});

test("Daily history logs store takenTabletNames and completedRoutineTitles across multiple dates", async () => {
  const motherDb = testEnv.authenticatedContext(MOTHER_UID).firestore();
  const fatherDb = testEnv.authenticatedContext(FATHER_UID).firestore();
  const created = pastTime(10000);

  await assertSucceeds(
    motherDb.collection("journeys").doc(JOURNEY_ID).set({
      creatorUid: MOTHER_UID,
      memberUids: [MOTHER_UID],
      motherName: "Ananya",
      fatherName: "",
      babyNickname: "Little Lotus",
      dueDateEpochDay: 20900,
      inviteCode: INVITE_CODE,
      latestBlessing: "",
      latestBlessingFrom: "",
      triviaScore: 0,
      completedStoriesCount: 0,
      screenFreeMinutesTotal: 0,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    motherDb.collection("invites").doc(INVITE_CODE).set({
      journeyId: JOURNEY_ID,
      creatorUid: MOTHER_UID,
      creatorName: "Ananya",
      creatorRole: "MOTHER",
      claimed: false,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    fatherDb.collection("journeys").doc(JOURNEY_ID).update({
      memberUids: [MOTHER_UID, FATHER_UID],
      fatherName: "Rohan",
      updatedAt: pastTime(5000),
    })
  );

  // Create history record with tablets & routines taken on 2026-12-12
  await assertSucceeds(
    motherDb.collection("journeys").doc(JOURNEY_ID).collection("health_logs").doc("2026-12-12").set({
      journeyId: JOURNEY_ID,
      memberUids: [MOTHER_UID, FATHER_UID],
      dateKey: "2026-12-12",
      waterGlasses: 8,
      kickCount: 11,
      sleepHours: 8.0,
      mood: "GRATEFUL",
      vitaminsTaken: true,
      screenFreeMinutes: 45,
      takenTabletNames: ["Folic Acid 5mg", "Calcium + Vitamin D3", "Iron + Vitamin C"],
      completedRoutineTitles: ["Morning warm water & soaked almonds"],
      updatedByUid: MOTHER_UID,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Sleep and mood are left out until the mother enters them, then added later
  const noSleepOrMood = {
    journeyId: JOURNEY_ID,
    memberUids: [MOTHER_UID, FATHER_UID],
    dateKey: "2026-12-11",
    waterGlasses: 1,
    kickCount: 0,
    vitaminsTaken: false,
    screenFreeMinutes: 0,
    updatedByUid: MOTHER_UID,
    createdAt: created,
    updatedAt: created,
  };
  const waterOnlyDay = motherDb.collection("journeys").doc(JOURNEY_ID).collection("health_logs").doc("2026-12-11");
  await assertFails(waterOnlyDay.set({ ...noSleepOrMood, mood: "ANGRY" }));
  await assertFails(waterOnlyDay.set({ ...noSleepOrMood, sleepHours: 25 }));
  await assertSucceeds(waterOnlyDay.set(noSleepOrMood));
  await assertSucceeds(
    waterOnlyDay.update({ mood: "TIRED", sleepHours: 6.5, updatedByUid: MOTHER_UID, updatedAt: pastTime(1000) })
  );

  // Update takenTabletNames on the same day
  await assertSucceeds(
    fatherDb.collection("journeys").doc(JOURNEY_ID).collection("health_logs").doc("2026-12-12").update({
      takenTabletNames: ["Folic Acid 5mg", "Calcium + Vitamin D3"],
      updatedByUid: FATHER_UID,
      updatedAt: pastTime(1000),
    })
  );

  // Reject oversized history array (> 30 items)
  const tooMany = Array.from({ length: 31 }, (_, i) => `Tab ${i}`);
  await assertFails(
    motherDb.collection("journeys").doc(JOURNEY_ID).collection("health_logs").doc("2026-12-12").update({
      takenTabletNames: tooMany,
      updatedByUid: MOTHER_UID,
      updatedAt: pastTime(500),
    })
  );
});

test("Husband checklist (partner_tasks) supports couple CRUD, Kotlin list query, and blocks outsiders/invalid writes", async () => {
  const motherDb = testEnv.authenticatedContext(MOTHER_UID).firestore();
  const fatherDb = testEnv.authenticatedContext(FATHER_UID).firestore();
  const outsiderDb = testEnv.authenticatedContext(OUTSIDER_UID).firestore();
  const created = pastTime(10000);

  await assertSucceeds(
    motherDb.collection("journeys").doc(JOURNEY_ID).set({
      creatorUid: MOTHER_UID,
      memberUids: [MOTHER_UID],
      motherName: "Ananya",
      fatherName: "",
      babyNickname: "Little Lotus",
      dueDateEpochDay: 20900,
      inviteCode: INVITE_CODE,
      latestBlessing: "",
      latestBlessingFrom: "",
      triviaScore: 0,
      completedStoriesCount: 0,
      screenFreeMinutesTotal: 0,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    motherDb.collection("invites").doc(INVITE_CODE).set({
      journeyId: JOURNEY_ID,
      creatorUid: MOTHER_UID,
      creatorName: "Ananya",
      creatorRole: "MOTHER",
      claimed: false,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    fatherDb.collection("journeys").doc(JOURNEY_ID).update({
      memberUids: [MOTHER_UID, FATHER_UID],
      fatherName: "Rohan",
      updatedAt: pastTime(5000),
    })
  );

  // Father adds a hospital bag checklist task
  await assertSucceeds(
    fatherDb.collection("journeys").doc(JOURNEY_ID).collection("partner_tasks").doc("task_1").set({
      journeyId: JOURNEY_ID,
      memberUids: [MOTHER_UID, FATHER_UID],
      title: "Pack Maa's hospital gowns and slippers",
      category: "HOSPITAL_BAG",
      note: "Keep near bedroom closet",
      completed: false,
      createdByUid: FATHER_UID,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Mother lists tasks using exact Kotlin query & checks it off
  await assertSucceeds(
    motherDb.collection("journeys").doc(JOURNEY_ID).collection("partner_tasks")
      .where("memberUids", "array-contains", MOTHER_UID)
      .get()
  );
  await assertSucceeds(
    motherDb.collection("journeys").doc(JOURNEY_ID).collection("partner_tasks").doc("task_1").update({
      completed: true,
      updatedAt: pastTime(1000),
    })
  );

  // Unfiltered list, outsider read, and invalid category rejected
  await assertFails(
    fatherDb.collection("journeys").doc(JOURNEY_ID).collection("partner_tasks").get()
  );
  await assertFails(
    outsiderDb.collection("journeys").doc(JOURNEY_ID).collection("partner_tasks").doc("task_1").get()
  );
  await assertFails(
    fatherDb.collection("journeys").doc(JOURNEY_ID).collection("partner_tasks").doc("task_bad").set({
      journeyId: JOURNEY_ID,
      memberUids: [MOTHER_UID, FATHER_UID],
      title: "Invalid",
      category: "BOGUS",
      note: "",
      completed: false,
      createdByUid: FATHER_UID,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Father deletes task
  await assertSucceeds(
    fatherDb.collection("journeys").doc(JOURNEY_ID).collection("partner_tasks").doc("task_1").delete()
  );
});

test("Shared milestones & daily tasks sync: both mother and father can check off milestones, assign owners, and attribute completions while blocking outsiders", async () => {
  const motherDb = testEnv.authenticatedContext(MOTHER_UID).firestore();
  const fatherDb = testEnv.authenticatedContext(FATHER_UID).firestore();
  const outsiderDb = testEnv.authenticatedContext(OUTSIDER_UID).firestore();
  const created = pastTime(10000);

  await assertSucceeds(
    motherDb.collection("journeys").doc(JOURNEY_ID).set({
      creatorUid: MOTHER_UID,
      memberUids: [MOTHER_UID],
      motherName: "Ananya",
      fatherName: "",
      babyNickname: "Little Lotus",
      dueDateEpochDay: 20900,
      inviteCode: INVITE_CODE,
      latestBlessing: "",
      latestBlessingFrom: "",
      triviaScore: 0,
      completedStoriesCount: 0,
      screenFreeMinutesTotal: 0,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    motherDb.collection("invites").doc(INVITE_CODE).set({
      journeyId: JOURNEY_ID,
      creatorUid: MOTHER_UID,
      creatorName: "Ananya",
      creatorRole: "MOTHER",
      claimed: false,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    fatherDb.collection("journeys").doc(JOURNEY_ID).update({
      memberUids: [MOTHER_UID, FATHER_UID],
      fatherName: "Rohan",
      updatedAt: pastTime(5000),
    })
  );

  // Mother creates a shared pregnancy milestone
  await assertSucceeds(
    motherDb.collection("journeys").doc(JOURNEY_ID).collection("milestones").doc("ms_scan_20").set({
      journeyId: JOURNEY_ID,
      memberUids: [MOTHER_UID, FATHER_UID],
      title: "20-Week Anomaly Scan Together",
      content: "Listening to baby's heartbeat together",
      pregnancyWeek: 20,
      category: "SCAN",
      authorUid: MOTHER_UID,
      authorName: "Ananya",
      authorRole: "MOTHER",
      completed: false,
      completedByName: "",
      completedByRole: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Father (non-author partner) checks off the shared milestone in real-time
  await assertSucceeds(
    fatherDb.collection("journeys").doc(JOURNEY_ID).collection("milestones").doc("ms_scan_20").update({
      completed: true,
      completedByName: "Rohan",
      completedByRole: "FATHER",
      updatedAt: pastTime(1000),
    })
  );

  // Father still cannot rewrite Mother's milestone title/content (author-only edit rule preserved)
  await assertFails(
    fatherDb.collection("journeys").doc(JOURNEY_ID).collection("milestones").doc("ms_scan_20").update({
      title: "Overwritten by non-author",
      updatedAt: pastTime(500),
    })
  );

  // Outsider cannot check off milestone
  await assertFails(
    outsiderDb.collection("journeys").doc(JOURNEY_ID).collection("milestones").doc("ms_scan_20").update({
      completed: false,
      updatedAt: pastTime(500),
    })
  );

  // Joint responsibility with BOTH assignee & completion attribution
  await assertSucceeds(
    motherDb.collection("journeys").doc(JOURNEY_ID).collection("partner_tasks").doc("joint_1").set({
      journeyId: JOURNEY_ID,
      memberUids: [MOTHER_UID, FATHER_UID],
      title: "Finalize birth hospital route & emergency numbers",
      category: "DOCTOR_PREP",
      note: "Keep printed copy in hospital bag",
      completed: false,
      assignee: "BOTH",
      completedByName: "",
      completedByRole: "",
      createdByUid: MOTHER_UID,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    fatherDb.collection("journeys").doc(JOURNEY_ID).collection("partner_tasks").doc("joint_1").update({
      completed: true,
      completedByName: "Rohan",
      completedByRole: "FATHER",
      updatedAt: pastTime(1000),
    })
  );
  // Invalid assignee value rejected
  await assertFails(
    fatherDb.collection("journeys").doc(JOURNEY_ID).collection("partner_tasks").doc("joint_1").update({
      assignee: "STRANGER",
      updatedAt: pastTime(500),
    })
  );

  // Daily reminder check-off with parent attribution
  await assertSucceeds(
    motherDb.collection("journeys").doc(JOURNEY_ID).collection("reminders").doc("rem_sync_1").set({
      journeyId: JOURNEY_ID,
      memberUids: [MOTHER_UID, FATHER_UID],
      title: "Evening gentle walk together",
      timeLabel: "06:00 PM",
      hourOfDay: 18,
      minuteOfHour: 0,
      category: "MOVEMENT",
      lastCompletedDate: "",
      completedByName: "",
      completedByRole: "",
      soundCue: "BREEZE",
      enabled: true,
      createdByUid: MOTHER_UID,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    fatherDb.collection("journeys").doc(JOURNEY_ID).collection("reminders").doc("rem_sync_1").update({
      lastCompletedDate: "2026-12-15",
      completedByName: "Rohan",
      completedByRole: "FATHER",
      updatedAt: pastTime(1000),
    })
  );
});

test("Fetal kick sessions support couple logging, member sync, Kotlin list query, and reject invalid payloads or outsiders", async () => {
  const motherDb = testEnv.authenticatedContext(MOTHER_UID).firestore();
  const fatherDb = testEnv.authenticatedContext(FATHER_UID).firestore();
  const outsiderDb = testEnv.authenticatedContext(OUTSIDER_UID).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const created = pastTime(10000);

  await assertSucceeds(
    motherDb.collection("journeys").doc(JOURNEY_ID).set({
      creatorUid: MOTHER_UID,
      memberUids: [MOTHER_UID],
      motherName: "Ananya",
      fatherName: "",
      babyNickname: "Little Lotus",
      dueDateEpochDay: 20900,
      inviteCode: INVITE_CODE,
      latestBlessing: "",
      latestBlessingFrom: "",
      triviaScore: 0,
      completedStoriesCount: 0,
      screenFreeMinutesTotal: 0,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    motherDb.collection("invites").doc(INVITE_CODE).set({
      journeyId: JOURNEY_ID,
      creatorUid: MOTHER_UID,
      creatorName: "Ananya",
      creatorRole: "MOTHER",
      claimed: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Mother logs a kick session before Father joins
  const startMs = Date.now() - 900000;
  const kickTimes = Array.from({ length: 10 }, (_, idx) => startMs + idx * 60000);
  const endMs = kickTimes[kickTimes.length - 1];

  await assertSucceeds(
    motherDb.collection("journeys").doc(JOURNEY_ID).collection("kick_sessions").doc("kick_1").set({
      journeyId: JOURNEY_ID,
      memberUids: [MOTHER_UID],
      dateKey: "2026-12-17",
      startedAtMillis: startMs,
      endedAtMillis: endMs,
      durationSeconds: 540,
      kickCount: 10,
      kickTimestampsMillis: kickTimes,
      targetReached: true,
      strength: "LIVELY",
      note: "Active after warm milk",
      recordedByUid: MOTHER_UID,
      recordedByName: "Ananya",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Father joins journey and Mother syncs memberUids on kick_1
  await assertSucceeds(
    fatherDb.collection("journeys").doc(JOURNEY_ID).update({
      memberUids: [MOTHER_UID, FATHER_UID],
      fatherName: "Rohan",
      updatedAt: pastTime(5000),
    })
  );
  await assertSucceeds(
    motherDb.collection("journeys").doc(JOURNEY_ID).collection("kick_sessions").doc("kick_1").update({
      memberUids: [MOTHER_UID, FATHER_UID],
      updatedAt: pastTime(3000),
    })
  );

  // Father lists sessions using exact Kotlin query filter
  await assertSucceeds(
    fatherDb.collection("journeys").doc(JOURNEY_ID).collection("kick_sessions")
      .where("memberUids", "array-contains", FATHER_UID)
      .get()
  );

  // Reject unfiltered list, outsider, unauth, invalid strength, 0 kickCount, and extra id field
  await assertFails(
    fatherDb.collection("journeys").doc(JOURNEY_ID).collection("kick_sessions").get()
  );
  await assertFails(
    outsiderDb.collection("journeys").doc(JOURNEY_ID).collection("kick_sessions").doc("kick_1").get()
  );
  await assertFails(
    unauthDb.collection("journeys").doc(JOURNEY_ID).collection("kick_sessions").doc("kick_1").get()
  );
  await assertFails(
    motherDb.collection("journeys").doc(JOURNEY_ID).collection("kick_sessions").doc("kick_bad_strength").set({
      journeyId: JOURNEY_ID,
      memberUids: [MOTHER_UID, FATHER_UID],
      dateKey: "2026-12-17",
      startedAtMillis: startMs,
      endedAtMillis: endMs,
      durationSeconds: 540,
      kickCount: 5,
      kickTimestampsMillis: kickTimes.slice(0, 5),
      targetReached: false,
      strength: "EXTREME",
      note: "",
      recordedByUid: MOTHER_UID,
      recordedByName: "Ananya",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    motherDb.collection("journeys").doc(JOURNEY_ID).collection("kick_sessions").doc("kick_zero").set({
      journeyId: JOURNEY_ID,
      memberUids: [MOTHER_UID, FATHER_UID],
      dateKey: "2026-12-17",
      startedAtMillis: startMs,
      endedAtMillis: endMs,
      durationSeconds: 10,
      kickCount: 0,
      kickTimestampsMillis: [],
      targetReached: false,
      strength: "GENTLE",
      note: "",
      recordedByUid: MOTHER_UID,
      recordedByName: "Ananya",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    motherDb.collection("journeys").doc(JOURNEY_ID).collection("kick_sessions").doc("kick_extra_id").set({
      id: "kick_extra_id",
      journeyId: JOURNEY_ID,
      memberUids: [MOTHER_UID, FATHER_UID],
      dateKey: "2026-12-17",
      startedAtMillis: startMs,
      endedAtMillis: endMs,
      durationSeconds: 60,
      kickCount: 2,
      kickTimestampsMillis: kickTimes.slice(0, 2),
      targetReached: false,
      strength: "STEADY",
      note: "",
      recordedByUid: MOTHER_UID,
      recordedByName: "Ananya",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Member can delete kick session
  await assertSucceeds(
    motherDb.collection("journeys").doc(JOURNEY_ID).collection("kick_sessions").doc("kick_1").delete()
  );
});

test("Members can set the parents' names and mark that they read to baby", async () => {
  const created = pastTime(10000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("journeys").doc(JOURNEY_ID).set({
      creatorUid: MOTHER_UID,
      memberUids: [MOTHER_UID, FATHER_UID],
      motherName: "Priya",
      fatherName: "Arjun",
      babyNickname: "Little Lotus",
      dueDateEpochDay: 20900,
      inviteCode: INVITE_CODE,
      latestBlessing: "",
      latestBlessingFrom: "",
      triviaScore: 0,
      completedStoriesCount: 0,
      screenFreeMinutesTotal: 0,
      createdAt: created,
      updatedAt: created,
    });
  });
  const journeyFor = (uid) =>
    testEnv.authenticatedContext(uid).firestore().collection("journeys").doc(JOURNEY_ID);
  const father = journeyFor(FATHER_UID);

  await assertSucceeds(father.update({ motherCalled: "Amma", fatherCalled: "Appa", updatedAt: pastTime(1000) }));
  await assertSucceeds(father.update({ motherCalled: "", fatherCalled: "", updatedAt: pastTime(1000) }));
  await assertSucceeds(father.update({ fatherReadEpochDay: 20800, updatedAt: pastTime(1000) }));

  await assertFails(father.update({ fatherCalled: "A".repeat(21), updatedAt: pastTime(1000) }));
  await assertFails(father.update({ fatherCalled: 5, updatedAt: pastTime(1000) }));
  await assertFails(father.update({ fatherReadEpochDay: "today", updatedAt: pastTime(1000) }));
  await assertFails(journeyFor(OUTSIDER_UID).update({ fatherCalled: "Appa", updatedAt: pastTime(1000) }));
});
