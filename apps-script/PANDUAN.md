# Sambungkan Google Spreadsheet otomatis

Di aplikasi: Profil, Cadangan Spreadsheet, Sambungkan Google.
Login Google sekali, spreadsheet Meowney dibuat otomatis di Drive kamu.
Sesudah itu catatan tercadangkan sendiri tiap ada perubahan.

## Sekali saja di awal, buat Client ID

Ini yang hanya bisa dibuat pemilik akun Google, sekitar 5 menit.

1. Buka console.cloud.google.com, buat project baru, nama bebas contoh Meowney.
2. Menu APIs and Services, Library. Aktifkan Google Sheets API dan Google Drive API.
3. Menu APIs and Services, OAuth consent screen. Pilih External, isi nama aplikasi Meowney dan email kamu, simpan. Di bagian Test users tambahkan email Google kamu sendiri.
4. Menu APIs and Services, Credentials, Create Credentials, OAuth client ID.
5. Application type pilih Web application. Di Authorized redirect URIs tambahkan persis ini:
   id.zar.keuanganstruk://oauth2redirect
6. Create, salin Client ID-nya.
7. Di Meowney masuk Profil, Cadangan Spreadsheet, Sambungkan Google, tempel Client ID, Simpan lalu login.
8. Login pakai akun Google kamu, izinkan. Spreadsheet Meowney langsung dibuat otomatis.

Catatan: selama aplikasi masih mode Testing di Google Cloud, yang bisa login hanya email yang didaftarkan sebagai Test users. Itu cukup buat pemakaian sendiri.

## Cara lama

Kalau tidak mau pakai login Google, cara lama pakai Apps Script masih ada di aplikasi, tombol Cara lama pakai Apps Script. Isi Code.gs ditempel ke Extensions, Apps Script di spreadsheet kamu, deploy sebagai Web app, alamat /exec ditempel ke aplikasi.
