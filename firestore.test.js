const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const PARENT_UID = "parent_001";
const OTHER_UID = "parent_002";
const ADMIN_UID = "admin_001";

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

test("Unauthenticated user cannot read or write students", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("students").get());
  await assertFails(db.collection("users").doc(PARENT_UID).get());
  await assertFails(db.collection("teachers").get());
});

test("Parent can create and update own profile but cannot escalate role to admin", async () => {
  const parentDb = testEnv.authenticatedContext(PARENT_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertSucceeds(
    parentDb.collection("users").doc(PARENT_UID).set({
      userId: PARENT_UID,
      fullName: "Bunda Aisyah",
      email: "bunda@example.com",
      phoneNumber: "08123456789",
      branchId: "pancasila",
      role: "parent",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    parentDb.collection("users").doc(PARENT_UID).update({
      phoneNumber: "08129999888",
      branchId: "blki",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Escalation attempt must fail
  await assertFails(
    parentDb.collection("users").doc(PARENT_UID).update({
      role: "admin",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Creating directly as admin must fail
  await assertFails(
    parentDb.collection("users").doc(OTHER_UID).set({
      userId: OTHER_UID,
      fullName: "Fake Admin",
      branchId: "kota_baru",
      role: "admin",
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Student database isolates records per parent and grants admin access", async () => {
  const parentDb = testEnv.authenticatedContext(PARENT_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: "arezlapez30@gmail.com",
      email_verified: true,
    })
    .firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    parentDb.collection("students").doc("stu_1").set({
      userId: PARENT_UID,
      branchId: "pancasila",
      fullName: "Muhammad Al-Fatih",
      nis: "ANS-2026-001",
      className: "TK A - Al-Fatih",
      homeroomTeacher: "Ustadzah Nurul Hidayah, S.Pd.I",
      gender: "L",
      birthDate: "2021-05-12",
      parentName: "Bunda Aisyah",
      parentPhone: "08123456789",
      parentEmail: "bunda@example.com",
      photoUri: "",
      address: "Jl. Pancasila",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Parent filtered query succeeds
  await assertSucceeds(
    parentDb.collection("students").where("userId", "==", PARENT_UID).get()
  );

  // Unfiltered query by non-admin fails
  await assertFails(parentDb.collection("students").get());

  // Cross-user read & write denied
  await assertFails(otherDb.collection("students").doc("stu_1").get());
  await assertFails(
    otherDb.collection("students").doc("stu_1").update({
      fullName: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Verified admin can list all and read cross-user student
  await assertSucceeds(adminDb.collection("students").get());
  await assertSucceeds(adminDb.collection("students").doc("stu_1").get());

  // Unverified spoofed email cannot access admin
  const spoofDb = testEnv
    .authenticatedContext("spoof_999", {
      email: "arezlapez30@gmail.com",
      email_verified: false,
    })
    .firestore();
  await assertFails(spoofDb.collection("students").get());
});

test("Invoice prevents parent from marking self as lunas while admin can verify", async () => {
  const parentDb = testEnv.authenticatedContext(PARENT_UID).firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: "arezlapez30@gmail.com",
      email_verified: true,
    })
    .firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    parentDb.collection("invoices").doc("inv_1").set({
      userId: PARENT_UID,
      studentId: "stu_1",
      studentName: "Muhammad Al-Fatih",
      branchId: "pancasila",
      title: "SPP Desember 2026",
      category: "spp",
      monthLabel: "Desember 2026",
      amountRupiah: 450000,
      dueDate: "2026-12-20",
      status: "belum_lunas",
      paymentMethod: "",
      paymentRef: "",
      paidAtStr: "",
      proofNote: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Parent cannot mark invoice as lunas directly
  await assertFails(
    parentDb.collection("invoices").doc("inv_1").update({
      status: "lunas",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Parent can submit payment proof -> menunggu_verifikasi
  await assertSucceeds(
    parentDb.collection("invoices").doc("inv_1").update({
      status: "menunggu_verifikasi",
      paymentMethod: "Transfer BSI",
      paymentRef: "TRF-123456",
      paidAtStr: "2026-12-19",
      proofNote: "Sudah transfer via BSI Mobile",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Admin can verify and mark lunas
  await assertSucceeds(
    adminDb.collection("invoices").doc("inv_1").update({
      status: "lunas",
      paidAtStr: "2026-12-19",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Teachers and announcements are readable by signed-in users but writable only by admin", async () => {
  const parentDb = testEnv.authenticatedContext(PARENT_UID).firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: "arezlapez30@gmail.com",
      email_verified: true,
    })
    .firestore();
  const ts = new Date(Date.now() - 2000);

  await assertFails(
    parentDb.collection("announcements").doc("ann_1").set({
      branchId: "all",
      title: "Fake Announcement",
      body: "Not allowed",
      category: "pengumuman",
      dateStr: "2026-12-19",
      authorName: "Parent",
      pinned: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    adminDb.collection("announcements").doc("ann_1").set({
      branchId: "panglima_aim",
      title: "Lomba Tahfidz Panglima Aim",
      body: "Pendaftaran dibuka.",
      category: "lomba",
      dateStr: "2026-12-26",
      authorName: "Admin Panglima Aim",
      pinned: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(parentDb.collection("announcements").get());
  await assertSucceeds(parentDb.collection("teachers").get());
});
