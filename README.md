# Meowney

ini aplikasi pencatat keuangan punyaku. jadi kalau aku habis belanja atau bayar sesuatu, tinggal foto struknya atau screenshot pembayaran terus masukin ke aplikasi. nanti nama tokonya, tanggal sama jamnya, totalnya, barangnya, sampai keperluannya buat apa itu kebaca sendiri.

hasil bacaannya tetap bisa aku edit lagi sebelum disimpan soalnya scan kan ga selamanya bener. kadang kategori makan malah kebaca yang lain, jadi mending dicek dulu baru digeser buat simpan.

pengeluarannya dihitung per bulan. kalau udah ganti bulan mulai dari nol lagi tapi histori setahun ke belakang tetap ada. ada halaman ringkasan juga buat lihat uangnya pergi ke mana aja, rata rata per hari berapa, sama hari paling boros kapan. profile nya ga usah login, nama bio sama foto bisa diganti dari penyimpanan hp.

temanya ngikutin mockup blob kucing, latar navy gelap, lembar putih tepinya meleleh, aksen peach, kucing hitam mata besar. icon aplikasinya juga kucing yang sama lagi megang struk.

## cara build

butuh JDK 17 sama Android SDK platform 34 dan build tools 34. habis itu jalanin aja ini

```
bash build.sh
```

nanti apk nya keluar di folder atasnya. keystore buat tanda tangan ga ikut di repo ini ya, jadi kalau build sendiri nanti dibuatkan keystore baru otomatis sama scriptnya.

## isi foldernya

kode utamanya ada di src, gambar icon di res, font di assets, sama library ML Kit buat baca teks struknya ada di libs-deps. pembaca struknya udah nempel di dalam apk jadi ga perlu unduh data tambahan lagi pas aplikasi dibuka.
