const STORAGE_KEY = "baitul_quran_web_app_v1";

const HALAQAH_LEVELS = [
  "Halaqah Juz 30",
  "Halaqah Juz 1",
  "Halaqah Juz 29",
  "Halaqah 2 Juz",
  "Halaqah 3 Juz",
  "Halaqah 3 Juz+",
  "Halaqah Tilawah",
  "Halaqah Kaligrafi & Bahasa Arab"
];

const PAGE_TITLES = {
  profil: "Profil Lembaga",
  dashboard: "Dashboard & Data Santri/Guru",
  sheet: "Sheet Terpadu & Rekap Bulanan",
  absensi: "Absensi Harian & Evaluasi",
  rapor: "Rapor Individual Santri"
};

function halaqahCategory(h) {
  if (h === "Halaqah Tilawah") return "TILAWAH";
  if (h === "Halaqah Kaligrafi & Bahasa Arab") return "KALIGRAFI_ARAB";
  return "HAFALAN";
}

function todayIso() {
  const d = new Date();
  const y = d.getFullYear();
  const m = String(d.getMonth() + 1).padStart(2, "0");
  const day = String(d.getDate()).padStart(2, "0");
  return `${y}-${m}-${day}`;
}

function nowStamp() {
  return new Date().toLocaleString("id-ID", {
    day: "2-digit",
    month: "short",
    year: "numeric",
    hour: "2-digit",
    minute: "2-digit",
    second: "2-digit"
  });
}

function defaultState() {
  const t = todayIso();
  return {
    profil: {
      nama: "Rumah Tahfizh Baitul Qur'an",
      alamat: "Jorong Baringin, Nagari Pitalah, Kecamatan Batipuh, Kabupaten Tanah Datar, Provinsi Sumatera Barat",
      pimpinan: "Ustadz Hendra Saputra, Lc.",
      telp: "0812-6700-1122",
      moto: "Membumikan Al-Qur'an, Membentuk Generasi Rabbani Berakhlak Mulia",
      visi: "Terwujudnya generasi penghafal Al-Qur'an yang mutqin, beradab Islami, dan bermanfaat bagi umat di Nagari Pitalah dan sekitarnya.",
      misi: "1. Menyelenggarakan pembinaan tahfizh Al-Qur'an berjenjang dalam 8 tingkatan halaqah.\n2. Membiasakan adab, akhlak karimah, dan tilawah tartil dalam keseharian santri.\n3. Mengembangkan penguasaan bahasa Arab dasar dan seni kaligrafi Islam.\n4. Membangun sinergi aktif antara guru halaqah, pimpinan lembaga, dan orang tua/wali.",
      formSantriUrl: "",
      formGuruUrl: ""
    },
    guru: [
      { id: 1, nig: "BQ-G-001", nama: "Ustadz Ahmad Fauzi", dob: "14-05-1990", wa: "081267000101", halaqah: "Halaqah Juz 30", foto: "" },
      { id: 2, nig: "BQ-G-002", nama: "Ustadzah Nurhayati", dob: "21-08-1992", wa: "081267000102", halaqah: "Halaqah Juz 1", foto: "" },
      { id: 3, nig: "BQ-G-003", nama: "Ustadz Rahmat Hidayat", dob: "03-11-1988", wa: "081267000103", halaqah: "Halaqah Juz 29", foto: "" },
      { id: 4, nig: "BQ-G-004", nama: "Ustadzah Siti Rahmah", dob: "17-02-1995", wa: "081267000104", halaqah: "Halaqah 2 Juz", foto: "" },
      { id: 5, nig: "BQ-G-005", nama: "Ustadz Muhammad Iqbal", dob: "09-07-1989", wa: "081267000105", halaqah: "Halaqah 3 Juz", foto: "" },
      { id: 6, nig: "BQ-G-006", nama: "Ustadz Ridwan Kamil", dob: "26-04-1986", wa: "081267000106", halaqah: "Halaqah 3 Juz+", foto: "" },
      { id: 7, nig: "BQ-G-007", nama: "Ustadzah Fatimah Azzahra", dob: "11-12-1994", wa: "081267000107", halaqah: "Halaqah Tilawah", foto: "" },
      { id: 8, nig: "BQ-G-008", nama: "Ustadz Zulfikar Ali", dob: "19-09-1991", wa: "081267000108", halaqah: "Halaqah Kaligrafi & Bahasa Arab", foto: "" }
    ],
    santri: [
      { id: 1, nis: "BQ-S-001", nama: "Muhammad Fatih Al-Faruq", dob: "12-03-2014", halaqah: "Halaqah Juz 30", wali: "Bpk. Syahrul", wa: "081374001001", foto: "" },
      { id: 2, nis: "BQ-S-002", nama: "Aisyah Humaira", dob: "05-07-2013", halaqah: "Halaqah Juz 30", wali: "Ibu Mariana", wa: "081374001002", foto: "" },
      { id: 3, nis: "BQ-S-003", nama: "Abdullah Azzam", dob: "22-01-2013", halaqah: "Halaqah Juz 1", wali: "Bpk. Nasrul", wa: "081374001003", foto: "" },
      { id: 4, nis: "BQ-S-004", nama: "Khadijah Nabila", dob: "18-11-2012", halaqah: "Halaqah Juz 29", wali: "Bpk. Ridho", wa: "081374001004", foto: "" },
      { id: 5, nis: "BQ-S-005", nama: "Umar Al-Khattab", dob: "09-06-2012", halaqah: "Halaqah 2 Juz", wali: "Bpk. Darwis", wa: "081374001005", foto: "" },
      { id: 6, nis: "BQ-S-006", nama: "Zainab Salma", dob: "15-04-2011", halaqah: "Halaqah 3 Juz", wali: "Ibu Rosma", wa: "081374001006", foto: "" },
      { id: 7, nis: "BQ-S-007", nama: "Bilal Ramadhan", dob: "28-09-2010", halaqah: "Halaqah 3 Juz+", wali: "Bpk. Hamzah", wa: "081374001007", foto: "" },
      { id: 8, nis: "BQ-S-008", nama: "Hafshah Salsabila", dob: "04-02-2015", halaqah: "Halaqah Tilawah", wali: "Ibu Yunita", wa: "081374001008", foto: "" },
      { id: 9, nis: "BQ-S-009", nama: "Zaid Bin Tsabit", dob: "30-08-2013", halaqah: "Halaqah Kaligrafi & Bahasa Arab", wali: "Bpk. Iskandar", wa: "081374001009", foto: "" }
    ],
    absensi: [
      { id: 1, date: t, santriId: 1, guruId: 1, halaqah: "Halaqah Juz 30", status: "Hadir", surat: "An-Naba'", ayat: "1-20", indikator: "Lancar", catatan: "Lanjut", capaian: "", adab: "Baik" },
      { id: 2, date: t, santriId: 2, guruId: 1, halaqah: "Halaqah Juz 30", status: "Hadir", surat: "An-Nazi'at", ayat: "1-15", indikator: "Lancar Sekali", catatan: "Lanjut", capaian: "", adab: "Baik" },
      { id: 3, date: t, santriId: 8, guruId: 7, halaqah: "Halaqah Tilawah", status: "Hadir", surat: "", ayat: "", indikator: "", catatan: "", capaian: "Bisa", adab: "Baik" },
      { id: 4, date: t, santriId: 9, guruId: 8, halaqah: "Halaqah Kaligrafi & Bahasa Arab", status: "Hadir", surat: "", ayat: "", indikator: "", catatan: "", capaian: "Sangat Bisa", adab: "Baik" }
    ],
    scriptUrl: ""
  };
}

let state = loadState();
let dashTab = "santri";
let dashHalaqah = "Semua";
let absensiHalaqah = HALAQAH_LEVELS[0];
let verifiedGuruId = 1;
let lastScannedSantriId = null;
let activeScannerMode = "search";
let webScannerStream = null;
let webScannerTimer = null;

function loadState() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return defaultState();
    const parsed = JSON.parse(raw);
    const def = defaultState();
    return {
      profil: { ...def.profil, ...(parsed.profil || {}) },
      guru: Array.isArray(parsed.guru) ? parsed.guru : def.guru,
      santri: Array.isArray(parsed.santri) ? parsed.santri : def.santri,
      absensi: Array.isArray(parsed.absensi) ? parsed.absensi : def.absensi,
      scriptUrl: parsed.scriptUrl || ""
    };
  } catch {
    return defaultState();
  }
}

function persistState() {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
}

function showToast(msg) {
  const el = document.getElementById("toast");
  if (!el) return;
  el.textContent = msg;
  el.style.display = "block";
  clearTimeout(showToast._timer);
  showToast._timer = setTimeout(() => {
    el.style.display = "none";
  }, 2600);
}

function esc(value) {
  return String(value ?? "").replace(/[&<>"']/g, (ch) => ({
    "&": "&amp;",
    "<": "&lt;",
    ">": "&gt;",
    '"': "&quot;",
    "'": "&#39;"
  }[ch]));
}

function initials(name) {
  return String(name || "BQ")
    .trim()
    .split(/\s+/)
    .slice(0, 2)
    .map((p) => p[0] || "")
    .join("")
    .toUpperCase() || "BQ";
}

function logoSvg(size = 54) {
  return `<svg width="${size}" height="${size}" viewBox="0 0 120 120" aria-label="Logo Rumah Tahfizh Baitul Qur'an">
    <circle cx="60" cy="60" r="56" fill="#FFFFFF" stroke="#1E1B18" stroke-width="4"/>
    <polygon points="44,41 56,41 46,56 36,51" fill="#1E1B18"/>
    <polygon points="64,41 76,41 84,51 74,56" fill="#1E1B18"/>
    <path d="M 18,31 Q 40,26 59,31 L 59,41 Q 40,36 18,40 Z" fill="#00A859" stroke="#1E1B18" stroke-width="2"/>
    <path d="M 61,31 Q 80,26 102,31 L 102,40 Q 80,36 61,41 Z" fill="#00A859" stroke="#1E1B18" stroke-width="2"/>
    <text x="60" y="70" text-anchor="middle" font-family="Georgia, serif" font-style="italic" font-size="11" fill="#1E1B18">Rumah Tahfizh</text>
    <text x="60" y="85" text-anchor="middle" font-family="Georgia, serif" font-weight="bold" font-size="14" fill="#1E1B18">Baitul Qur'an</text>
    <text x="60" y="96" text-anchor="middle" font-family="Georgia, serif" font-size="7.2" fill="#1E1B18">Nagari Pitalah-Batipuah</text>
    <text x="60" y="105" text-anchor="middle" font-family="Georgia, serif" font-size="7.5" fill="#1E1B18">Tanah Datar</text>
  </svg>`;
}

const CODE128_PATTERNS = [
  "212222","222122","222221","121223","121322","131222","122213","122312","132212","221213",
  "221312","231212","112232","122132","122231","113222","123122","123221","223211","221132",
  "221231","213212","223112","312131","311222","321122","321221","312212","322112","322211",
  "212123","212321","232121","111323","131123","131321","112313","132113","132311","211313",
  "231113","231311","112133","112331","132131","113123","113321","133121","313121","211331",
  "231131","213113","213311","213131","311123","311321","331121","312113","312311","332111",
  "314111","221411","431111","111224","111422","121124","121421","141122","141221","112214",
  "112412","122114","122411","142112","142211","241211","221114","413111","241112","134111",
  "111242","121142","121241","114212","124112","124211","411212","421112","421211","212141",
  "214121","412121","111143","111341","131141","114113","114311","411113","411311","113141",
  "114131","311141","411131","211412","211214","211232","2331112"
];

function barcodeSvg(text, width = 204, height = 44) {
  const clean = String(text || "01-01-2000").trim() || "01-01-2000";
  const values = [104];
  let checksum = 104;
  for (let i = 0; i < clean.length; i++) {
    let code = clean.charCodeAt(i);
    if (code < 32 || code > 126) code = 45;
    const val = code - 32;
    values.push(val);
    checksum += val * (i + 1);
  }
  values.push(checksum % 103);
  values.push(106);

  const modules = [];
  values.forEach((v) => {
    const pattern = CODE128_PATTERNS[v] || CODE128_PATTERNS[0];
    for (let j = 0; j < pattern.length; j++) {
      modules.push(Number(pattern[j]));
    }
  });

  const quietModules = 8;
  const totalModules = quietModules * 2 + modules.reduce((a, b) => a + b, 0);
  const barHeight = Math.max(22, height - 14);
  let pos = quietModules;
  const rects = [];
  for (let i = 0; i < modules.length; i++) {
    const w = modules[i];
    if (i % 2 === 0) {
      rects.push(`<rect x="${pos}" y="2" width="${w}" height="${barHeight}" fill="#141414"/>`);
    }
    pos += w;
  }

  return `<div class="barcode-box">
    <svg width="${width}" height="${barHeight + 4}" viewBox="0 0 ${totalModules} ${barHeight + 4}" preserveAspectRatio="none" aria-label="Barcode ${esc(clean)}">
      <rect x="0" y="0" width="${totalModules}" height="${barHeight + 4}" fill="#FFFFFF"/>
      ${rects.join("")}
    </svg>
    <div style="font-family:monospace;font-size:10px;font-weight:700;color:#141414;text-align:center;margin-top:2px;letter-spacing:0.6px;">${esc(clean)}</div>
  </div>`;
}

function drawQrCanvas(canvasId, payload) {
  const canvas = document.getElementById(canvasId);
  if (!canvas) return;
  const ctx = canvas.getContext("2d");
  const size = canvas.width;
  const cells = 21;
  const pad = 10;
  const cell = (size - pad * 2) / cells;

  ctx.fillStyle = "#FFFFFF";
  ctx.fillRect(0, 0, size, size);

  const drawFinder = (gx, gy) => {
    ctx.fillStyle = "#141414";
    ctx.fillRect(pad + gx * cell, pad + gy * cell, 7 * cell, 7 * cell);
    ctx.fillStyle = "#FFFFFF";
    ctx.fillRect(pad + (gx + 1) * cell, pad + (gy + 1) * cell, 5 * cell, 5 * cell);
    ctx.fillStyle = "#00A859";
    ctx.fillRect(pad + (gx + 2) * cell, pad + (gy + 2) * cell, 3 * cell, 3 * cell);
  };

  drawFinder(0, 0);
  drawFinder(cells - 7, 0);
  drawFinder(0, cells - 7);

  let hash = 2166136261;
  for (let i = 0; i < payload.length; i++) {
    hash ^= payload.charCodeAt(i);
    hash = Math.imul(hash, 16777619);
  }

  for (let r = 0; r < cells; r++) {
    for (let c = 0; c < cells; c++) {
      const inTopLeft = r < 8 && c < 8;
      const inTopRight = r < 8 && c >= cells - 8;
      const inBotLeft = r >= cells - 8 && c < 8;
      if (inTopLeft || inTopRight || inBotLeft) continue;
      const seed = Math.imul(hash ^ (r * 31 + c * 17), 2654435761) >>> 0;
      if ((seed & 1) === 1 || r === 6 || c === 6) {
        ctx.fillStyle = (r === 6 || c === 6) && ((r + c) % 2 === 0) ? "#00A859" : "#141414";
        ctx.fillRect(pad + c * cell, pad + r * cell, Math.ceil(cell), Math.ceil(cell));
      }
    }
  }
}

function goPage(page) {
  document.querySelectorAll(".page").forEach((el) => el.classList.remove("active"));
  const target = document.getElementById(`page-${page}`);
  if (target) target.classList.add("active");

  document.querySelectorAll(".side-btn, .nav-item").forEach((btn) => {
    btn.classList.toggle("active", btn.dataset.page === page);
  });

  const titleEl = document.getElementById("desktopPageTitle");
  if (titleEl) titleEl.textContent = PAGE_TITLES[page] || "Rumah Tahfizh Baitul Qur'an";

  if (page === "profil") renderProfil();
  if (page === "dashboard") renderDashboard();
  if (page === "sheet") renderSheetPage();
  if (page === "absensi") renderAbsensi();
  if (page === "rapor") renderRapor();
}

function openModal(id) {
  const el = document.getElementById(id);
  if (el) el.classList.add("open");
}

function closeModal(id) {
  const el = document.getElementById(id);
  if (el) el.classList.remove("open");
  if (id === "modalIdCard") {
    document.body.classList.remove("printing-idcard");
  }
}

function renderProfil() {
  const p = state.profil;
  document.getElementById("pNama").textContent = p.nama;
  document.getElementById("pAlamat").textContent = p.alamat;
  document.getElementById("pPimpinan").textContent = p.pimpinan;
  document.getElementById("pTelp").textContent = p.telp;
  document.getElementById("pMoto").textContent = p.moto;
  document.getElementById("pVisi").textContent = p.visi;
  document.getElementById("pMisi").textContent = p.misi;
  document.getElementById("kpiSantri").textContent = state.santri.length;
  document.getElementById("kpiGuru").textContent = state.guru.length;
  drawQrCanvas("profilQrCanvas", `${p.nama}|${p.alamat}|${p.pimpinan}|${p.telp}`);
}

function openProfileModal() {
  const p = state.profil;
  document.getElementById("epNama").value = p.nama;
  document.getElementById("epAlamat").value = p.alamat;
  document.getElementById("epPimpinan").value = p.pimpinan;
  document.getElementById("epTelp").value = p.telp;
  document.getElementById("epMoto").value = p.moto;
  document.getElementById("epVisi").value = p.visi;
  document.getElementById("epMisi").value = p.misi;
  openModal("modalProfil");
}

function saveProfile() {
  state.profil.nama = document.getElementById("epNama").value.trim() || state.profil.nama;
  state.profil.alamat = document.getElementById("epAlamat").value.trim() || state.profil.alamat;
  state.profil.pimpinan = document.getElementById("epPimpinan").value.trim() || state.profil.pimpinan;
  state.profil.telp = document.getElementById("epTelp").value.trim() || state.profil.telp;
  state.profil.moto = document.getElementById("epMoto").value.trim() || state.profil.moto;
  state.profil.visi = document.getElementById("epVisi").value.trim() || state.profil.visi;
  state.profil.misi = document.getElementById("epMisi").value.trim() || state.profil.misi;
  persistState();
  closeModal("modalProfil");
  renderProfil();
  showToast("Profil lembaga diperbarui");
}

function setDashTab(tab) {
  dashTab = tab;
  document.getElementById("tabBtnSantri").classList.toggle("active", tab === "santri");
  document.getElementById("tabBtnGuru").classList.toggle("active", tab === "guru");
  renderDashboard();
}

function setDashHalaqah(h) {
  dashHalaqah = h;
  renderDashboard();
}

function renderDashboard() {
  document.getElementById("htmlFormSantriUrl").value = state.profil.formSantriUrl || "";
  document.getElementById("htmlFormGuruUrl").value = state.profil.formGuruUrl || "";

  const chipWrap = document.getElementById("dashHalaqahChips");
  const allChips = ["Semua", ...HALAQAH_LEVELS];
  chipWrap.innerHTML = allChips
    .map((h) => `<button class="chip ${dashHalaqah === h ? "active" : ""}" onclick="setDashHalaqah('${esc(h)}')">${esc(h)}</button>`)
    .join("");

  const q = (document.getElementById("searchInput").value || "").trim().toLowerCase();
  const container = document.getElementById("dashListContainer");

  if (dashTab === "santri") {
    const items = state.santri.filter((s) => {
      const matchH = dashHalaqah === "Semua" || s.halaqah === dashHalaqah;
      const hay = `${s.nama} ${s.nis} ${s.halaqah} ${s.wali} ${s.dob} ${s.wa}`.toLowerCase();
      return matchH && (!q || hay.includes(q));
    });
    if (!items.length) {
      container.innerHTML = `<div class="card" style="grid-column:1/-1;text-align:center;color:var(--muted);">Tidak ada data santri yang cocok.</div>`;
      return;
    }
    container.innerHTML = items.map((s) => `
      <div class="card" style="margin:0;">
        <div style="display:flex;gap:12px;align-items:flex-start;">
          <div class="avatar">${s.foto ? `<img src="${esc(s.foto)}" alt="${esc(s.nama)}"/>` : esc(initials(s.nama))}</div>
          <div style="flex:1;min-width:0;">
            <div style="font-weight:700;font-size:15px;">${esc(s.nama)}</div>
            <div style="font-size:12px;color:var(--primary-dark);font-weight:600;">${esc(s.nis)} • ${esc(s.halaqah)}</div>
            <div style="font-size:12px;color:var(--muted);margin-top:2px;">Wali: ${esc(s.wali)} • WA: ${esc(s.wa)}</div>
            ${barcodeSvg(s.dob)}
          </div>
        </div>
        <div style="display:flex;gap:8px;justify-content:flex-end;flex-wrap:wrap;margin-top:12px;">
          <button class="btn btn-primary btn-sm" onclick="openIdCardModal('santri', ${s.id})">&#128424; Cetak ID Card</button>
          <button class="btn btn-outline btn-sm" onclick="openSantriModal(${s.id})">Edit</button>
          <button class="btn btn-danger btn-sm" onclick="deleteSantri(${s.id})">Hapus</button>
        </div>
      </div>
    `).join("");
  } else {
    const items = state.guru.filter((g) => {
      const matchH = dashHalaqah === "Semua" || g.halaqah === dashHalaqah;
      const hay = `${g.nama} ${g.nig} ${g.halaqah} ${g.dob} ${g.wa}`.toLowerCase();
      return matchH && (!q || hay.includes(q));
    });
    if (!items.length) {
      container.innerHTML = `<div class="card" style="grid-column:1/-1;text-align:center;color:var(--muted);">Tidak ada data guru yang cocok.</div>`;
      return;
    }
    container.innerHTML = items.map((g) => `
      <div class="card" style="margin:0;">
        <div style="display:flex;gap:12px;align-items:flex-start;">
          <div class="avatar">${g.foto ? `<img src="${esc(g.foto)}" alt="${esc(g.nama)}"/>` : esc(initials(g.nama))}</div>
          <div style="flex:1;min-width:0;">
            <div style="font-weight:700;font-size:15px;">${esc(g.nama)}</div>
            <div style="font-size:12px;color:var(--primary-dark);font-weight:600;">${esc(g.nig)} • ${esc(g.halaqah)}</div>
            <div style="font-size:12px;color:var(--muted);margin-top:2px;">WA: ${esc(g.wa)}</div>
            ${barcodeSvg(g.dob)}
          </div>
        </div>
        <div style="display:flex;gap:8px;justify-content:flex-end;flex-wrap:wrap;margin-top:12px;">
          <button class="btn btn-primary btn-sm" onclick="openIdCardModal('guru', ${g.id})">&#128424; Cetak ID Card</button>
          <button class="btn btn-outline btn-sm" onclick="openGuruModal(${g.id})">Edit</button>
          <button class="btn btn-danger btn-sm" onclick="deleteGuru(${g.id})">Hapus</button>
        </div>
      </div>
    `).join("");
  }
}

function openIdCardModal(type, id) {
  const isSantri = type === "santri";
  const person = isSantri
    ? state.santri.find((s) => s.id === id)
    : state.guru.find((g) => g.id === id);
  if (!person) return;

  const codeNumber = isSantri ? person.nis : person.nig;
  const roleLabel = isSantri ? "KARTU IDENTITAS SANTRI" : "KARTU IDENTITAS GURU";
  const detailLine = isSantri
    ? `${esc(person.nis)} • ${esc(person.halaqah)}<br/>Wali: ${esc(person.wali)}`
    : `${esc(person.nig)} • ${esc(person.halaqah)}<br/>WA: ${esc(person.wa)}`;

  document.getElementById("idCardPrintTarget").innerHTML = `
    <div class="id-card">
      <div class="id-card-header">
        ${logoSvg(46)}
        <div style="min-width:0;">
          <div class="id-card-org">${esc(state.profil.nama)}</div>
          <div class="id-card-sub">Nagari Pitalah • Batipuh • Tanah Datar</div>
        </div>
      </div>
      <div class="id-card-role">${roleLabel}</div>
      <div class="id-card-photo">
        ${person.foto ? `<img src="${esc(person.foto)}" alt="${esc(person.nama)}"/>` : esc(initials(person.nama))}
      </div>
      <div class="id-card-name">${esc(person.nama)}</div>
      <div class="id-card-meta">${detailLine}</div>
      <div class="id-card-barcode">
        ${barcodeSvg(person.dob || codeNumber, 224, 48)}
      </div>
      <div class="id-card-footer">${esc(state.profil.moto || "Membumikan Al-Qur'an, Membentuk Generasi Rabbani")}</div>
    </div>
  `;
  openModal("modalIdCard");
}

function printIdCard() {
  document.body.classList.add("printing-idcard");
  if (window.AndroidBridge && typeof window.AndroidBridge.printPage === "function") {
    window.print();
    return;
  }
  const cleanup = () => {
    document.body.classList.remove("printing-idcard");
    window.removeEventListener("afterprint", cleanup);
  };
  window.addEventListener("afterprint", cleanup);
  window.print();
  setTimeout(cleanup, 1200);
}

function saveFormLinksHtml() {
  state.profil.formSantriUrl = document.getElementById("htmlFormSantriUrl").value.trim();
  state.profil.formGuruUrl = document.getElementById("htmlFormGuruUrl").value.trim();
  persistState();
  showToast("Link formulir santri & guru tersimpan");
}

function normalizeUrl(url) {
  if (!url) return "";
  if (/^https?:\/\//i.test(url)) return url;
  return `https://${url}`;
}

function openFormLinkHtml(kind) {
  saveFormLinksHtml();
  const raw = kind === "santri" ? state.profil.formSantriUrl : state.profil.formGuruUrl;
  const finalUrl = normalizeUrl(raw);
  if (!finalUrl) {
    showToast(`Tempel link formulir ${kind} terlebih dahulu`);
    return;
  }
  window.open(finalUrl, "_blank", "noopener");
}

async function copyFormLinkHtml(kind) {
  saveFormLinksHtml();
  const raw = kind === "santri" ? state.profil.formSantriUrl : state.profil.formGuruUrl;
  if (!raw) {
    showToast(`Link formulir ${kind} masih kosong`);
    return;
  }
  try {
    await navigator.clipboard.writeText(raw);
    showToast(`Link formulir ${kind} disalin`);
  } catch {
    showToast("Salin manual dari kolom input");
  }
}

function fillHalaqahSelect(selectId, selected) {
  const el = document.getElementById(selectId);
  el.innerHTML = HALAQAH_LEVELS.map(
    (h) => `<option value="${esc(h)}" ${h === selected ? "selected" : ""}>${esc(h)}</option>`
  ).join("");
}

function readFileAsDataUrl(file) {
  return new Promise((resolve) => {
    if (!file) return resolve("");
    const reader = new FileReader();
    reader.onload = () => resolve(String(reader.result || ""));
    reader.onerror = () => resolve("");
    reader.readAsDataURL(file);
  });
}

function openSantriModal(id = null) {
  const item = id ? state.santri.find((s) => s.id === id) : null;
  document.getElementById("msTitle").textContent = item ? "Edit Santri" : "Tambah Santri";
  document.getElementById("msId").value = item ? item.id : "";
  document.getElementById("msNis").value = item ? item.nis : `BQ-S-${String(state.santri.length + 1).padStart(3, "0")}`;
  document.getElementById("msNama").value = item ? item.nama : "";
  document.getElementById("msDob").value = item ? item.dob : "";
  fillHalaqahSelect("msHalaqah", item ? item.halaqah : HALAQAH_LEVELS[0]);
  document.getElementById("msWali").value = item ? item.wali : "";
  document.getElementById("msWa").value = item ? item.wa : "";
  document.getElementById("msFoto").value = "";
  openModal("modalSantri");
}

async function saveSantri() {
  const idVal = document.getElementById("msId").value;
  const nama = document.getElementById("msNama").value.trim();
  if (!nama) {
    showToast("Nama santri wajib diisi");
    return;
  }
  const file = document.getElementById("msFoto").files[0];
  const uploadedFoto = await readFileAsDataUrl(file);
  const existing = idVal ? state.santri.find((s) => s.id === Number(idVal)) : null;

  const entry = {
    id: existing ? existing.id : (Math.max(0, ...state.santri.map((s) => s.id)) + 1),
    nis: document.getElementById("msNis").value.trim() || `BQ-S-${Date.now().toString().slice(-3)}`,
    nama,
    dob: document.getElementById("msDob").value.trim() || "01-01-2014",
    halaqah: document.getElementById("msHalaqah").value,
    wali: document.getElementById("msWali").value.trim() || "-",
    wa: document.getElementById("msWa").value.trim() || "-",
    foto: uploadedFoto || (existing ? existing.foto : "")
  };

  if (existing) {
    state.santri = state.santri.map((s) => (s.id === existing.id ? entry : s));
  } else {
    state.santri.push(entry);
  }
  persistState();
  closeModal("modalSantri");
  renderDashboard();
  showToast("Data santri disimpan");
}

function deleteSantri(id) {
  if (!confirm("Hapus data santri ini?")) return;
  state.santri = state.santri.filter((s) => s.id !== id);
  state.absensi = state.absensi.filter((a) => a.santriId !== id);
  persistState();
  renderDashboard();
  showToast("Data santri dihapus");
}

function openGuruModal(id = null) {
  const item = id ? state.guru.find((g) => g.id === id) : null;
  document.getElementById("mgTitle").textContent = item ? "Edit Guru" : "Tambah Guru";
  document.getElementById("mgId").value = item ? item.id : "";
  document.getElementById("mgNig").value = item ? item.nig : `BQ-G-${String(state.guru.length + 1).padStart(3, "0")}`;
  document.getElementById("mgNama").value = item ? item.nama : "";
  document.getElementById("mgDob").value = item ? item.dob : "";
  document.getElementById("mgWa").value = item ? item.wa : "";
  fillHalaqahSelect("mgHalaqah", item ? item.halaqah : HALAQAH_LEVELS[0]);
  document.getElementById("mgFoto").value = "";
  openModal("modalGuru");
}

async function saveGuru() {
  const idVal = document.getElementById("mgId").value;
  const nama = document.getElementById("mgNama").value.trim();
  if (!nama) {
    showToast("Nama guru wajib diisi");
    return;
  }
  const file = document.getElementById("mgFoto").files[0];
  const uploadedFoto = await readFileAsDataUrl(file);
  const existing = idVal ? state.guru.find((g) => g.id === Number(idVal)) : null;

  const entry = {
    id: existing ? existing.id : (Math.max(0, ...state.guru.map((g) => g.id)) + 1),
    nig: document.getElementById("mgNig").value.trim() || `BQ-G-${Date.now().toString().slice(-3)}`,
    nama,
    dob: document.getElementById("mgDob").value.trim() || "01-01-1990",
    wa: document.getElementById("mgWa").value.trim() || "-",
    halaqah: document.getElementById("mgHalaqah").value,
    foto: uploadedFoto || (existing ? existing.foto : "")
  };

  if (existing) {
    state.guru = state.guru.map((g) => (g.id === existing.id ? entry : g));
  } else {
    state.guru.push(entry);
  }
  persistState();
  closeModal("modalGuru");
  renderDashboard();
  showToast("Data guru disimpan");
}

function deleteGuru(id) {
  if (!confirm("Hapus data guru ini?")) return;
  state.guru = state.guru.filter((g) => g.id !== id);
  if (verifiedGuruId === id) verifiedGuruId = state.guru[0]?.id || null;
  persistState();
  renderDashboard();
  showToast("Data guru dihapus");
}

function kopHtml(subtitle) {
  const p = state.profil;
  return `${logoSvg(58)}
    <div>
      <div style="font-size:17px;font-weight:800;color:#141414;">${esc(p.nama)}</div>
      <div style="font-size:12px;color:#5D6661;">${esc(p.alamat)}</div>
      <div style="font-size:12px;color:#00A859;font-weight:700;">${esc(subtitle)}</div>
    </div>`;
}

function renderSheetPage() {
  document.getElementById("sheetKop").innerHTML = kopHtml("SHEET TERPADU DATA GURU, SANTRI & REKAP BULANAN");
  document.getElementById("sheetTimestamp").textContent = `Stempel Waktu Otomatis: ${nowStamp()}`;

  document.getElementById("sheetGuruTable").innerHTML = `
    <table>
      <thead><tr><th>No</th><th>NIG</th><th>Nama Guru</th><th>Tgl Lahir (Barcode)</th><th>Halaqah</th><th>No. WA</th></tr></thead>
      <tbody>
        ${state.guru.map((g, i) => `
          <tr>
            <td>${i + 1}</td>
            <td>${esc(g.nig)}</td>
            <td><strong>${esc(g.nama)}</strong></td>
            <td>${esc(g.dob)}</td>
            <td>${esc(g.halaqah)}</td>
            <td>${esc(g.wa)}</td>
          </tr>`).join("")}
      </tbody>
    </table>`;

  document.getElementById("sheetSantriTable").innerHTML = `
    <table>
      <thead><tr><th>No</th><th>NIS</th><th>Nama Santri</th><th>Tgl Lahir (Barcode)</th><th>Halaqah</th><th>Wali</th><th>WA Wali</th></tr></thead>
      <tbody>
        ${state.santri.map((s, i) => `
          <tr>
            <td>${i + 1}</td>
            <td>${esc(s.nis)}</td>
            <td><strong>${esc(s.nama)}</strong></td>
            <td>${esc(s.dob)}</td>
            <td>${esc(s.halaqah)}</td>
            <td>${esc(s.wali)}</td>
            <td>${esc(s.wa)}</td>
          </tr>`).join("")}
      </tbody>
    </table>`;

  const recSelect = document.getElementById("recapHalaqahSelect");
  if (!recSelect.options.length) {
    recSelect.innerHTML = HALAQAH_LEVELS.map((h) => `<option value="${esc(h)}">${esc(h)}</option>`).join("");
  }
  const selectedH = recSelect.value || HALAQAH_LEVELS[0];
  const monthPrefix = todayIso().slice(0, 7);
  const santriInH = state.santri.filter((s) => s.halaqah === selectedH);

  document.getElementById("sheetRecapTable").innerHTML = santriInH.length ? `
    <table>
      <thead><tr><th>NIS</th><th>Nama Santri</th><th>Hadir</th><th>Sakit</th><th>Izin</th><th>Alpa</th><th>Catatan Terakhir</th></tr></thead>
      <tbody>
        ${santriInH.map((s) => {
          const logs = state.absensi.filter((a) => a.santriId === s.id && a.date.startsWith(monthPrefix));
          const cnt = (st) => logs.filter((a) => a.status === st).length;
          const last = logs[logs.length - 1];
          const note = last
            ? (halaqahCategory(selectedH) === "HAFALAN"
                ? `${last.surat || "-"} (${last.ayat || "-"}) • ${last.indikator || "-"} • Adab: ${last.adab}`
                : `${last.capaian || "-"} • Adab: ${last.adab}`)
            : "Belum ada evaluasi bulan ini";
          return `<tr>
            <td>${esc(s.nis)}</td>
            <td><strong>${esc(s.nama)}</strong></td>
            <td>${cnt("Hadir")}</td>
            <td>${cnt("Sakit")}</td>
            <td>${cnt("Izin")}</td>
            <td>${cnt("Alpa")}</td>
            <td>${esc(note)}</td>
          </tr>`;
        }).join("")}
      </tbody>
    </table>` : `<p style="color:var(--muted);margin:0;">Belum ada santri di halaqah ini.</p>`;
}

function downloadCsv(filename, rows) {
  const csv = rows.map((r) => r.map((v) => `"${String(v ?? "").replace(/"/g, '""')}"`).join(",")).join("\n");
  const blob = new Blob(["\uFEFF" + csv], { type: "text/csv;charset=utf-8;" });
  const url = URL.createObjectURL(blob);
  const a = document.createElement("a");
  a.href = url;
  a.download = filename;
  a.click();
  URL.revokeObjectURL(url);
}

function exportSheetCsv() {
  const rows = [
    [state.profil.nama],
    [state.profil.alamat],
    ["Stempel Waktu", nowStamp()],
    [],
    ["DATA GURU PENGAJAR"],
    ["No", "NIG", "Nama Guru", "Tanggal Lahir", "Halaqah", "No. WA"],
    ...state.guru.map((g, i) => [i + 1, g.nig, g.nama, g.dob, g.halaqah, g.wa]),
    [],
    ["DATA SANTRI TERPADU"],
    ["No", "NIS", "Nama Santri", "Tanggal Lahir", "Halaqah", "Nama Wali", "No. WA Wali"],
    ...state.santri.map((s, i) => [i + 1, s.nis, s.nama, s.dob, s.halaqah, s.wali, s.wa])
  ];
  downloadCsv(`Sheet_Terpadu_Baitul_Quran_${todayIso()}.csv`, rows);
  showToast("File CSV Sheet Terpadu diunduh");
}

function setAbsensiHalaqah(h) {
  absensiHalaqah = h;
  const matchGuru = state.guru.find((g) => g.halaqah === h);
  if (matchGuru) verifiedGuruId = matchGuru.id;
  renderAbsensi();
}

function verifyGuruCode() {
  const code = (document.getElementById("guruBarcodeInput").value || "").trim().toLowerCase();
  if (!code) {
    showToast("Masukkan tanggal lahir atau NIG guru");
    return;
  }
  const found = state.guru.find((g) => g.dob.toLowerCase() === code || g.nig.toLowerCase() === code);
  if (!found) {
    showToast("Kode barcode guru tidak ditemukan");
    return;
  }
  verifiedGuruId = found.id;
  absensiHalaqah = found.halaqah;
  renderAbsensi();
  showToast(`Terverifikasi: ${found.nama}`);
}

function openGuruPickerModal() {
  document.getElementById("guruPickerList").innerHTML = state.guru.map((g) => `
    <div style="display:flex;justify-content:space-between;align-items:center;padding:8px 0;border-bottom:1px solid var(--border);gap:8px;">
      <div>
        <strong>${esc(g.nama)}</strong>
        <div style="font-size:12px;color:var(--muted);">${esc(g.nig)} • ${esc(g.halaqah)}</div>
      </div>
      <button class="btn btn-primary btn-sm" onclick="selectGuruFromPicker(${g.id})">Pilih</button>
    </div>
  `).join("");
  openModal("modalGuruPicker");
}

function selectGuruFromPicker(id) {
  verifiedGuruId = id;
  closeModal("modalGuruPicker");
  renderAbsensi();
}

function renderAbsensi() {
  document.getElementById("absensiHalaqahChips").innerHTML = HALAQAH_LEVELS
    .map((h) => `<button class="chip ${absensiHalaqah === h ? "active" : ""}" onclick="setAbsensiHalaqah('${esc(h)}')">${esc(h)}</button>`)
    .join("");

  const guru = state.guru.find((g) => g.id === verifiedGuruId) || state.guru[0];
  const guruCard = document.getElementById("activeGuruCard");
  if (guru) {
    guruCard.innerHTML = `
      <div style="font-size:11px;font-weight:700;color:var(--primary);margin-bottom:6px;">GURU PENANGGUNG JAWAB BERTUGAS • ${esc(todayIso())}</div>
      <div style="display:flex;gap:12px;align-items:flex-start;flex-wrap:wrap;">
        <div class="avatar">${guru.foto ? `<img src="${esc(guru.foto)}" alt="${esc(guru.nama)}"/>` : esc(initials(guru.nama))}</div>
        <div style="flex:1;min-width:200px;">
          <div style="font-weight:800;font-size:16px;">${esc(guru.nama)}</div>
          <div style="font-size:12.5px;color:var(--muted);">${esc(guru.nig)} • WA: ${esc(guru.wa)} • ${esc(guru.halaqah)}</div>
          ${barcodeSvg(guru.dob)}
        </div>
      </div>`;
  } else {
    guruCard.innerHTML = `<p style="margin:0;color:var(--muted);">Belum ada data guru.</p>`;
  }

  const santriList = state.santri.filter((s) => s.halaqah === absensiHalaqah);
  const cat = halaqahCategory(absensiHalaqah);
  const today = todayIso();
  const listEl = document.getElementById("absensiSantriList");

  if (!santriList.length) {
    listEl.innerHTML = `<div class="card" style="text-align:center;color:var(--muted);">Belum ada santri di ${esc(absensiHalaqah)}.</div>`;
    return;
  }

  listEl.innerHTML = santriList.map((s) => {
    const rec = state.absensi.find((a) => a.santriId === s.id && a.date === today) || {
      status: "Hadir", surat: "", ayat: "", indikator: "Lancar", catatan: "Lanjut", capaian: cat === "TILAWAH" ? "Bisa" : "Bisa", adab: "Baik"
    };

    const dynamicFields = cat === "HAFALAN" ? `
      <div class="grid-2" style="margin-top:10px;">
        <div class="field"><label>Setor Surat</label><input id="eval_surat_${s.id}" value="${esc(rec.surat)}" placeholder="Contoh: An-Naba'"/></div>
        <div class="field"><label>Ayat</label><input id="eval_ayat_${s.id}" value="${esc(rec.ayat)}" placeholder="Contoh: 1-20"/></div>
        <div class="field"><label>Indikator Kelancaran</label>
          <select id="eval_ind_${s.id}">
            ${["Tidak Lancar", "Lancar", "Lancar Sekali"].map((o) => `<option ${rec.indikator === o ? "selected" : ""}>${o}</option>`).join("")}
          </select>
        </div>
        <div class="field"><label>Catatan Pembimbing</label>
          <select id="eval_cat_${s.id}">
            ${["Ulang/Hafal Lagi", "Lancarkan", "Lanjut"].map((o) => `<option ${rec.catatan === o ? "selected" : ""}>${o}</option>`).join("")}
          </select>
        </div>
      </div>` : `
      <div class="field" style="margin-top:10px;">
        <label>${cat === "TILAWAH" ? "Capaian Tilawah" : "Capaian Kaligrafi & Bahasa Arab"}</label>
        <select id="eval_cap_${s.id}">
          ${(cat === "TILAWAH" ? ["Tidak Bisa", "Kurang Bisa", "Bisa", "Pandai"] : ["Kurang", "Bisa", "Sangat Bisa"])
            .map((o) => `<option ${rec.capaian === o ? "selected" : ""}>${o}</option>`).join("")}
        </select>
      </div>`;

    return `<div class="card ${lastScannedSantriId === s.id ? "absensi-scanned" : ""}" id="absensi_card_${s.id}">
      <div style="display:flex;gap:12px;align-items:flex-start;flex-wrap:wrap;">
        <div class="avatar">${s.foto ? `<img src="${esc(s.foto)}" alt="${esc(s.nama)}"/>` : esc(initials(s.nama))}</div>
        <div style="flex:1;min-width:200px;">
          <div style="font-weight:700;font-size:15px;">${esc(s.nama)}</div>
          <div style="font-size:12px;color:var(--muted);">${esc(s.nis)} • Wali: ${esc(s.wali)}</div>
          ${barcodeSvg(s.dob)}
        </div>
      </div>
      <div class="grid-2" style="margin-top:10px;">
        <div class="field"><label>Status Kehadiran</label>
          <select id="eval_status_${s.id}">
            ${["Hadir", "Sakit", "Izin", "Alpa"].map((o) => `<option ${rec.status === o ? "selected" : ""}>${o}</option>`).join("")}
          </select>
        </div>
        <div class="field"><label>Adab / Akhlak</label>
          <select id="eval_adab_${s.id}">
            ${["Tidak Baik", "Kurang Baik", "Baik"].map((o) => `<option ${rec.adab === o ? "selected" : ""}>${o}</option>`).join("")}
          </select>
        </div>
      </div>
      ${dynamicFields}
      <div style="display:flex;justify-content:flex-end;margin-top:6px;">
        <button class="btn btn-primary btn-sm" onclick="saveEval(${s.id})">Simpan Evaluasi</button>
      </div>
    </div>`;
  }).join("");
}

function saveEval(santriId) {
  const today = todayIso();
  const cat = halaqahCategory(absensiHalaqah);
  const record = {
    id: Date.now() + santriId,
    date: today,
    santriId,
    guruId: verifiedGuruId || (state.guru[0]?.id || 0),
    halaqah: absensiHalaqah,
    status: document.getElementById(`eval_status_${santriId}`).value,
    adab: document.getElementById(`eval_adab_${santriId}`).value,
    surat: cat === "HAFALAN" ? document.getElementById(`eval_surat_${santriId}`).value.trim() : "",
    ayat: cat === "HAFALAN" ? document.getElementById(`eval_ayat_${santriId}`).value.trim() : "",
    indikator: cat === "HAFALAN" ? document.getElementById(`eval_ind_${santriId}`).value : "",
    catatan: cat === "HAFALAN" ? document.getElementById(`eval_cat_${santriId}`).value : "",
    capaian: cat !== "HAFALAN" ? document.getElementById(`eval_cap_${santriId}`).value : ""
  };

  const idx = state.absensi.findIndex((a) => a.santriId === santriId && a.date === today);
  if (idx >= 0) {
    state.absensi[idx] = { ...state.absensi[idx], ...record };
  } else {
    state.absensi.push(record);
  }
  persistState();
  showToast("Absensi & evaluasi santri tersimpan");
}

function scanSantriAbsensiFromInput() {
  const inputEl = document.getElementById("santriBarcodeInput");
  const code = (inputEl?.value || "").trim();
  if (!code) {
    showToast("Masukkan atau scan barcode santri");
    return;
  }
  markSantriHadirByBarcode(code);
}

function markSantriHadirByBarcode(rawCode) {
  const code = String(rawCode || "").trim().toLowerCase();
  if (!code) return;

  const santri =
    state.santri.find((s) => s.nis.toLowerCase() === code) ||
    state.santri.find((s) => s.dob.toLowerCase() === code && s.halaqah === absensiHalaqah) ||
    state.santri.find((s) => s.dob.toLowerCase() === code) ||
    state.santri.find((s) => s.nama.toLowerCase() === code);

  if (!santri) {
    showToast(`Barcode santri tidak ditemukan: ${rawCode}`);
    return;
  }

  absensiHalaqah = santri.halaqah;
  const matchGuru = state.guru.find((g) => g.halaqah === santri.halaqah);
  if (matchGuru) verifiedGuruId = matchGuru.id;

  const today = todayIso();
  const cat = halaqahCategory(santri.halaqah);
  const existingIdx = state.absensi.findIndex((a) => a.santriId === santri.id && a.date === today);
  const existing = existingIdx >= 0 ? state.absensi[existingIdx] : null;

  const record = {
    id: existing?.id || (Date.now() + santri.id),
    date: today,
    santriId: santri.id,
    guruId: verifiedGuruId || (state.guru[0]?.id || 0),
    halaqah: santri.halaqah,
    status: "Hadir",
    adab: existing?.adab || "Baik",
    surat: cat === "HAFALAN" ? (existing?.surat || "") : "",
    ayat: cat === "HAFALAN" ? (existing?.ayat || "") : "",
    indikator: cat === "HAFALAN" ? (existing?.indikator || "Lancar") : "",
    catatan: cat === "HAFALAN" ? (existing?.catatan || "Lanjut") : "",
    capaian: cat !== "HAFALAN" ? (existing?.capaian || "Bisa") : ""
  };

  if (existingIdx >= 0) {
    state.absensi[existingIdx] = { ...existing, ...record };
  } else {
    state.absensi.push(record);
  }

  lastScannedSantriId = santri.id;
  persistState();
  const inputEl = document.getElementById("santriBarcodeInput");
  if (inputEl) inputEl.value = rawCode;
  renderAbsensi();

  setTimeout(() => {
    const card = document.getElementById(`absensi_card_${santri.id}`);
    if (card) {
      card.scrollIntoView({ behavior: "smooth", block: "center" });
    }
    const statusSelect = document.getElementById(`eval_status_${santri.id}`);
    if (statusSelect) {
      statusSelect.value = "Hadir";
    }
  }, 60);

  showToast(`Hadir otomatis: ${santri.nama}`);
}

function openBarcodeScanner(mode) {
  activeScannerMode = mode || "search";
  if (window.AndroidBridge && typeof window.AndroidBridge.openBarcodeScanner === "function") {
    window.AndroidBridge.openBarcodeScanner(activeScannerMode);
    return;
  }

  const titleEl = document.getElementById("webScannerTitle");
  if (titleEl) {
    titleEl.textContent = activeScannerMode === "absensi"
      ? "Scan Barcode Absensi Santri"
      : activeScannerMode === "guru"
        ? "Scan Barcode Guru"
        : "Scan Barcode Pencarian Data";
  }
  const inputEl = document.getElementById("webScannerInput");
  if (inputEl) inputEl.value = "";
  openModal("modalWebScanner");
  startWebCameraBarcodeDetector();
}

function closeWebScannerModal() {
  stopWebCameraBarcodeDetector();
  closeModal("modalWebScanner");
}

function submitWebScannerInput() {
  const code = (document.getElementById("webScannerInput")?.value || "").trim();
  if (!code) {
    showToast("Masukkan kode barcode terlebih dahulu");
    return;
  }
  closeWebScannerModal();
  window.onNativeBarcodeScanned(activeScannerMode, code);
}

async function startWebCameraBarcodeDetector() {
  const video = document.getElementById("webScannerVideo");
  if (!video || !navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) return;
  try {
    webScannerStream = await navigator.mediaDevices.getUserMedia({ video: { facingMode: "environment" } });
    video.srcObject = webScannerStream;
    video.style.display = "block";
    if ("BarcodeDetector" in window) {
      const detector = new window.BarcodeDetector({ formats: ["code_128", "code_39", "qr_code", "ean_13"] });
      webScannerTimer = setInterval(async () => {
        if (!video || video.readyState < 2) return;
        try {
          const codes = await detector.detect(video);
          if (codes && codes.length && codes[0].rawValue) {
            const val = String(codes[0].rawValue).trim();
            closeWebScannerModal();
            window.onNativeBarcodeScanned(activeScannerMode, val);
          }
        } catch {}
      }, 350);
    }
  } catch {
    if (video) video.style.display = "none";
  }
}

function stopWebCameraBarcodeDetector() {
  if (webScannerTimer) {
    clearInterval(webScannerTimer);
    webScannerTimer = null;
  }
  if (webScannerStream) {
    webScannerStream.getTracks().forEach((t) => t.stop());
    webScannerStream = null;
  }
  const video = document.getElementById("webScannerVideo");
  if (video) {
    video.srcObject = null;
    video.style.display = "none";
  }
}

window.onNativeBarcodeScanned = function (mode, rawCode) {
  const code = String(rawCode || "").trim();
  if (!code) return;
  const q = code.toLowerCase();

  if (mode === "absensi") {
    goPage("absensi");
    markSantriHadirByBarcode(code);
    return;
  }

  if (mode === "guru") {
    goPage("absensi");
    const guruInput = document.getElementById("guruBarcodeInput");
    if (guruInput) guruInput.value = code;
    verifyGuruCode();
    return;
  }

  goPage("dashboard");
  dashHalaqah = "Semua";
  const searchEl = document.getElementById("searchInput");
  if (searchEl) searchEl.value = code;

  const matchSantri = state.santri.some((s) =>
    `${s.nama} ${s.nis} ${s.halaqah} ${s.wali} ${s.dob} ${s.wa}`.toLowerCase().includes(q)
  );
  const matchGuru = state.guru.some((g) =>
    `${g.nama} ${g.nig} ${g.halaqah} ${g.dob} ${g.wa}`.toLowerCase().includes(q)
  );

  if (dashTab === "santri" && !matchSantri && matchGuru) {
    setDashTab("guru");
  } else if (dashTab === "guru" && !matchGuru && matchSantri) {
    setDashTab("santri");
  } else {
    renderDashboard();
  }
  showToast(`Hasil scan barcode: ${code}`);
};

function filterByMonths(records, months) {
  const cutoff = new Date();
  cutoff.setMonth(cutoff.getMonth() - months);
  return records.filter((r) => new Date(r.date + "T00:00:00") >= cutoff);
}

function computeRaporStats(santri, months) {
  const all = state.absensi.filter((a) => a.santriId === santri.id);
  const logs = filterByMonths(all, months);
  const countStatus = (st) => logs.filter((l) => l.status === st).length;

  const hafalanSetoran = logs
    .filter((l) => l.surat)
    .map((l) => `${l.surat}${l.ayat ? ` (${l.ayat})` : ""}`);

  const indScore = { "Tidak Lancar": 1, "Lancar": 2, "Lancar Sekali": 3 };
  const capScore = { "Tidak Bisa": 1, "Kurang Bisa": 2, "Bisa": 3, "Pandai": 4, "Kurang": 1, "Sangat Bisa": 4 };
  const adabScore = { "Tidak Baik": 1, "Kurang Baik": 2, "Baik": 3 };

  const avgLabel = (vals, labels) => {
    if (!vals.length) return "Belum ada data";
    const avg = vals.reduce((a, b) => a + b, 0) / vals.length;
    const rounded = Math.max(1, Math.min(labels.length, Math.round(avg)));
    return `${labels[rounded - 1]} (${avg.toFixed(1)})`;
  };

  const cat = halaqahCategory(santri.halaqah);
  const avgInd = avgLabel(logs.map((l) => indScore[l.indikator]).filter(Boolean), ["Tidak Lancar", "Lancar", "Lancar Sekali"]);
  const avgCap = cat === "TILAWAH"
    ? avgLabel(logs.map((l) => capScore[l.capaian]).filter(Boolean), ["Tidak Bisa", "Kurang Bisa", "Bisa", "Pandai"])
    : avgLabel(logs.map((l) => capScore[l.capaian]).filter(Boolean), ["Kurang", "Bisa", "Bisa", "Sangat Bisa"]);
  const avgAdab = avgLabel(logs.map((l) => adabScore[l.adab]).filter(Boolean), ["Tidak Baik", "Kurang Baik", "Baik"]);
  const guruPembimbing = state.guru.find((g) => g.halaqah === santri.halaqah) || state.guru[0];

  return {
    logs,
    hadir: countStatus("Hadir"),
    sakit: countStatus("Sakit"),
    izin: countStatus("Izin"),
    alpa: countStatus("Alpa"),
    hafalanSetoran,
    avgInd,
    avgCap,
    avgAdab,
    guruPembimbing
  };
}

function renderRapor() {
  const select = document.getElementById("raporSantriSelect");
  const prevVal = select.value;
  select.innerHTML = state.santri
    .map((s) => `<option value="${s.id}">${esc(s.nama)} (${esc(s.halaqah)})</option>`)
    .join("");
  if (prevVal && state.santri.some((s) => String(s.id) === prevVal)) {
    select.value = prevVal;
  }

  const santri = state.santri.find((s) => String(s.id) === select.value) || state.santri[0];
  const docEl = document.getElementById("raporDocument");
  if (!santri) {
    docEl.innerHTML = `<div class="card">Belum ada data santri.</div>`;
    return;
  }

  const months = Number(document.getElementById("raporPeriodSelect").value || 1);
  const stats = computeRaporStats(santri, months);
  const cat = halaqahCategory(santri.halaqah);
  const periodeLabel = months === 6 ? "Semester (6 Bulan)" : "Bulanan (1 Bulan)";

  docEl.innerHTML = `
    <div class="card">
      <div class="kop-surat">${kopHtml(`LAPORAN CAPAIAN BELAJAR SANTRI • PERIODE ${periodeLabel.toUpperCase()}`)}</div>
      <div class="stamp" style="margin-bottom:10px;">Dicetak: ${nowStamp()}</div>
      <div style="display:flex;gap:14px;align-items:flex-start;flex-wrap:wrap;margin-bottom:12px;">
        <div class="avatar" style="width:64px;height:64px;">${santri.foto ? `<img src="${esc(santri.foto)}" alt="${esc(santri.nama)}"/>` : esc(initials(santri.nama))}</div>
        <div style="flex:1;min-width:220px;">
          <div style="font-size:18px;font-weight:800;">${esc(santri.nama)}</div>
          <div style="font-size:13px;color:var(--primary-dark);font-weight:600;">NIS: ${esc(santri.nis)} • ${esc(santri.halaqah)}</div>
          <div style="font-size:12.5px;color:var(--muted);">Wali: ${esc(santri.wali)} (${esc(santri.wa)})</div>
          ${barcodeSvg(santri.dob)}
        </div>
      </div>

      <h4 style="margin:12px 0 6px;color:var(--primary);">Rekap Kehadiran (${periodeLabel})</h4>
      <div class="grid-3" style="grid-template-columns:repeat(4,1fr);">
        <div class="kpi"><div class="num">${stats.hadir}</div><div class="lbl">Hadir</div></div>
        <div class="kpi"><div class="num" style="color:var(--sakit);">${stats.sakit}</div><div class="lbl">Sakit</div></div>
        <div class="kpi"><div class="num" style="color:var(--izin);">${stats.izin}</div><div class="lbl">Izin</div></div>
        <div class="kpi"><div class="num" style="color:var(--alpa);">${stats.alpa}</div><div class="lbl">Alpa</div></div>
      </div>

      <h4 style="margin:14px 0 6px;color:var(--primary);">Akumulasi Evaluasi &amp; Capaian</h4>
      <table>
        <tbody>
          ${cat === "HAFALAN"
            ? `<tr><th style="width:36%;">Akumulasi Setoran Hafalan</th><td>${stats.hafalanSetoran.length ? esc(stats.hafalanSetoran.join("; ")) : "Belum ada setoran"}</td></tr>
               <tr><th>Rata-rata Kelancaran</th><td><strong>${esc(stats.avgInd)}</strong></td></tr>`
            : `<tr><th style="width:36%;">Rata-rata Capaian (${esc(santri.halaqah)})</th><td><strong>${esc(stats.avgCap)}</strong></td></tr>`}
          <tr><th>Rata-rata Adab &amp; Akhlak</th><td><strong>${esc(stats.avgAdab)}</strong></td></tr>
        </tbody>
      </table>

      <div class="sig-grid">
        <div class="sig-box">
          <div>Guru Halaqah</div>
          <div class="sig-line"></div>
          <strong>${esc(stats.guruPembimbing?.nama || "Guru Pembimbing")}</strong>
        </div>
        <div class="sig-box">
          <div>Pimpinan Rumah Tahfizh</div>
          <div class="sig-line"></div>
          <strong>${esc(state.profil.pimpinan)}</strong>
        </div>
        <div class="sig-box">
          <div>Orang Tua / Wali</div>
          <div class="sig-line"></div>
          <strong>${esc(santri.wali)}</strong>
        </div>
      </div>
    </div>`;
}

function exportRaporCsv() {
  const select = document.getElementById("raporSantriSelect");
  const santri = state.santri.find((s) => String(s.id) === select.value) || state.santri[0];
  if (!santri) return;
  const months = Number(document.getElementById("raporPeriodSelect").value || 1);
  const stats = computeRaporStats(santri, months);
  const rows = [
    [state.profil.nama],
    [state.profil.alamat],
    ["RAPOR SANTRI", months === 6 ? "Semester (6 Bulan)" : "Bulanan (1 Bulan)"],
    ["Timestamp", nowStamp()],
    ["NIS", santri.nis],
    ["Nama Santri", santri.nama],
    ["Halaqah", santri.halaqah],
    ["Tanggal Lahir", santri.dob],
    ["Nama Wali", santri.wali],
    [],
    ["Hadir", stats.hadir, "Sakit", stats.sakit, "Izin", stats.izin, "Alpa", stats.alpa],
    ["Setoran Hafalan", stats.hafalanSetoran.join("; ") || "-"],
    ["Rata-rata Kelancaran", stats.avgInd],
    ["Rata-rata Capaian", stats.avgCap],
    ["Rata-rata Adab/Akhlak", stats.avgAdab]
  ];
  downloadCsv(`Rapor_${santri.nama.replace(/\s+/g, "_")}.csv`, rows);
  showToast("File CSV Rapor Santri diunduh");
}

function openSyncModal() {
  document.getElementById("syncScriptUrl").value = state.scriptUrl || "";
  openModal("modalSync");
}

async function pullFromAppsScript() {
  const url = document.getElementById("syncScriptUrl").value.trim();
  if (!url) {
    showToast("Masukkan URL Web App Google Apps Script");
    return;
  }
  state.scriptUrl = url;
  persistState();
  try {
    showToast("Menarik data dari Google Sheets...");
    const res = await fetch(url);
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    const data = await res.json();

    let addedSantri = 0;
    let addedGuru = 0;

    if (Array.isArray(data.santri)) {
      data.santri.forEach((row) => {
        const nama = String(row.nama || "").trim();
        if (!nama) return;
        const nis = String(row.nis || "").trim();
        const exists = state.santri.some(
          (s) => (nis && s.nis === nis) || (s.nama.toLowerCase() === nama.toLowerCase() && s.dob === String(row.dob || ""))
        );
        if (!exists) {
          state.santri.push({
            id: Math.max(0, ...state.santri.map((s) => s.id)) + 1,
            nis: nis || `BQ-S-${String(state.santri.length + 1).padStart(3, "0")}`,
            nama,
            dob: String(row.dob || "01-01-2014"),
            halaqah: HALAQAH_LEVELS.includes(row.halaqah) ? row.halaqah : HALAQAH_LEVELS[0],
            wali: String(row.wali || "-"),
            wa: String(row.wa || "-"),
            foto: ""
          });
          addedSantri++;
        }
      });
    }

    if (Array.isArray(data.guru)) {
      data.guru.forEach((row) => {
        const nama = String(row.nama || "").trim();
        if (!nama) return;
        const nig = String(row.nig || "").trim();
        const exists = state.guru.some(
          (g) => (nig && g.nig === nig) || (g.nama.toLowerCase() === nama.toLowerCase() && g.dob === String(row.dob || ""))
        );
        if (!exists) {
          state.guru.push({
            id: Math.max(0, ...state.guru.map((g) => g.id)) + 1,
            nig: nig || `BQ-G-${String(state.guru.length + 1).padStart(3, "0")}`,
            nama,
            dob: String(row.dob || "01-01-1990"),
            wa: String(row.wa || "-"),
            halaqah: HALAQAH_LEVELS.includes(row.halaqah) ? row.halaqah : HALAQAH_LEVELS[0],
            foto: ""
          });
          addedGuru++;
        }
      });
    }

    persistState();
    closeModal("modalSync");
    renderProfil();
    renderDashboard();
    showToast(`Sync selesai: +${addedSantri} santri, +${addedGuru} guru`);
  } catch (err) {
    showToast(`Gagal sync: ${err.message}`);
  }
}

function exportBackupJson() {
  const blob = new Blob([JSON.stringify(state, null, 2)], { type: "application/json" });
  const url = URL.createObjectURL(blob);
  const a = document.createElement("a");
  a.href = url;
  a.download = `Backup_Baitul_Quran_${todayIso()}.json`;
  a.click();
  URL.revokeObjectURL(url);
  showToast("Backup JSON diunduh");
}

function importBackupJson(file) {
  if (!file) return;
  const reader = new FileReader();
  reader.onload = () => {
    try {
      const parsed = JSON.parse(String(reader.result || "{}"));
      if (!parsed.profil || !Array.isArray(parsed.santri) || !Array.isArray(parsed.guru)) {
        throw new Error("Format backup tidak valid");
      }
      state = parsed;
      persistState();
      closeModal("modalSync");
      renderProfil();
      renderDashboard();
      showToast("Data berhasil dipulihkan dari backup");
    } catch (e) {
      showToast(`Gagal memulihkan: ${e.message}`);
    }
  };
  reader.readAsText(file);
}

if ("serviceWorker" in navigator) {
  window.addEventListener("load", () => {
    navigator.serviceWorker.register("./sw.js").catch(() => {});
  });
}

window.addEventListener("DOMContentLoaded", () => {
  renderProfil();
});
