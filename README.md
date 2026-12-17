# Smart River Way Kanan

Sistem monitoring lingkungan sungai berbasis JavaFX dengan arsitektur **MVC (Model–View–Controller)** untuk mengelola data sensor (Ketinggian Air, Curah Hujan, CCTV Bantaran Sungai), petugas lapangan, serta penyimpanan data secara persisten menggunakan Serialization.

## 1. Struktur Arsitektur MVC

Proyek telah di-refactor ke dalam paket terpisah untuk memisahkan tanggung jawab kode (Model, View, Controller, dan Test):

* `com.mycompany.smartriverwaykanan`
  * `Launcher.java` — Titik masuk aplikasi untuk menjalankan JavaFX.
  * `SmartRiverWayKanan.java` — Kelas utama aplikasi yang memuat tampilan FXML.
* `com.mycompany.smartriverwaykanan.model`
  * `SensorLingkungan.java` — Kelas abstrak/induk untuk seluruh jenis sensor.
  * `SensorKetinggianAir.java`, `SensorCurahHujan.java`, `CCTVBantaranSungai.java` — Subkelas sensor.
  * `DapatDikalibrasi.java`, `DapatKirimSinyal.java` — Interface kemampuan sensor.
  * `InspeksiLapangan.java`, `Petugas.java`, `RuangKontrol.java` — Entitas pendukung sistem.
  * `PusatMonitoring.java` — Pengelola data utama dan operasi File I/O (simpan & muat `.dat`).
  * `SensorTidakDitemukanException.java` — Custom exception pencarian sensor.
* `com.mycompany.smartriverwaykanan.view`
  * `DialogHelper.java` — Pembantu dialog dan notifikasi UI.
  * `src/main/resources/com/mycompany/smartriverwaykanan/DashboardView.fxml` — Desain antarmuka utama (FXML).
* `com.mycompany.smartriverwaykanan.controller`
  * `DashboardController.java` — Penghubung antara antarmuka (`View`) dan logika bisnis (`Model`).
* `com.mycompany.smartriverwaykanan.test`
  * `ModelTest.java` — Pengujian unit dan integrasi lapisan Model tanpa menjalankan GUI.

## 2. Perbaikan & Refactoring yang Dilakukan

1. **Refactoring Paket MVC:** Memindahkan seluruh kelas ke paket `model`, `view`, `controller`, dan `test` menggunakan fitur **Refactor → Move** di NetBeans serta memperbarui atribut `fx:controller` di `DashboardView.fxml`.
2. **Validasi ID Petugas (`Petugas.java`):** Menambahkan validasi regex `P-\\d+` pada konstruktor `Petugas` agar format ID yang tidak sesuai melempar `IllegalArgumentException`.
3. **Enkapsulasi Data (`PusatMonitoring.java` & `DashboardController.java`):** Mengubah return value `getDaftarSensor()` menjadi `Collections.unmodifiableList(this.daftarSensor)` serta menyesuaikan tipe data variabel pada `muatListSensor()` di `DashboardController.java` dari `ArrayList` menjadi `List`.
4. **Penyesuaian Unit Test (`ModelTest.java`):** Menyesuaikan blok `catch` pada pengujian TC-02 dan TC-03 untuk menangani *checked/runtime exception* secara tepat.

## 3. Hasil Pengujian (`ModelTest.java`)

Pengujian dijalankan menggunakan Maven/NetBeans pada **17 Desember 2026** dengan status **`BUILD SUCCESS`** (waktu eksekusi **5.335 detik**).

| Kode Uji | Jenis | Skenario | Status | Keterangan |
| :--- | :--- | :--- | :---: | :--- |
| TC-01 | Positive | Pembuatan objek `SensorKetinggianAir` valid | **PASS** | Objek berhasil dibuat dan ID sesuai. |
| TC-02 | Negative | Validasi tahun pasang di luar rentang (1990) | **PASS** | Ditolak dengan pesan tahun pasang harus berada di antara 2001 dan 2026. |
| TC-03 | Negative | Validasi format ID Petugas salah (`"X99"`) | **PASS** | Ditolak karena format ID harus diawali `'P-'` diikuti angka (contoh: `P-01`). |
| TC-04 | Negative | Enkapsulasi daftar sensor (`read-only`) | **PASS** | `unmodifiableList` berhasil menjaga data agar tidak dapat diubah langsung. |
| TC-05 | Integration | Simpan & muat data ke file (`.dat`) | **PASS** | Serialization & deserialization berjalan lancar. |

## 4. Catatan Tambahan

* Validasi form input petugas di antarmuka GUI (`DashboardController.java`) masih menggunakan pola `PTG-\\d{2}` (contoh: `PTG-01`), sedangkan validasi konstruktor pada `Petugas.java` untuk keperluan pengujian unit (`ModelTest.java`) menggunakan pola `P-\\d+` (contoh: `P-01`). Keduanya dapat diseragamkan jika nantinya dilakukan pengujian input petugas langsung melalui antarmuka GUI.
