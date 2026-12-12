// Role-Based Authentication & Firestore Classroom Sync (Hybrid Student Guest + Teacher Login)
import {
  getAuth,
  onAuthStateChanged,
  GoogleAuthProvider,
  signInWithPopup,
  signInWithEmailAndPassword,
  createUserWithEmailAndPassword,
  updateProfile,
  signOut as firebaseSignOut
} from "https://www.gstatic.com/firebasejs/13.4.0/firebase-auth.js";
import {
  getFirestore,
  doc,
  getDoc,
  setDoc,
  addDoc,
  updateDoc,
  collection,
  query,
  orderBy,
  limit,
  getDocs,
  serverTimestamp
} from "https://www.gstatic.com/firebasejs/13.4.0/firebase-firestore.js";

const LOCAL_DEV_USER_KEY = "guru_sobat_local_dev_user";

function inferSuggestedRoleFromEmail(email = "") {
  const lower = String(email).trim().toLowerCase();
  if (
    lower.includes("@guru.") ||
    lower.includes(".guru.") ||
    lower.includes("@admin.belajar.id") ||
    lower.startsWith("guru.") ||
    lower.startsWith("teacher.")
  ) {
    return "teacher";
  }
  return "student";
}

function isBelajarIdEmail(email = "") {
  const lower = String(email).trim().toLowerCase();
  return lower.endsWith(".belajar.id") || lower.endsWith("@belajar.id");
}

function formatFirebaseAuthError(err) {
  const code = err?.code || "";
  switch (code) {
    case "auth/popup-closed-by-user":
      return "Login Google dibatalkan.";
    case "auth/popup-blocked":
      return "Popup login diblokir oleh browser. Izinkan popup lalu coba lagi.";
    case "auth/invalid-credential":
    case "auth/wrong-password":
    case "auth/user-not-found":
      return "Email atau kata sandi tidak cocok.";
    case "auth/email-already-in-use":
      return "Email ini sudah terdaftar. Silakan gunakan tab Masuk.";
    case "auth/weak-password":
      return "Kata sandi minimal 6 karakter.";
    case "auth/invalid-email":
      return "Format email tidak valid.";
    case "auth/operation-not-allowed":
      return "Metode login ini belum diaktifkan di Firebase Console.";
    default:
      return err?.message || "Terjadi kesalahan autentikasi.";
  }
}

const GuruSobatAuth = {
  _auth: null,
  _db: null,
  _initialized: false,
  _initPromise: null,
  currentUser: null,
  currentProfile: null,
  pendingGoogleProfile: null,
  _preferredRole: "student",

  isFirebaseAvailable() {
    return Boolean(window.FirebaseHybridAI?.isConfigured?.());
  },

  isAuthenticated() {
    return Boolean(this.currentProfile);
  },

  isTeacher() {
    return this.currentProfile?.role === "teacher";
  },

  isStudent() {
    return !this.currentProfile || this.currentProfile.role === "student";
  },

  getDisplayName() {
    return this.currentProfile?.displayName || "Siswa Merdeka";
  },

  getRole() {
    return this.currentProfile?.role || "student";
  },

  getClassId() {
    return this.currentProfile?.classId || "SMP1-7B";
  },

  async getIdToken() {
    if (!this._auth?.currentUser) return null;
    try {
      return await this._auth.currentUser.getIdToken();
    } catch {
      return null;
    }
  },

  async init() {
    if (this._initPromise) return this._initPromise;
    this._initPromise = (async () => {
      if (window.FirebaseHybridAI?.autoInitFromHosting) {
        await window.FirebaseHybridAI.autoInitFromHosting();
      }

      this.bindModalEvents();

      if (this.isFirebaseAvailable()) {
        try {
          const app = window.FirebaseHybridAI.getFirebaseApp();
          this._auth = getAuth(app);
          this._db = getFirestore(app);

          await new Promise((resolve) => {
            let resolvedOnce = false;
            onAuthStateChanged(this._auth, async (fbUser) => {
              if (!fbUser) {
                this.currentUser = null;
                this.currentProfile = null;
                this.pendingGoogleProfile = null;
              } else {
                this.currentUser = fbUser;
                await this.loadUserProfile(fbUser);
              }
              this.notifyStateChanged();
              if (!resolvedOnce) {
                resolvedOnce = true;
                resolve();
              }
            });
          });
        } catch (err) {
          console.warn("[GuruSobatAuth] Firebase Auth init warning:", err);
        }
      } else {
        // Local dev fallback (when running without Firebase config)
        try {
          const raw = localStorage.getItem(LOCAL_DEV_USER_KEY);
          if (raw) {
            this.currentProfile = JSON.parse(raw);
          }
        } catch {}
        this.notifyStateChanged();
      }

      this._initialized = true;
    })();
    return this._initPromise;
  },

  async loadUserProfile(fbUser) {
    if (!this._db || !fbUser) return null;
    try {
      const userRef = doc(this._db, "users", fbUser.uid);
      const snap = await getDoc(userRef);
      if (snap.exists()) {
        const data = snap.data();
        this.currentProfile = {
          uid: fbUser.uid,
          displayName: data.displayName || fbUser.displayName || "Pengguna",
          email: data.email || fbUser.email || "",
          role: data.role === "teacher" ? "teacher" : "student",
          classId: data.classId || "SMP1-7B",
          schoolName: data.schoolName || "SMP Negeri 1",
          faseCode: data.faseCode || "Fase D",
          isFirebaseBacked: true
        };
        this.pendingGoogleProfile = null;
        return this.currentProfile;
      }

      // First-time Google user: require profile completion (role, classId, schoolName)
      const email = fbUser.email || "";
      this.currentProfile = null;
      this.pendingGoogleProfile = {
        uid: fbUser.uid,
        email,
        suggestedName: fbUser.displayName || email.split("@")[0] || "Pengguna",
        suggestedRole: this._preferredRole === "teacher" ? "teacher" : inferSuggestedRoleFromEmail(email),
        isBelajarId: isBelajarIdEmail(email)
      };
      this.openAuthModal({ mode: "complete-profile", preferredRole: this.pendingGoogleProfile.suggestedRole });
      return null;
    } catch (err) {
      console.warn("[GuruSobatAuth] loadUserProfile warning:", err);
      this.currentProfile = {
        uid: fbUser.uid,
        displayName: fbUser.displayName || fbUser.email?.split("@")[0] || "Pengguna",
        email: fbUser.email || "",
        role: this._preferredRole === "teacher" ? "teacher" : inferSuggestedRoleFromEmail(fbUser.email || ""),
        classId: "SMP1-7B",
        schoolName: "SMP Negeri 1",
        faseCode: "Fase D",
        isFirebaseBacked: true
      };
      return this.currentProfile;
    }
  },

  async ensureClassroomDoc({ classId, name, schoolName, faseCode, teacherId }) {
    if (!this._db || !classId || !teacherId) return;
    try {
      const classRef = doc(this._db, "classrooms", classId);
      const snap = await getDoc(classRef);
      if (!snap.exists()) {
        await setDoc(classRef, {
          classId,
          name: name || `Kelas ${classId}`,
          schoolName: schoolName || "SMP Negeri 1",
          faseCode: faseCode || "Fase D",
          teacherId,
          createdAt: serverTimestamp()
        });
      }
    } catch (err) {
      console.warn("[GuruSobatAuth] ensureClassroomDoc warning:", err);
    }
  },

  async signInWithGoogle(preferredRole = "student") {
    this._preferredRole = preferredRole;
    if (!this.isFirebaseAvailable() || !this._auth) {
      throw new Error("Konfigurasi Firebase Web belum aktif. Gunakan Mode Dev Lokal atau isi konfigurasi Firebase.");
    }
    const provider = new GoogleAuthProvider();
    provider.setCustomParameters({ prompt: "select_account" });
    const cred = await signInWithPopup(this._auth, provider);
    const profile = await this.loadUserProfile(cred.user);
    this.notifyStateChanged();
    if (profile) {
      this.closeAuthModal();
    }
    return profile;
  },

  async signInWithEmail(email, password) {
    if (!this.isFirebaseAvailable() || !this._auth) {
      throw new Error("Konfigurasi Firebase Web belum aktif.");
    }
    const cred = await signInWithEmailAndPassword(this._auth, email.trim(), password);
    const profile = await this.loadUserProfile(cred.user);
    this.notifyStateChanged();
    if (profile) {
      this.closeAuthModal();
    }
    return profile;
  },

  async registerWithEmail({ displayName, email, password, role = "student", classId = "SMP1-7B", schoolName = "SMP Negeri 1", faseCode = "Fase D" }) {
    if (!this.isFirebaseAvailable() || !this._auth || !this._db) {
      throw new Error("Konfigurasi Firebase Web belum aktif.");
    }
    const cleanName = displayName.trim();
    const cleanEmail = email.trim();
    const cleanClassId = classId.trim() || "SMP1-7B";
    const cleanSchool = schoolName.trim() || "SMP Negeri 1";
    const normalizedRole = role === "teacher" ? "teacher" : "student";

    const cred = await createUserWithEmailAndPassword(this._auth, cleanEmail, password);
    if (cleanName) {
      await updateProfile(cred.user, { displayName: cleanName });
    }

    const userDoc = {
      uid: cred.user.uid,
      displayName: cleanName || cleanEmail.split("@")[0],
      email: cleanEmail,
      role: normalizedRole,
      classId: cleanClassId,
      faseCode,
      schoolName: cleanSchool,
      createdAt: serverTimestamp()
    };

    await setDoc(doc(this._db, "users", cred.user.uid), userDoc);
    if (normalizedRole === "teacher") {
      await this.ensureClassroomDoc({
        classId: cleanClassId,
        name: `Kelas ${cleanClassId}`,
        schoolName: cleanSchool,
        faseCode,
        teacherId: cred.user.uid
      });
    }

    this.currentProfile = { ...userDoc, isFirebaseBacked: true };
    this.pendingGoogleProfile = null;
    this.notifyStateChanged();
    this.closeAuthModal();
    return this.currentProfile;
  },

  async completeGoogleProfile({ displayName, role = "student", classId = "SMP1-7B", schoolName = "SMP Negeri 1", faseCode = "Fase D" }) {
    if (!this._db || !this.currentUser) {
      throw new Error("Sesi Google tidak ditemukan. Silakan masuk ulang.");
    }
    const cleanName = displayName.trim() || this.pendingGoogleProfile?.suggestedName || "Pengguna";
    const cleanClassId = classId.trim() || "SMP1-7B";
    const cleanSchool = schoolName.trim() || "SMP Negeri 1";
    const normalizedRole = role === "teacher" ? "teacher" : "student";

    const userDoc = {
      uid: this.currentUser.uid,
      displayName: cleanName,
      email: this.currentUser.email || this.pendingGoogleProfile?.email || "",
      role: normalizedRole,
      classId: cleanClassId,
      faseCode,
      schoolName: cleanSchool,
      createdAt: serverTimestamp()
    };

    await setDoc(doc(this._db, "users", this.currentUser.uid), userDoc);
    if (normalizedRole === "teacher") {
      await this.ensureClassroomDoc({
        classId: cleanClassId,
        name: `Kelas ${cleanClassId}`,
        schoolName: cleanSchool,
        faseCode,
        teacherId: this.currentUser.uid
      });
    }

    this.currentProfile = { ...userDoc, isFirebaseBacked: true };
    this.pendingGoogleProfile = null;
    this.notifyStateChanged();
    this.closeAuthModal();
    return this.currentProfile;
  },

  signInLocalDev({ displayName = "Guru Lokal", role = "teacher", classId = "SMP1-7B", schoolName = "SMP Negeri 1" }) {
    const profile = {
      uid: "local_dev_" + Date.now(),
      displayName: displayName.trim() || (role === "teacher" ? "Guru Lokal" : "Siswa Lokal"),
      email: role === "teacher" ? "guru@local.dev" : "siswa@local.dev",
      role: role === "teacher" ? "teacher" : "student",
      classId: classId.trim() || "SMP1-7B",
      schoolName: schoolName.trim() || "SMP Negeri 1",
      faseCode: "Fase D",
      isFirebaseBacked: false,
      isLocalDev: true
    };
    localStorage.setItem(LOCAL_DEV_USER_KEY, JSON.stringify(profile));
    this.currentProfile = profile;
    this.pendingGoogleProfile = null;
    this.notifyStateChanged();
    this.closeAuthModal();
    return profile;
  },

  async signOut() {
    localStorage.removeItem(LOCAL_DEV_USER_KEY);
    if (this._auth && this._auth.currentUser) {
      await firebaseSignOut(this._auth);
    }
    this.currentUser = null;
    this.currentProfile = null;
    this.pendingGoogleProfile = null;
    this.notifyStateChanged();
    this.closeAuthModal();
  },

  async syncStudentAlertToFirestore({ faseId = "fase_d", topicName = "Matematika", alertType = "answer_extraction", description = "" }) {
    if (!this._db || !this.currentUser || !this.currentProfile) return false;
    if (this.currentProfile.role !== "student") return false;
    const classId = this.currentProfile.classId || "SMP1-7B";
    try {
      await addDoc(collection(this._db, "classrooms", classId, "alerts"), {
        studentId: this.currentUser.uid,
        studentName: this.currentProfile.displayName || "Siswa Merdeka",
        faseCode: String(faseId).replace("_", " ").toUpperCase(),
        topicName: String(topicName).slice(0, 150),
        alertType: alertType === "cognitive_loop" ? "cognitive_loop" : "answer_extraction",
        description: String(description || "Memerlukan pendampingan guru.").slice(0, 2000),
        resolved: false,
        createdAt: serverTimestamp()
      });
      return true;
    } catch (err) {
      console.warn("[GuruSobatAuth] syncStudentAlertToFirestore warning:", err);
      return false;
    }
  },

  async fetchTeacherClassroomAlerts() {
    if (!this._db || !this.isTeacher()) return null;
    const classId = this.getClassId();
    try {
      const q = query(
        collection(this._db, "classrooms", classId, "alerts"),
        orderBy("createdAt", "desc"),
        limit(30)
      );
      const snap = await getDocs(q);
      return snap.docs.map((d) => {
        const data = d.data();
        const ts = data.createdAt?.toDate ? data.createdAt.toDate().toISOString() : new Date().toISOString();
        return {
          id: `fs_${d.id}`,
          firestoreId: d.id,
          student_name: data.studentName || "Siswa",
          fase_id: (data.faseCode || "fase_d").toLowerCase().replace(" ", "_"),
          topic_id: data.topicName || "Matematika",
          alert_type: data.alertType || "answer_extraction",
          description: data.description || "",
          timestamp: ts,
          resolved: Boolean(data.resolved)
        };
      });
    } catch (err) {
      console.warn("[GuruSobatAuth] fetchTeacherClassroomAlerts warning:", err);
      return null;
    }
  },

  async resolveTeacherClassroomAlert(firestoreId) {
    if (!this._db || !this.isTeacher() || !firestoreId) return false;
    const classId = this.getClassId();
    try {
      await updateDoc(doc(this._db, "classrooms", classId, "alerts", firestoreId), {
        resolved: true
      });
      return true;
    } catch (err) {
      console.warn("[GuruSobatAuth] resolveTeacherClassroomAlert warning:", err);
      return false;
    }
  },

  notifyStateChanged() {
    if (window.StudentApp && typeof window.StudentApp.studentName !== "undefined") {
      window.StudentApp.studentName = this.getDisplayName();
    }
    this.updateAuthUI();
    window.dispatchEvent(new CustomEvent("guru-sobat-auth-changed", {
      detail: {
        isAuthenticated: this.isAuthenticated(),
        isTeacher: this.isTeacher(),
        profile: this.currentProfile
      }
    }));
  },

  updateAuthUI() {
    const accountBtn = document.getElementById("btn-auth-account");
    const accountLabel = document.getElementById("auth-account-label");
    const accountIcon = document.getElementById("auth-account-icon");

    if (accountBtn && accountLabel && accountIcon) {
      if (this.currentProfile) {
        const isTeacher = this.isTeacher();
        accountIcon.textContent = isTeacher ? "👩‍🏫" : "🎓";
        accountLabel.textContent = `${this.currentProfile.displayName} (${isTeacher ? "Guru" : "Siswa"})`;
        accountBtn.className = isTeacher
          ? "text-xs bg-emerald-50 hover:bg-emerald-100 text-emerald-800 px-3 py-1.5 rounded-xl border border-emerald-200 font-semibold flex items-center gap-1.5 transition shadow-2xs cursor-pointer"
          : "text-xs bg-blue-50 hover:bg-blue-100 text-blue-800 px-3 py-1.5 rounded-xl border border-blue-200 font-semibold flex items-center gap-1.5 transition shadow-2xs cursor-pointer";
      } else {
        accountIcon.textContent = "👤";
        accountLabel.textContent = "Siswa (Tamu) • Masuk";
        accountBtn.className = "text-xs bg-slate-100 hover:bg-slate-200 text-slate-700 px-3 py-1.5 rounded-xl border border-slate-200 font-semibold flex items-center gap-1.5 transition cursor-pointer";
      }
    }

    // Teacher view gate
    const gate = document.getElementById("teacher-auth-gate");
    const dashboard = document.getElementById("teacher-dashboard-content");
    const gateNotSignedIn = document.getElementById("teacher-gate-signin");
    const gateWrongRole = document.getElementById("teacher-gate-wrong-role");
    const gateStudentName = document.getElementById("teacher-gate-student-name");
    const teacherBadge = document.getElementById("teacher-profile-badge");

    if (gate && dashboard) {
      if (this.isTeacher()) {
        gate.classList.add("hidden");
        dashboard.classList.remove("hidden");
        if (teacherBadge && this.currentProfile) {
          teacherBadge.textContent = `${this.currentProfile.displayName} • Kelas ${this.currentProfile.classId}`;
          teacherBadge.classList.remove("hidden");
        }
      } else {
        gate.classList.remove("hidden");
        dashboard.classList.add("hidden");
        if (this.isAuthenticated()) {
          gateNotSignedIn?.classList.add("hidden");
          gateWrongRole?.classList.remove("hidden");
          if (gateStudentName) {
            gateStudentName.textContent = this.currentProfile.displayName;
          }
        } else {
          gateNotSignedIn?.classList.remove("hidden");
          gateWrongRole?.classList.add("hidden");
        }
      }
    }
  },

  openAuthModal({ preferredRole = "student", mode = "login", reason = "" } = {}) {
    this._preferredRole = preferredRole;
    const modal = document.getElementById("auth-modal");
    if (!modal) return;

    const authFormsPanel = document.getElementById("auth-panel-forms");
    const completePanel = document.getElementById("auth-panel-complete");
    const accountPanel = document.getElementById("auth-panel-account");
    const reasonBanner = document.getElementById("auth-reason-banner");
    const errorEl = document.getElementById("auth-error-msg");
    const localDevBox = document.getElementById("auth-local-dev-box");

    if (errorEl) {
      errorEl.textContent = "";
      errorEl.classList.add("hidden");
    }

    if (reasonBanner) {
      if (reason) {
        reasonBanner.textContent = reason;
        reasonBanner.classList.remove("hidden");
      } else {
        reasonBanner.classList.add("hidden");
      }
    }

    if (localDevBox) {
      localDevBox.classList.toggle("hidden", this.isFirebaseAvailable());
    }

    // Determine which panel to show
    if (this.pendingGoogleProfile || mode === "complete-profile") {
      authFormsPanel?.classList.add("hidden");
      accountPanel?.classList.add("hidden");
      completePanel?.classList.remove("hidden");

      const nameInput = document.getElementById("auth-complete-name");
      const roleSelect = document.getElementById("auth-complete-role");
      if (nameInput && this.pendingGoogleProfile) {
        nameInput.value = this.pendingGoogleProfile.suggestedName || "";
      }
      if (roleSelect) {
        roleSelect.value = this.pendingGoogleProfile?.suggestedRole || preferredRole || "student";
      }
    } else if (this.currentProfile) {
      authFormsPanel?.classList.add("hidden");
      completePanel?.classList.add("hidden");
      accountPanel?.classList.remove("hidden");

      const accName = document.getElementById("auth-account-detail-name");
      const accEmail = document.getElementById("auth-account-detail-email");
      const accRole = document.getElementById("auth-account-detail-role");
      const accClass = document.getElementById("auth-account-detail-class");
      if (accName) accName.textContent = this.currentProfile.displayName;
      if (accEmail) accEmail.textContent = this.currentProfile.email || "-";
      if (accRole) accRole.textContent = this.isTeacher() ? "Guru (Teacher)" : "Siswa (Student)";
      if (accClass) accClass.textContent = `${this.currentProfile.classId} • ${this.currentProfile.schoolName}`;
    } else {
      completePanel?.classList.add("hidden");
      accountPanel?.classList.add("hidden");
      authFormsPanel?.classList.remove("hidden");

      const regRoleSelect = document.getElementById("auth-reg-role");
      if (regRoleSelect) {
        regRoleSelect.value = preferredRole === "teacher" ? "teacher" : "student";
      }
      this.switchAuthFormTab(mode === "register" ? "register" : "login");
    }

    if (typeof modal.showModal === "function" && !modal.open) {
      modal.showModal();
    } else {
      modal.classList.remove("hidden");
    }
  },

  closeAuthModal() {
    const modal = document.getElementById("auth-modal");
    if (!modal) return;
    if (typeof modal.close === "function" && modal.open) {
      modal.close();
    } else {
      modal.classList.add("hidden");
    }
  },

  switchAuthFormTab(tab) {
    const tabLogin = document.getElementById("auth-tab-login");
    const tabRegister = document.getElementById("auth-tab-register");
    const formLogin = document.getElementById("auth-form-login");
    const formRegister = document.getElementById("auth-form-register");

    const isReg = tab === "register";
    tabLogin?.classList.toggle("bg-white", !isReg);
    tabLogin?.classList.toggle("text-slate-900", !isReg);
    tabLogin?.classList.toggle("shadow-2xs", !isReg);
    tabLogin?.classList.toggle("text-slate-500", isReg);

    tabRegister?.classList.toggle("bg-white", isReg);
    tabRegister?.classList.toggle("text-slate-900", isReg);
    tabRegister?.classList.toggle("shadow-2xs", isReg);
    tabRegister?.classList.toggle("text-slate-500", !isReg);

    formLogin?.classList.toggle("hidden", isReg);
    formRegister?.classList.toggle("hidden", !isReg);
  },

  showModalError(msg) {
    const errorEl = document.getElementById("auth-error-msg");
    if (errorEl) {
      errorEl.textContent = msg;
      errorEl.classList.remove("hidden");
    }
  },

  bindModalEvents() {
    if (this._eventsBound) return;
    this._eventsBound = true;

    const btnAccount = document.getElementById("btn-auth-account");
    if (btnAccount) {
      btnAccount.addEventListener("click", () => {
        this.openAuthModal({ preferredRole: this.getRole() });
      });
    }

    document.getElementById("btn-close-auth-modal")?.addEventListener("click", () => this.closeAuthModal());
    document.getElementById("auth-tab-login")?.addEventListener("click", () => this.switchAuthFormTab("login"));
    document.getElementById("auth-tab-register")?.addEventListener("click", () => this.switchAuthFormTab("register"));

    document.getElementById("btn-teacher-gate-login")?.addEventListener("click", () => {
      this.openAuthModal({
        preferredRole: "teacher",
        mode: "login",
        reason: "Masuk dengan akun Guru untuk mengakses Dashboard Diagnostik & Lesson Co-Pilot."
      });
    });

    document.getElementById("btn-teacher-gate-register")?.addEventListener("click", () => {
      this.openAuthModal({
        preferredRole: "teacher",
        mode: "register",
        reason: "Daftarkan akun Guru baru untuk mengelola kelas dan memantau diagnostik siswa."
      });
    });

    document.getElementById("btn-teacher-gate-switch")?.addEventListener("click", async () => {
      await this.signOut();
      this.openAuthModal({
        preferredRole: "teacher",
        mode: "login",
        reason: "Silakan masuk menggunakan akun Guru."
      });
    });

    document.getElementById("btn-teacher-gate-back-student")?.addEventListener("click", () => {
      document.getElementById("nav-btn-student")?.click();
    });

    // Google Sign-In
    document.getElementById("btn-auth-google")?.addEventListener("click", async () => {
      try {
        await this.signInWithGoogle(this._preferredRole);
        window.showToast?.("Berhasil masuk dengan Google!", "success");
      } catch (err) {
        this.showModalError(formatFirebaseAuthError(err));
      }
    });

    // Email Login Form
    document.getElementById("auth-form-login")?.addEventListener("submit", async (e) => {
      e.preventDefault();
      const email = document.getElementById("auth-login-email")?.value || "";
      const password = document.getElementById("auth-login-password")?.value || "";
      try {
        await this.signInWithEmail(email, password);
        window.showToast?.("Berhasil masuk!", "success");
      } catch (err) {
        this.showModalError(formatFirebaseAuthError(err));
      }
    });

    // Email Register Form
    document.getElementById("auth-form-register")?.addEventListener("submit", async (e) => {
      e.preventDefault();
      const displayName = document.getElementById("auth-reg-name")?.value || "";
      const email = document.getElementById("auth-reg-email")?.value || "";
      const password = document.getElementById("auth-reg-password")?.value || "";
      const role = document.getElementById("auth-reg-role")?.value || "student";
      const classId = document.getElementById("auth-reg-class")?.value || "SMP1-7B";
      const schoolName = document.getElementById("auth-reg-school")?.value || "SMP Negeri 1";
      const faseCode = document.getElementById("auth-reg-fase")?.value || "Fase D";
      try {
        await this.registerWithEmail({ displayName, email, password, role, classId, schoolName, faseCode });
        window.showToast?.(`Akun ${role === "teacher" ? "Guru" : "Siswa"} berhasil dibuat!`, "success");
      } catch (err) {
        this.showModalError(formatFirebaseAuthError(err));
      }
    });

    // Complete Google Profile Form
    document.getElementById("auth-form-complete")?.addEventListener("submit", async (e) => {
      e.preventDefault();
      const displayName = document.getElementById("auth-complete-name")?.value || "";
      const role = document.getElementById("auth-complete-role")?.value || "student";
      const classId = document.getElementById("auth-complete-class")?.value || "SMP1-7B";
      const schoolName = document.getElementById("auth-complete-school")?.value || "SMP Negeri 1";
      const faseCode = document.getElementById("auth-complete-fase")?.value || "Fase D";
      try {
        await this.completeGoogleProfile({ displayName, role, classId, schoolName, faseCode });
        window.showToast?.("Profil berhasil disimpan!", "success");
      } catch (err) {
        this.showModalError(formatFirebaseAuthError(err));
      }
    });

    // Local Dev Mode Sign-In (only shown when Firebase config is not present)
    document.getElementById("btn-auth-local-teacher")?.addEventListener("click", () => {
      this.signInLocalDev({ displayName: "Guru Merdeka (Lokal)", role: "teacher" });
      window.showToast?.("Masuk sebagai Guru Lokal (Mode Dev)", "info");
    });

    // Sign Out
    document.getElementById("btn-auth-signout")?.addEventListener("click", async () => {
      await this.signOut();
      window.showToast?.("Anda telah keluar.", "info");
    });
  }
};

window.GuruSobatAuth = GuruSobatAuth;
export default GuruSobatAuth;
