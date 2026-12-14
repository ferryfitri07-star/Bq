/**
 * Google Apps Script Backend — Rumah Tahfizh Baitul Qur'an
 * Jorong Baringin, Nagari Pitalah, Kec. Batipuh, Kab. Tanah Datar
 *
 * Fitur:
 * 1. GET ?page=santri  -> Menampilkan Formulir Pendaftaran Santri online
 * 2. GET ?page=guru    -> Menampilkan Formulir Data Guru online
 * 3. GET (tanpa param) -> Mengembalikan JSON { santri: [...], guru: [...] } untuk tombol Sync di Aplikasi Android & Web
 * 4. POST JSON         -> Menyimpan data baru langsung ke sheet "Santri" atau "Guru"
 */

var SHEET_SANTRI = "Santri";
var SHEET_GURU = "Guru";

function getOrCreateSheet_(name, headers) {
  var ss = SpreadsheetApp.getActiveSpreadsheet();
  var sheet = ss.getSheetByName(name);
  if (!sheet) {
    sheet = ss.insertSheet(name);
    sheet.appendRow(headers);
    sheet.getRange(1, 1, 1, headers.length).setFontWeight("bold").setBackground("#00A859").setFontColor("#FFFFFF");
  } else if (sheet.getLastRow() === 0) {
    sheet.appendRow(headers);
  }
  return sheet;
}

function doGet(e) {
  var page = (e && e.parameter && e.parameter.page) ? String(e.parameter.page).toLowerCase() : "";

  if (page === "santri") {
    return HtmlService.createHtmlOutputFromFile("FormSantri")
      .setTitle("Formulir Data Santri — Rumah Tahfizh Baitul Qur'an")
      .setXFrameOptionsMode(HtmlService.XFrameOptionsMode.ALLOWALL);
  }

  if (page === "guru") {
    return HtmlService.createHtmlOutputFromFile("FormGuru")
      .setTitle("Formulir Data Guru — Rumah Tahfizh Baitul Qur'an")
      .setXFrameOptionsMode(HtmlService.XFrameOptionsMode.ALLOWALL);
  }

  var santriSheet = getOrCreateSheet_(SHEET_SANTRI, ["Timestamp", "NIS", "Nama", "Tanggal Lahir", "Halaqah", "Nama Wali", "No WA", "Alamat"]);
  var guruSheet = getOrCreateSheet_(SHEET_GURU, ["Timestamp", "NIG", "Nama", "Tanggal Lahir", "Halaqah", "No WA", "Alamat"]);

  var payload = {
    institution: "Rumah Tahfizh Baitul Qur'an",
    generatedAt: new Date().toISOString(),
    santri: rowsToObjects_(santriSheet, "santri"),
    guru: rowsToObjects_(guruSheet, "guru")
  };

  return ContentService
    .createTextOutput(JSON.stringify(payload))
    .setMimeType(ContentService.MimeType.JSON);
}

function rowsToObjects_(sheet, type) {
  var data = sheet.getDataRange().getValues();
  if (data.length <= 1) return [];
  var out = [];
  for (var i = 1; i < data.length; i++) {
    var r = data[i];
    if (!r[2]) continue;
    if (type === "santri") {
      out.push({
        nis: String(r[1] || ""),
        nama: String(r[2] || ""),
        dob: String(r[3] || ""),
        halaqah: String(r[4] || "Halaqah Juz 30"),
        wali: String(r[5] || ""),
        wa: String(r[6] || ""),
        alamat: String(r[7] || "")
      });
    } else {
      out.push({
        nig: String(r[1] || ""),
        nama: String(r[2] || ""),
        dob: String(r[3] || ""),
        halaqah: String(r[4] || "Halaqah Juz 30"),
        wa: String(r[5] || ""),
        alamat: String(r[6] || "")
      });
    }
  }
  return out;
}

function saveSantriForm(form) {
  var sheet = getOrCreateSheet_(SHEET_SANTRI, ["Timestamp", "NIS", "Nama", "Tanggal Lahir", "Halaqah", "Nama Wali", "No WA", "Alamat"]);
  var nis = form.nis && form.nis.trim() ? form.nis.trim() : "BQ-S-" + String(sheet.getLastRow()).padStart(3, "0");
  sheet.appendRow([
    new Date(),
    nis,
    form.nama || "",
    form.dob || "",
    form.halaqah || "Halaqah Juz 30",
    form.wali || "",
    form.wa || "",
    form.alamat || ""
  ]);
  return { ok: true, nis: nis };
}

function saveGuruForm(form) {
  var sheet = getOrCreateSheet_(SHEET_GURU, ["Timestamp", "NIG", "Nama", "Tanggal Lahir", "Halaqah", "No WA", "Alamat"]);
  var nig = form.nig && form.nig.trim() ? form.nig.trim() : "BQ-G-" + String(sheet.getLastRow()).padStart(3, "0");
  sheet.appendRow([
    new Date(),
    nig,
    form.nama || "",
    form.dob || "",
    form.halaqah || "Halaqah Juz 30",
    form.wa || "",
    form.alamat || ""
  ]);
  return { ok: true, nig: nig };
}

function doPost(e) {
  try {
    var body = JSON.parse(e.postData.contents || "{}");
    var result = body.type === "guru" ? saveGuruForm(body) : saveSantriForm(body);
    return ContentService
      .createTextOutput(JSON.stringify(result))
      .setMimeType(ContentService.MimeType.JSON);
  } catch (err) {
    return ContentService
      .createTextOutput(JSON.stringify({ ok: false, error: err.message }))
      .setMimeType(ContentService.MimeType.JSON);
  }
}
