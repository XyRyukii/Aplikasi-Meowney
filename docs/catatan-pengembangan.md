# catatan pengembangan

Kesulitan nyata pas bikin Meowney, dicatat biar tidak keulang.

## background header nabrak isi

Di v1.6 background blob di header nabrak chip filter, tanggal sama kartu pertama kepotong, kelihatan kayak bug. Di v1.8 blob-nya dibuang, diganti header gradasi sama lengkungan halus, isi halaman mulai di bawah lengkungan.

## cadangan spreadsheet tidak bisa 100% otomatis

Login Google buat cadangan butuh Client ID dari akun pengguna sendiri, jadi setup pertama tetap manual sekali. Alurnya sudah dipasang, tapi belum dites end-to-end sampai tersambung. Panduan ada di `apps-script/PANDUAN.md`.

## ikon brand bukan logo resmi

Brand kedeteksi dari nama toko, ikonnya badge inisial warna brand. Logo resmi tidak di-hotlink biar tetap offline dan tidak kena copyright.

## data lokal bisa hilang

Data utama di hp, ganti hp atau app kehapus bisa hilang. Makanya ada cadangan Spreadsheet, restore selalu pakai konfirmasi.

## tes di emulator lambat

Emulator yang dipakai lambat, screenshot loading sering tidak ketangkap dan halaman panjang kadang putih sebentar padahal app jalan. Hasil akhir tetap perlu dicek di hp asli. Install APK dari luar Play Store juga bisa kena peringatan Play Protect, itu normal buat APK sideload.
