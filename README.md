# Meowney

![Meowney](docs/meowney-introduction-v1.8.jpg)

aplikasi pencatat keuangan, tinggal foto struk atau screenshot pembayaran, nama toko, tanggal, total sama barangnya kebaca sendiri. hasilnya masih bisa diedit sebelum disimpan.

pengeluaran dihitung per bulan, histori setahun tetap ada. ada riwayat, ringkasan, ikon brand otomatis, sama cadangan ke Google Spreadsheet. profil ga usah login.

## v1.8

- scan struk/screenshot otomatis kecatet
- sisa uang sebulan
- riwayat + ikon brand otomatis
- ringkasan grafik 12 bulan
- cadangan Spreadsheet login Google, panduan di `apps-script/PANDUAN.md`
- tanpa login buat pakai, manual juga bisa

apk ada di [Releases](https://github.com/XyRyukii/Aplikasi-Meowney/releases), versi lama tetap ada di sana.

## build

butuh JDK 17, Android SDK 34, terus `bash build.sh`. keystore ga ikut di repo, build sendiri nanti dibuatkan baru.
