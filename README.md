# Network Clash

**Network Clash** adalah game *Card Battler* bertema *Cybersecurity* di mana pemain akan terjun langsung ke dalam medan perang digital. Kamu bisa memilih untuk menjadi **Sysadmin** yang tangguh untuk melindungi jaringan, atau bergabung dengan sindikat *hacker* misterius bernama **O.M.E.G.A** untuk meretas dan menghancurkan pertahanan sistem!

Game ini dikembangkan menggunakan **LibGDX (Java)** untuk *Frontend* dan **Spring Boot** untuk *Backend* (sistem Autentikasi, Database, Gacha, & Sinkronisasi Profil).

---

## Fitur Utama

- **Dua Faksi Unik**: Bermain sebagai `Sysadmin` (Fokus pada pertahanan dan utilitas) atau `O.M.E.G.A` (Fokus pada serangan agresif dan *malware*).
- **Deck Builder & Gacha System**: Tarik kartu baru menggunakan *Jigsaw Coins* / *NetCoins* dari sistem *Gacha*, lalu susun *Deck* terbaikmu yang terdiri dari 10 kartu.
- **Lane-Based Combat**: Pertarungan terjadi di atas 4 jalur jaringan (Lanes) yang ikonik: *Localhost, DMZ, Cloud Storage, dan Dark Node*.
- **Leveling & Special Mechanics**: Terdapat 5 Level (Stage) yang semakin sulit. Setiap level membawa mutasi/aturan spesial seperti *Data Leak*, *Honeypot*, hingga *Fork Bomb Protocol*.
- **Online Profile & Authentication**: Sistem *Login*, penyimpanan *inventory* kartu, dan mata uang (NetCoins/JigsawCoins) yang tersinkronisasi secara *real-time* ke *database server*.

---

## Screenshots

| Main Menu | Gacha System |
| :---: | :---: |
| ![Main Menu](Frontend/assets/images/menu.png) | ![Gacha System](Frontend/assets/images/gacha.png) |

| Deck Builder | Gameplay / Combat |
| :---: | :---: |
| ![Deck Builder](Frontend/assets/images/deck%20building.png) | ![Gameplay](Frontend/assets/images/gameplay.png) |

| Injection Minigame |
| :---: |
| ![Injection Game](Frontend/assets/images/injection%20game.png) |

---

## Cara Bermain (How to Play)

1. **Pilih Faksi**: Saat pertama kali masuk mode *Play*, pilih faksimu (Sysadmin atau O.M.E.G.A).
2. **Atur Deck (Deck Builder)**: Pastikan kamu menyusun 10 kartu andalan sebelum masuk ke pertempuran. Kamu bisa mendapatkan kartu tambahan dari menu **Gacha**.
3. **Mulai Pertempuran**: 
   - Di awal permainan, kamu akan menarik beberapa kartu ke Tangan (*Hand*).
   - Setiap kartu memiliki biaya **RAM** (berfungsi seperti *Mana* atau *Energy*).
   - *Drag & Drop* kartu dari tangan ke *Lane* (jalur) yang terbuka untuk meletakkannya (Deploy) ke *Board*.
4. **Fase Penyerangan (Combat Phase)**: 
   - Klik kartu yang sudah kamu *deploy*, lalu klik target (kartu musuh) untuk menyerang.
   - Jika *Lane* musuh kosong, seranganmu akan langsung mengurangi HP utama (Core HP) milik musuh!
5. **Kemenangan**: Habisi Core HP musuh (AI) menjadi 0 untuk memenangkan *stage* dan melaju ke level berikutnya!

---

##  Persyaratan Sistem & Instalasi

### 1. Kebutuhan *Software*
- **Java Development Kit (JDK)** minimal versi 17.
- **PostgreSQL** (Untuk *database* backend).
- **Gradle** (Untuk *build* frontend LibGDX).

### 2. Menjalankan Frontend (LibGDX)
1. Buka folder `Frontend`.
2. Jalankan `java/com/NCFrontend/lwjgl3/Lwjgl3Launcher.java`

---
