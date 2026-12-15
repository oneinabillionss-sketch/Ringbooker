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
const SAVE_ID = "tpw_save";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validSavePayload(uid) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    promotionName: "Titan Pro Wrestling",
    shortName: "TPW",
    style: "SPORTS_ENTERTAINMENT",
    tagline: "Global juggernaut",
    week: 1,
    cash: 9500000,
    prestige: 88,
    tvRating: 2.65,
    tvNetwork: "StreamMax Prime",
    nextShowName: "Monday Warzone #1",
    pleWeek: false,
    lastShowRating: 0,
    createdAt: now,
    updatedAt: now,
  };
}

function validWrestlerPayload() {
  const now = new Date(Date.now() - 2000);
  return {
    name: "Cody Vance",
    nickname: "The American Prodigy",
    promotionStatus: "ACTIVE",
    contractType: "WRITTEN",
    disposition: "FACE",
    push: "MAIN_EVENT",
    division: "HEAVYWEIGHT",
    gimmick: "Fighting Quarterback",
    finisher: "Crossroads Cutter",
    brawl: 82,
    speed: 78,
    technical: 84,
    charisma: 94,
    overness: 93,
    stamina: 92,
    morale: 84,
    temperament: 92,
    fatigue: 18,
    tagChemistry: 84,
    salary: 45000,
    wins: 9,
    losses: 0,
    tagPartnerId: "tpw_jey",
    tagPartnerName: "Jey Manu",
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

test("Unauthenticated user cannot read or write saves or subcollections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("saves").get());
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saves")
      .doc(SAVE_ID)
      .set(validSavePayload(ALICE_UID))
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saves")
      .doc(SAVE_ID)
      .collection("wrestlers")
      .get()
  );
});

test("Owner can create, update, and list PromotionSave and subcollections", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const saveRef = aliceDb.collection("users").doc(ALICE_UID).collection("saves").doc(SAVE_ID);

  await assertSucceeds(saveRef.set(validSavePayload(ALICE_UID)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("saves").get());

  // Partial update on PromotionSave preserving createdAt & userId
  await assertSucceeds(
    saveRef.update({
      week: 2,
      cash: 9800000,
      lastShowRating: 86,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Wrestler create + update (including fatigue/morale rest & show commit fields)
  const wrestlerRef = saveRef.collection("wrestlers").doc("tpw_cody");
  await assertSucceeds(wrestlerRef.set(validWrestlerPayload()));
  await assertSucceeds(
    wrestlerRef.update({
      overness: 95,
      stamina: 80,
      morale: 90,
      fatigue: 32,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Card segment create
  const now = new Date(Date.now() - 1000);
  await assertSucceeds(
    saveRef.collection("card_segments").doc("seg_1").set({
      orderIndex: 0,
      kind: "MATCH",
      segmentType: "Singles Match",
      participantIds: ["tpw_cody", "tpw_roman"],
      participantNames: ["Cody Vance", "Roman Thorne"],
      winnerId: "tpw_cody",
      winnerName: "Cody Vance",
      finishType: "CLEAN_PIN",
      titleId: "tpw_world",
      titleName: "TPW World",
      feudId: "feud_1",
      durationMinutes: 22,
      mainEvent: true,
      aiNotes: "Blockbuster title defense.",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Show history create with backstageEvents
  await assertSucceeds(
    saveRef.collection("shows").doc("week_1").set({
      showName: "Monday Warzone #1",
      week: 1,
      pleShow: false,
      overallRating: 88,
      crowdScore: 90,
      matchScore: 86,
      tvRating: 2.8,
      attendance: 18500,
      netProfit: 450000,
      headline: "Strong show!",
      segmentSummaries: ["Cody Vance def. Roman Thorne (90%)"],
      backstageEvents: ["Locker Room Leadership: Cody Vance kept morale high backstage."],
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Cross-user isolation blocks Bob from reading or modifying Alice saves", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("saves").doc(SAVE_ID).set(validSavePayload(ALICE_UID))
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("saves").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("saves").doc(SAVE_ID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("saves").doc(SAVE_ID).update({
      cash: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Security bounds reject ghost fields, @DocumentId id key, future timestamps, and immutable tampering", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const saveRef = aliceDb.collection("users").doc(ALICE_UID).collection("saves").doc(SAVE_ID);
  await assertSucceeds(saveRef.set(validSavePayload(ALICE_UID)));

  // Reject ghost field (Shadow Update)
  await assertFails(
    saveRef.update({
      cash: 999999999,
      isAdminOverride: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    saveRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    saveRef.update({
      cash: 9000000,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject @DocumentId 'id' field in payload
  const badWrestler = validWrestlerPayload();
  badWrestler.id = "tpw_fake";
  await assertFails(saveRef.collection("wrestlers").doc("tpw_fake").set(badWrestler));

  // Reject out-of-range hidden fatigue / temperament (> 100)
  const validWrestlerRef = saveRef.collection("wrestlers").doc("tpw_cody");
  await assertSucceeds(validWrestlerRef.set(validWrestlerPayload()));
  await assertFails(
    validWrestlerRef.update({
      fatigue: 120,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Allow valid VERBAL contractType update and reject invalid contractType
  await assertSucceeds(
    validWrestlerRef.update({
      contractType: "VERBAL",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    validWrestlerRef.update({
      contractType: "LIFETIME",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Owner can edit titles/promotion and delete wrestlers, titles, and save files", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const saveRef = aliceDb.collection("users").doc(ALICE_UID).collection("saves").doc(SAVE_ID);
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(saveRef.set(validSavePayload(ALICE_UID)));

  // Promotion metadata edit
  await assertSucceeds(
    saveRef.update({
      promotionName: "Titan Global Pro",
      shortName: "TGP",
      style: "WORKRATE_HYBRID",
      tvNetwork: "Prime Wrestling Network",
      nextShowName: "TGP Supercard",
      prestige: 92,
      tvRating: 3.1,
      cash: 12000000,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Title create, full DB edit (including tier), and delete
  const titleRef = saveRef.collection("titles").doc("tgp_world");
  await assertSucceeds(
    titleRef.set({
      name: "TGP World Championship",
      shortName: "TGP World",
      tier: "WORLD",
      prestige: 90,
      holderId: "tpw_cody",
      holderName: "Cody Vance",
      defenses: 3,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    titleRef.update({
      name: "TGP Undisputed Title",
      shortName: "Undisputed",
      tier: "MIDCARD",
      prestige: 94,
      holderId: "",
      holderName: "Vacant",
      defenses: 0,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob cannot delete Alice's title or save
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("saves").doc(SAVE_ID).collection("titles").doc("tgp_world").delete()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("saves").doc(SAVE_ID).delete()
  );

  // Owner can delete title and save
  await assertSucceeds(titleRef.delete());
  await assertSucceeds(saveRef.delete());
});

test("Owner can manage NXT brandStatus, ticket pricing, rivals, sponsors, arena bookings, and press conferences", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const saveRef = aliceDb.collection("users").doc(ALICE_UID).collection("saves").doc(SAVE_ID);
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(saveRef.set(validSavePayload(ALICE_UID)));

  // Ticket pricing baseline + one-show override + default arena tier
  await assertSucceeds(
    saveRef.update({
      baseTicketPrice: 80,
      nextShowTicketPrice: 125,
      defaultVenueTier: "STADIUM",
      selectedArenaId: "arena_msg",
      selectedArenaName: "Madison Square Garden",
      selectedArenaCity: "New York, NY, USA",
      selectedArenaCapacity: 19500,
      selectedArenaTier: "ARENA",
      mediaBuzz: 12,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject out-of-bounds ticket price
  await assertFails(
    saveRef.update({
      baseTicketPrice: 5,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // NXT prospect call-up & per-wrestler merch sales
  const nxtRef = saveRef.collection("wrestlers").doc("wwe_nxt_tony");
  const nxtPayload = {
    ...validWrestlerPayload(),
    name: "Tony D'Angelo",
    brandStatus: "NXT",
    weeklyMerchSales: 4200,
    totalMerchSales: 4200,
  };
  await assertSucceeds(nxtRef.set(nxtPayload));
  await assertSucceeds(
    nxtRef.update({
      brandStatus: "MAIN",
      weeklyMerchSales: 18500,
      totalMerchSales: 22700,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    nxtRef.update({
      brandStatus: "ROH",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Rival promotion + aggressiveness meter
  const rivalRef = saveRef.collection("rivals").doc("aew");
  await assertSucceeds(
    rivalRef.set({
      presetId: "aew",
      name: "All Elite Wrestling",
      shortName: "AEW",
      circuit: "MAJOR_TV",
      style: "WORKRATE_HYBRID",
      prestige: 86,
      tvRating: 2.15,
      cash: 9000000,
      aggressiveness: 82,
      lastShowName: "AEW Dynamite",
      lastShowRating: 85,
      topChampion: "Swerve Strickland",
      recentHeadline: "AEW Dynamite scores big!",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    rivalRef.update({
      aggressiveness: 95,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    rivalRef.update({
      aggressiveness: 150,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Sponsor deal sign & payout countdown
  const sponsorRef = saveRef.collection("sponsors").doc("sp_prime");
  await assertSucceeds(
    sponsorRef.set({
      brandName: "Apex Energy",
      category: "Beverage",
      advertiserPrestige: 88,
      minPromotionPrestige: 75,
      weeklyPayout: 145000,
      signingBonus: 320000,
      merchBoostPercent: 12,
      weeksRemaining: 8,
      status: "AVAILABLE",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    sponsorRef.update({
      status: "ACTIVE",
      weeksRemaining: 7,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Worldwide Arena Booking
  const bookingRef = saveRef.collection("arena_bookings").doc("week_2");
  await assertSucceeds(
    bookingRef.set({
      weekNumber: 2,
      arenaId: "arena_tokyo_dome",
      arenaName: "Tokyo Dome",
      city: "Tokyo",
      country: "Japan",
      tier: "STADIUM",
      capacity: 55000,
      rentalCost: 620000,
      prestigeBonus: 18,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Press conference record (append-only, immutable)
  const pressRef = saveRef.collection("press_conferences").doc("press_1");
  await assertSucceeds(
    pressRef.set({
      week: 1,
      showName: "Monday Night RAW",
      reporterOutlet: "WrestleTalk Wire",
      question: "How will you answer aggressive rival expansion?",
      userResponse: "We focus on putting on five-star main events for our fans.",
      headline: "Booker Promises Five-Star Main Events",
      mediaReaction: "Press applauded the confident focus.",
      prestigeDelta: 2,
      moraleDelta: 4,
      ticketBuzzDelta: 6,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    pressRef.update({
      prestigeDelta: 50,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob isolation on new subcollections
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("saves").doc(SAVE_ID).collection("rivals").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("saves").doc(SAVE_ID).collection("sponsors").get());
});

test("Owner can manage TRIOS division, contractExpiryWeek, Continental Classic tournaments/matches, and expiring contract_targets", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const saveRef = aliceDb.collection("users").doc(ALICE_UID).collection("saves").doc(SAVE_ID);
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(saveRef.set(validSavePayload(ALICE_UID)));

  // TRIOS division wrestler with contractExpiryWeek
  const triosWrestlerRef = saveRef.collection("wrestlers").doc("aew_pac");
  await assertSucceeds(
    triosWrestlerRef.set({
      ...validWrestlerPayload(),
      name: "PAC",
      division: "TRIOS",
      contractExpiryWeek: 12,
    })
  );
  await assertSucceeds(
    triosWrestlerRef.update({
      contractExpiryWeek: 60,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // TRIOS championship tier
  const triosTitleRef = saveRef.collection("titles").doc("aew_trios");
  await assertSucceeds(
    triosTitleRef.set({
      name: "AEW World Trios Championship",
      shortName: "AEW Trios",
      tier: "TRIOS",
      prestige: 84,
      holderId: "aew_pac",
      holderName: "Death Riders",
      defenses: 4,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Tournament & round-robin match
  const tourRef = saveRef.collection("tournaments").doc("c2_y1");
  await assertSucceeds(
    tourRef.set({
      year: 1,
      status: "PLANNED",
      startWeek: 41,
      blueEntrantIds: ["b1", "b2", "b3", "b4", "b5", "b6"],
      blueEntrantNames: ["B1", "B2", "B3", "B4", "B5", "B6"],
      goldEntrantIds: ["g1", "g2", "g3", "g4", "g5", "g6"],
      goldEntrantNames: ["G1", "G2", "G3", "G4", "G5", "G6"],
      championId: "",
      championName: "",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    tourRef.update({
      status: "IN_PROGRESS",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  const matchRef = saveRef.collection("tournament_matches").doc("c2_y1_blue_r1_m1");
  await assertSucceeds(
    matchRef.set({
      tournamentId: "c2_y1",
      year: 1,
      stage: "BLUE",
      roundNumber: 1,
      scheduledWeek: 41,
      wrestlerAId: "b1",
      wrestlerAName: "B1",
      wrestlerBId: "b2",
      wrestlerBName: "B2",
      preselectedWinnerId: "b1",
      preselectedWinnerName: "B1",
      preselectedFinish: "CLEAN_PIN",
      queuedOnCard: false,
      completed: false,
      actualWinnerId: "",
      actualWinnerName: "",
      actualFinish: "",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    matchRef.update({
      queuedOnCard: true,
      completed: true,
      actualWinnerId: "b1",
      actualWinnerName: "B1",
      actualFinish: "CLEAN_PIN",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject invalid stage on tournament_matches
  await assertFails(
    matchRef.update({
      stage: "ROYAL_RUMBLE",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Expiring rival contract target
  const targetRef = saveRef.collection("contract_targets").doc("target_sami");
  await assertSucceeds(
    targetRef.set({
      wrestlerId: "wwe_sami",
      name: "Sami Zayn",
      nickname: "Underdog from the Underground",
      currentPromotion: "WWE",
      disposition: "FACE",
      push: "MAIN_EVENT",
      division: "HEAVYWEIGHT",
      gimmick: "Beloved Workhorse",
      finisher: "Helluva Kick",
      brawl: 84,
      speed: 82,
      technical: 87,
      charisma: 93,
      overness: 91,
      salary: 38000,
      expiryWeek: 8,
      status: "AVAILABLE",
      offeredContractType: "WRITTEN",
      offeredTermWeeks: 48,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    targetRef.update({
      status: "PRE_SIGNED",
      offeredContractType: "WRITTEN",
      offeredTermWeeks: 48,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob isolation
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("saves").doc(SAVE_ID).collection("tournaments").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("saves").doc(SAVE_ID).collection("tournament_matches").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("saves").doc(SAVE_ID).collection("contract_targets").get());
});

test("CardSegment allows 20-entrant Battle Royale with ELIMINATION finish and rejects 31 entrants", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const saveRef = aliceDb.collection("users").doc(ALICE_UID).collection("saves").doc(SAVE_ID);
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(saveRef.set(validSavePayload(ALICE_UID)));

  const ids20 = Array.from({ length: 20 }, (_, i) => `star_${i + 1}`);
  const names20 = Array.from({ length: 20 }, (_, i) => `Star ${i + 1}`);
  await assertSucceeds(
    saveRef.collection("card_segments").doc("seg_br_20").set({
      orderIndex: 0,
      kind: "MATCH",
      segmentType: "Casino Battle Royale",
      participantIds: ids20,
      participantNames: names20,
      winnerId: "star_1",
      winnerName: "Star 1",
      finishType: "ELIMINATION",
      titleId: "",
      titleName: "",
      feudId: "",
      durationMinutes: 25,
      mainEvent: true,
      aiNotes: "20-star Casino Battle Royale",
      createdAt: now,
      updatedAt: now,
    })
  );

  const ids31 = Array.from({ length: 31 }, (_, i) => `star_${i + 1}`);
  const names31 = Array.from({ length: 31 }, (_, i) => `Star ${i + 1}`);
  await assertFails(
    saveRef.collection("card_segments").doc("seg_br_31").set({
      orderIndex: 1,
      kind: "MATCH",
      segmentType: "Royal Rumble",
      participantIds: ids31,
      participantNames: names31,
      winnerId: "star_1",
      winnerName: "Star 1",
      finishType: "ELIMINATION",
      titleId: "",
      titleName: "",
      feudId: "",
      durationMinutes: 30,
      mainEvent: true,
      aiNotes: "",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Wrestler and ExpiringContractTarget support hidden attitude and priority fields while rejecting invalid values", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const saveRef = aliceDb.collection("users").doc(ALICE_UID).collection("saves").doc(SAVE_ID);
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(saveRef.set(validSavePayload(ALICE_UID)));

  const wRef = saveRef.collection("wrestlers").doc("tpw_mercenary");
  await assertSucceeds(
    wRef.set({
      ...validWrestlerPayload(),
      attitude: "MERCENARY",
      moneyPriority: 95,
      cardPositionPriority: 88,
      friendshipPriority: 40,
      loyaltyPriority: 20,
    })
  );

  await assertSucceeds(
    wRef.update({
      attitude: "LOYALIST",
      loyaltyPriority: 92,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject invalid attitude enum and out-of-range priority
  await assertFails(
    wRef.update({
      attitude: "REBEL",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    wRef.update({
      moneyPriority: 150,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(
    saveRef.collection("contract_targets").doc("target_ambitious").set({
      wrestlerId: "aew_star",
      name: "Rising Ace",
      nickname: "The Blueprint",
      currentPromotion: "AEW",
      disposition: "HEEL",
      push: "UPPER_MIDCARD",
      division: "HEAVYWEIGHT",
      gimmick: "Calculated Technician",
      finisher: "Zero Hour",
      brawl: 80,
      speed: 86,
      technical: 91,
      charisma: 85,
      overness: 88,
      morale: 48,
      temperament: 70,
      attitude: "AMBITIOUS",
      moneyPriority: 82,
      cardPositionPriority: 94,
      friendshipPriority: 50,
      loyaltyPriority: 30,
      salary: 32000,
      expiryWeek: 10,
      status: "AVAILABLE",
      offeredContractType: "WRITTEN",
      offeredTermWeeks: 48,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Rules enforce bookingVision, wrestler injuries/partnerships, tournament divisions, and rival financials/buyouts", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const saveRef = aliceDb.collection("users").doc(ALICE_UID).collection("saves").doc(SAVE_ID);
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    saveRef.set({
      ...validSavePayload(ALICE_UID),
      bookingVision: "Showcase Women's division & Trios long-term storytelling",
    })
  );
  await assertSucceeds(
    saveRef.update({
      bookingVision: "Elevated workrate classics and Forbidden Door crossovers",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  const wRef = saveRef.collection("wrestlers").doc("aew_partner_star");
  await assertSucceeds(
    wRef.set({
      ...validWrestlerPayload(),
      name: "Kazuchika Okada",
      injuryName: "Acromioclavicular Separation",
      injuryWeeksRemaining: 6,
      partnerPromotion: "NJPW",
      partnershipDealType: "DUAL_CONTRACT",
    })
  );
  await assertSucceeds(
    wRef.update({
      injuryWeeksRemaining: 5,
      partnershipDealType: "PER_APPEARANCE",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    wRef.update({
      partnershipDealType: "LIFETIME_LOAN",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    wRef.update({
      injuryWeeksRemaining: 200,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  const womensTourRef = saveRef.collection("tournaments").doc("c2_womens_w10");
  await assertSucceeds(
    womensTourRef.set({
      year: 1,
      division: "WOMENS",
      status: "IN_PROGRESS",
      startWeek: 10,
      blueEntrantIds: ["b1", "b2", "b3", "b4", "b5", "b6"],
      blueEntrantNames: ["B1", "B2", "B3", "B4", "B5", "B6"],
      goldEntrantIds: ["g1", "g2", "g3", "g4", "g5", "g6"],
      goldEntrantNames: ["G1", "G2", "G3", "G4", "G5", "G6"],
      championId: "",
      championName: "",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    womensTourRef.update({
      division: "CRUISERWEIGHT",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  const rivalRef = saveRef.collection("rivals").doc("tna");
  await assertSucceeds(
    rivalRef.set({
      presetId: "tna",
      name: "TNA Wrestling",
      shortName: "TNA",
      circuit: "NATIONAL",
      style: "WORKRATE_HYBRID",
      prestige: 74,
      tvRating: 0.95,
      cash: 420000,
      aggressiveness: 60,
      lastShowName: "TNA Impact",
      lastShowRating: 72,
      topChampion: "Moose",
      recentHeadline: "TNA seeks strategic buyout partner.",
      weeklyRevenue: 210000,
      weeklyExpenses: 245000,
      lastNetProfit: -35000,
      consecutiveLossWeeks: 3,
      financialStatus: "FOR_SALE",
      buyoutTargetPromotion: "WWE",
      buyoutAskingPrice: 1034000,
      ownedByPromotion: "",
      partneredWithAew: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    rivalRef.update({
      financialStatus: "ACQUIRED",
      ownedByPromotion: "WWE",
      buyoutTargetPromotion: "",
      buyoutAskingPrice: 0,
      partneredWithAew: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    rivalRef.update({
      financialStatus: "PRIVATIZED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Rules support releaseRequested, 6-month sponsor exposure/renewal rules, and NON_COMPETE targets", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const saveRef = aliceDb.collection("users").doc(ALICE_UID).collection("saves").doc(SAVE_ID);
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(saveRef.set(validSavePayload(ALICE_UID)));

  // Wrestler releaseRequested boolean create & update
  const wRef = saveRef.collection("wrestlers").doc("tpw_unhappy");
  await assertSucceeds(
    wRef.set({
      ...validWrestlerPayload(),
      morale: 34,
      releaseRequested: true,
    })
  );
  await assertSucceeds(
    wRef.update({
      releaseRequested: false,
      morale: 64,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    wRef.update({
      releaseRequested: "yes",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Sponsor 6-month (24w) exposure + 90-day renewal fields
  const sponsorRef = saveRef.collection("sponsors").doc("sp_mega_energy");
  await assertSucceeds(
    sponsorRef.set({
      brandName: "Apex Energy",
      category: "Beverage",
      advertiserPrestige: 88,
      minPromotionPrestige: 70,
      minExposureLevel: 62,
      weeklyPayout: 145000,
      signingBonus: 320000,
      merchBoostPercent: 12,
      weeksRemaining: 24,
      status: "ACTIVE",
      signedAtPrestige: 80,
      signedAtExposure: 72,
      renewalStatus: "NONE",
      lastEvaluatedWeek: 1,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    sponsorRef.update({
      weeksRemaining: 28,
      weeklyPayout: 175000,
      signingBonus: 262500,
      signedAtPrestige: 88,
      signedAtExposure: 82,
      renewalStatus: "RENEWED",
      lastEvaluatedWeek: 20,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    sponsorRef.update({
      renewalStatus: "REFUSED",
      lastEvaluatedWeek: 21,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    sponsorRef.update({
      renewalStatus: "AUTO_EXTEND",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // 90-day NON_COMPETE & CLEARED_FREE_AGENT target statuses
  const ncRef = saveRef.collection("contract_targets").doc("nc_wwe_star");
  await assertSucceeds(
    ncRef.set({
      wrestlerId: "wwe_star_nc",
      name: "Notice Period Star",
      nickname: "The Freebird",
      currentPromotion: "WWE",
      disposition: "FACE",
      push: "UPPER_MIDCARD",
      division: "HEAVYWEIGHT",
      gimmick: "Veteran Workhorse",
      finisher: "Midnight Express",
      brawl: 82,
      speed: 84,
      technical: 88,
      charisma: 86,
      overness: 84,
      salary: 32000,
      expiryWeek: 13,
      status: "NON_COMPETE",
      offeredContractType: "WRITTEN",
      offeredTermWeeks: 48,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    ncRef.update({
      status: "CLEARED_FREE_AGENT",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("PromotionSave enforces valid GameDifficulty enum tiers on create and update", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const saveRef = aliceDb.collection("users").doc(ALICE_UID).collection("saves").doc("diff_save");

  await assertSucceeds(
    saveRef.set({
      ...validSavePayload(ALICE_UID),
      difficulty: "BEGINNER",
    })
  );

  for (const tier of ["EASY", "INTERMEDIATE", "EXPERT", "DIABOLICAL"]) {
    await assertSucceeds(
      saveRef.update({
        difficulty: tier,
        updatedAt: new Date(Date.now() - 500),
      })
    );
  }

  await assertFails(
    saveRef.update({
      difficulty: "NIGHTMARE",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    saveRef.update({
      difficulty: 5,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

