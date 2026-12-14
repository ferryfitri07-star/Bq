# Aplikasi Web — Rumah Tahfizh Baitul Qur'an

Aplikasi Web (PWA) responsif untuk pencatatan data santri, data guru, sheet terpadu, absensi harian 8 tingkatan halaqah, dan rapor individual santri **Rumah Tahfizh Baitul Qur'an** (*Jorong Baringin, Nagari Pitalah, Kecamatan Batipuh, Kabupaten Tanah Datar, Provinsi Sumatera Barat*).

## Cara Menjalankan Aplikasi Web
1. Unggah seluruh isi folder `web-app/` (`index.html`, `styles.css`, `app.js`, `manifest.json`, `sw.js`) ke layanan hosting statis gratis seperti **GitHub Pages**, **Netlify**, atau **Vercel**, atau jalankan server lokal:
   - `python3 -m http.server 8080` di dalam folder `web-app/` lalu buka `http://localhost:8080`.
2. Aplikasi berjalan offline-first di browser (data tersimpan di `localStorage`) dan mendukung cetak PDF serta ekspor `.csv` / `.json`.

## Cara Deploy Google Apps Script (Formulir Online & Sync Google Sheets)
1. Buat Google Spreadsheet baru di Google Drive.
2. Buka **Extensions → Apps Script**.
3. Salin isi `google-apps-script/Code.gs` ke `Code.gs`.
4. Tambahkan 2 file HTML di Apps Script:
   - `FormSantri` (dari `google-apps-script/FormSantri.html`)
   - `FormGuru` (dari `google-apps-script/FormGuru.html`)
5. Klik **Deploy → New deployment → Web app**, pilih **Execute as: Me** dan **Who has access: Anyone**.
6. Salin URL `/exec` hasil deploy:
   - URL Sync JSON (aplikasi Android & Web): `https://script.google.com/macros/s/ID_ANDA/exec`
   - Link Formulir Data Santri: `https://script.google.com/macros/s/ID_ANDA/exec?page=santri`
   - Link Formulir Data Guru: `https://script.google.com/macros/s/ID_ANDA/exec?page=guru`
7. Tempel kedua link formulir tersebut pada menu **Link Formulir Data Santri & Guru** di aplikasi Android maupun aplikasi web.
