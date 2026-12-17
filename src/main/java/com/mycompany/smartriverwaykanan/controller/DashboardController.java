package com.mycompany.smartriverwaykanan.controller;

import com.mycompany.smartriverwaykanan.model.CCTVBantaranSungai;
import com.mycompany.smartriverwaykanan.model.DapatDikalibrasi;
import com.mycompany.smartriverwaykanan.view.DialogHelper;
import com.mycompany.smartriverwaykanan.model.InspeksiLapangan;
import com.mycompany.smartriverwaykanan.model.Petugas;
import com.mycompany.smartriverwaykanan.model.PusatMonitoring;
import com.mycompany.smartriverwaykanan.model.SensorCurahHujan;
import com.mycompany.smartriverwaykanan.model.SensorKetinggianAir;
import com.mycompany.smartriverwaykanan.model.SensorLingkungan;
import com.mycompany.smartriverwaykanan.model.SensorTidakDitemukanException;
import java.util.*;
import javafx.scene.input.*;
import javafx.scene.control.*;
import javafx.fxml.FXML;
import java.time.LocalDate;
import javafx.event.ActionEvent;
import javafx.scene.control.Alert.AlertType;

public class DashboardController {

    private PusatMonitoring pusatWayKanan;
    private Runnable onLogoutCallback;

    // Menyimpan indeks asli agar ListView tetap akurat saat difilter Live Search
    private final List<Integer> indeksTampil = new ArrayList<>();

    // --- KOMPONEN TOP & BOTTOM ---
    @FXML private Label lblJudulPusat;
    @FXML private Label lblPetugasAktif;
    @FXML private Label lblStatusBar;
    @FXML private Label lblStatistik;

    // --- TAB 1: SENSOR ---
    @FXML private ToggleGroup tgJenisSensor;
    @FXML private RadioButton rbWaterLevel;
    @FXML private RadioButton rbRainfall;
    @FXML private RadioButton rbCCTV;

    @FXML private TextField tfIdSensor;
    @FXML private Label lblErrorId;
    @FXML private TextField tfLokasi;
    @FXML private Label lblErrorLokasi;
    @FXML private ComboBox<String> cbZonaSungai;
    @FXML private Label lblErrorZona;
    @FXML private TextField tfTahun;
    @FXML private Label lblErrorTahun;
    @FXML private DatePicker dpTanggalPasang;
    @FXML private Label lblErrorTanggal;
    @FXML private Label lblKhusus;
    @FXML private TextField tfKhusus;
    @FXML private Label lblErrorKhusus;
    @FXML private TextArea taCatatanTeknis;
    @FXML private CheckBox chkAktifBeroperasi;

    @FXML private TextField tfCariSensor;
    @FXML private ListView<String> lvSensor;

    // --- TAB 2: PETUGAS ---
    @FXML private TextField tfIdPetugas;
    @FXML private Label lblErrorIdPetugas;
    @FXML private TextField tfNamaPetugas;
    @FXML private Label lblErrorNamaPetugas;
    @FXML private TextField tfEmailPetugas;
    @FXML private Label lblErrorEmailPetugas;
    @FXML private CheckBox chkSertifikasi;
    @FXML private Label lblErrorSertifikasi;
    @FXML private ListView<String> lvPetugas;

    // --- TAB 3: INSPEKSI & LOG ---
    @FXML private TextField tfIdPetugasInspeksi;
    @FXML private ComboBox<String> cbPilihSensor;
    @FXML private DatePicker dpTanggalInspeksi;
    @FXML private TextArea taLogInspeksi;

    @FXML
    public void initialize() {
        cbZonaSungai.getItems().addAll(
                "Hulu Way Umpu", "Tengah Blambangan Umpu", "Hilir Bahuga",
                "Anak Sungai Kasui", "DAS Baradatu", "Wilayah Banjit"
        );
        dpTanggalPasang.setValue(LocalDate.now());
        dpTanggalInspeksi.setValue(LocalDate.now());
    }

    public void initData(PusatMonitoring pusat, String namaOperator, Runnable onLogout) {
        this.pusatWayKanan = pusat;
        this.onLogoutCallback = onLogout;

        lblJudulPusat.setText(pusatWayKanan.getNamaPusat().toUpperCase());
        lblPetugasAktif.setText("Operator: " + namaOperator);
        refreshSemuaTampilan();
    }

    // =========================================================================
    // TAB 1: EVENT HANDLING, VALIDASI, ERROR HANDLING & DIALOG SENSOR
    // =========================================================================

    @FXML
    private void handlePilihJenis(ActionEvent event) {
        if (rbWaterLevel.isSelected()) {
            lblKhusus.setText("Ketinggian Air (cm):");
            tfKhusus.setPromptText("Contoh: 185");
        } else if (rbRainfall.isSelected()) {
            lblKhusus.setText("Curah Hujan (mm/jam):");
            tfKhusus.setPromptText("Contoh: 75");
        } else {
            lblKhusus.setText("Resolusi Kamera:");
            tfKhusus.setPromptText("Contoh: 4K Ultra HD");
        }
        lblErrorKhusus.setText("");
        tfKhusus.setStyle("");
    }

    // 1. Pemanfaatan Parameter ActionEvent (getSource) untuk 2 tombol berbeda
    @FXML
    private void handleAksiSensor(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnTambahSensor".equals(sumber.getId())) {
            prosesTambahSensor();
        } else if ("btnResetSensor".equals(sumber.getId())) {
            resetFormSensor();
            lblStatusBar.setText("Form sensor dibersihkan.");
        }
    }

    // 2. Pemanfaatan Parameter KeyEvent (KeyCode.ENTER pada TextField)
    @FXML
    private void handleKeyFormSensor(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            prosesTambahSensor();
        }
    }

    private void prosesTambahSensor() {
        bersihkanErrorSensor();
        boolean isValid = true;

        String id = tfIdSensor.getText().trim().toUpperCase();
        String lokasi = tfLokasi.getText().trim();
        String zona = cbZonaSungai.getValue();
        String teksTahun = tfTahun.getText().trim();
        LocalDate tanggalPasang = dpTanggalPasang.getValue();
        String teksKhusus = tfKhusus.getText().trim();

        // VALIDASI 1: Presence, Regex & Business Rule Uniqueness
        if (id.isEmpty()) {
            setErrorField(tfIdSensor, lblErrorId, "ID Sensor wajib diisi.");
            isValid = false;
        } else if (!id.matches("^[SC]-\\d{3}$")) {
            setErrorField(tfIdSensor, lblErrorId, "Format ID harus S-001 atau C-001.");
            isValid = false;
        } else if (pusatWayKanan.isIdSensorTerdaftar(id)) {
            setErrorField(tfIdSensor, lblErrorId, "ID Sensor " + id + " sudah terdaftar!");
            isValid = false;
        }

        if (lokasi.isEmpty()) {
            setErrorField(tfLokasi, lblErrorLokasi, "Lokasi kecamatan wajib diisi.");
            isValid = false;
        } else if (lokasi.length() < 3) {
            setErrorField(tfLokasi, lblErrorLokasi, "Nama kecamatan minimal 3 karakter.");
            isValid = false;
        }

        // VALIDASI 2: Null Check pada ComboBox & DatePicker
        if (zona == null) {
            cbZonaSungai.setStyle("-fx-border-color: #dc2626;");
            lblErrorZona.setText("Silakan pilih zona DAS sungai.");
            isValid = false;
        }

        if (tanggalPasang == null) {
            dpTanggalPasang.setStyle("-fx-border-color: #dc2626;");
            lblErrorTanggal.setText("Tanggal pasang wajib dipilih.");
            isValid = false;
        } else if (tanggalPasang.isAfter(LocalDate.now())) {
            // VALIDASI 3: Range / Boundary Check pada Tanggal
            dpTanggalPasang.setStyle("-fx-border-color: #dc2626;");
            lblErrorTanggal.setText("Tanggal pasang tidak boleh melebihi hari ini.");
            isValid = false;
        }

        if (teksTahun.isEmpty()) {
            setErrorField(tfTahun, lblErrorTahun, "Tahun pasang wajib diisi.");
            isValid = false;
        }

        if (teksKhusus.isEmpty()) {
            setErrorField(tfKhusus, lblErrorKhusus, "Kolom ini wajib diisi.");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Gagal",
                    "Data Sensor Belum Lengkap",
                    "Periksa kembali kolom yang ditandai warna merah sebelum menyimpan.");
            return;
        }

        // ERROR HANDLING BERLAPIS: NumberFormatException, IllegalArgumentException, Exception
        try {
            int tahun = Integer.parseInt(teksTahun);
            SensorLingkungan sensorBaru;

            if (rbWaterLevel.isSelected()) {
                int cm = Integer.parseInt(teksKhusus);
                sensorBaru = new SensorKetinggianAir(id, lokasi, tahun, cm);
            } else if (rbRainfall.isSelected()) {
                int mm = Integer.parseInt(teksKhusus);
                sensorBaru = new SensorCurahHujan(id, lokasi, tahun, mm);
            } else {
                sensorBaru = new CCTVBantaranSungai(id, lokasi, tahun, teksKhusus);
            }

            sensorBaru.setZonaSungai(zona);
            sensorBaru.setTanggalPemasangan(tanggalPasang);
            sensorBaru.setCatatanTeknis(taCatatanTeknis.getText().trim());
            sensorBaru.setAktifBeroperasi(chkAktifBeroperasi.isSelected());

            pusatWayKanan.tambahSensor(sensorBaru);
            resetFormSensor();
            refreshSemuaTampilan();

            lblStatusBar.setText("Sensor \"" + id + "\" berhasil ditambahkan.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Berhasil",
                    "Perangkat sensor berhasil ditambahkan ke " + pusatWayKanan.getNamaPusat() + ".");

        } catch (NumberFormatException e) {
            setErrorField(tfTahun, lblErrorTahun, "Pastikan tahun & nilai sensor berupa angka bulat.");
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Tipe Data",
                    "NumberFormatException Terdeteksi",
                    "Kolom Tahun Pasang / Ketinggian Air / Curah Hujan hanya boleh diisi angka bulat.");
        } catch (IllegalArgumentException e) {
            setErrorField(tfTahun, lblErrorTahun, e.getMessage());
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Aturan Bisnis Dilanggar",
                    "Nilai Di Luar Rentang", e.getMessage());
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Sistem",
                    "Gagal Menambahkan Sensor", e.getMessage());
            e.printStackTrace();
        }
    }

    // 3. KeyEvent Live Search
    @FXML
    private void handleLiveSearch(KeyEvent event) {
        muatListSensor(tfCariSensor.getText());
        lblStatusBar.setText("Filter aktif: \"" + tfCariSensor.getText() + "\"");
    }

    // 4. MouseEvent: Klik Ganda (getClickCount) & Klik Kanan (MouseButton.SECONDARY + getX/getY)
    @FXML
    private void handleKlikDaftarSensor(MouseEvent event) {
        int idxList = lvSensor.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) return;

        SensorLingkungan terpilih = pusatWayKanan.getSensorInt(indeksTampil.get(idxList));

        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Detail Perangkat Sensor",
                    terpilih.getIdSensor() + " - Kec. " + terpilih.getLokasiKecamatan(),
                    terpilih.getDetailLengkap());
        } else if (event.getButton() == MouseButton.SECONDARY) {
            lblStatusBar.setText(String.format(
                    "Klik kanan pada '%s' di koordinat (%.0f, %.0f) — Gunakan tombol di bawah untuk Kalibrasi/Hapus.",
                    terpilih.getIdSensor(), event.getX(), event.getY()));
        }
    }

    // 5. TextInputDialog + Custom Business Exception (SensorTidakDitemukanException)
    @FXML
    private void handleCariExact(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Cari Sensor (Exact ID)", "Pencarian ID Perangkat",
                "Masukkan ID Sensor lengkap (misal S-001):", "");

        hasil.ifPresent(idCari -> {
            if (idCari.trim().isEmpty()) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Input Kosong", "ID Sensor pencarian tidak boleh kosong.");
                return;
            }
            try {
                SensorLingkungan ditemukan = pusatWayKanan.cariSensorObjek(idCari);
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Sensor Ditemukan",
                        ditemukan.getIdSensor() + " - Kec. " + ditemukan.getLokasiKecamatan(),
                        ditemukan.getDetailLengkap());
            } catch (SensorTidakDitemukanException e) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Tidak Ditemukan",
                        "Custom Exception Tertangkap", e.getMessage());
            }
        });
    }

    // 6. ChoiceDialog<String> + Pengecekan Interface DapatDikalibrasi
    @FXML
    private void handleKalibrasiSensor(ActionEvent event) {
        try {
            int idxList = lvSensor.getSelectionModel().getSelectedIndex();
            if (idxList < 0) {
                throw new NullPointerException("Pilih terlebih dahulu satu sensor pada daftar sebelum melakukan kalibrasi.");
            }
            SensorLingkungan terpilih = pusatWayKanan.getSensorInt(indeksTampil.get(idxList));

            if (!(terpilih instanceof DapatDikalibrasi)) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Tidak Didukung",
                        "Perangkat \"" + terpilih.getIdSensor() + "\" (CCTV) tidak menerapkan kontrak DapatDikalibrasi.");
                return;
            }

            List<String> metodeKalibrasi = List.of(
                    "Kalibrasi Nol (Zero Point)",
                    "Kalibrasi Rentang Penuh (Span Check)",
                    "Kalibrasi Sensor Ultrasonik / Tipping Bucket"
            );
            Optional<String> hasilPilihan = DialogHelper.tampilkanPilihan(
                    "Kalibrasi Sensor", "Kalibrasi untuk: " + terpilih.getIdSensor(),
                    "Pilih metode kalibrasi lapangan:", metodeKalibrasi.get(0), metodeKalibrasi);

            hasilPilihan.ifPresent(metode -> {
                ((DapatDikalibrasi) terpilih).lakukanKalibrasi();
                lblStatusBar.setText("Kalibrasi [" + metode + "] selesai untuk " + terpilih.getIdSensor() + ".");
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Kalibrasi Selesai",
                        "Sensor " + terpilih.getIdSensor() + " berhasil dikalibrasi menggunakan metode:\n" + metode);
            });
        } catch (NullPointerException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Ada Pilihan", e.getMessage());
        }
    }

    // 7. AlertType.CONFIRMATION untuk Hapus Data
    @FXML
    private void handleHapusSensor(ActionEvent event) {
        int idxList = lvSensor.getSelectionModel().getSelectedIndex();
        if (idxList < 0) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Dipilih",
                    "Pilih sensor yang ingin dihapus dari daftar terlebih dahulu.");
            return;
        }

        int idxAsli = indeksTampil.get(idxList);
        SensorLingkungan target = pusatWayKanan.getSensorInt(idxAsli);

        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Penghapusan",
                "Hapus Sensor: " + target.getIdSensor() + " (" + target.getLokasiKecamatan() + ")",
                "Apakah Anda yakin ingin menghapus perangkat sensor ini secara permanen?");

        if (setuju) {
            pusatWayKanan.hapusSensor(idxAsli);
            refreshSemuaTampilan();
            lblStatusBar.setText("Sensor \"" + target.getIdSensor() + "\" telah dihapus.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Terhapus", "Data perangkat sensor berhasil dihapus.");
        }
    }

    // =========================================================================
    // TAB 2: REGISTRASI PETUGAS (VALIDASI REGEX, LENGTH, UNIQUENESS, CHECKBOX)
    // =========================================================================

    @FXML
    private void handleAksiPetugas(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnResetPetugas".equals(sumber.getId())) {
            resetFormPetugas();
            return;
        }

        bersihkanErrorPetugas();
        boolean isValid = true;

        String idP = tfIdPetugas.getText().trim().toUpperCase();
        String nama = tfNamaPetugas.getText().trim();
        String email = tfEmailPetugas.getText().trim();

        // Validasi Presence + Regex PTG-XX + Business Rule Uniqueness
        if (idP.isEmpty()) {
            setErrorField(tfIdPetugas, lblErrorIdPetugas, "ID Petugas wajib diisi.");
            isValid = false;
        } else if (!idP.matches("^PTG-\\d{2}$")) {
            setErrorField(tfIdPetugas, lblErrorIdPetugas, "Format ID harus PTG-01 (PTG- diikuti 2 angka).");
            isValid = false;
        } else if (pusatWayKanan.isIdPetugasTerdaftar(idP)) {
            setErrorField(tfIdPetugas, lblErrorIdPetugas, "ID " + idP + " sudah terdaftar (duplikasi ditolak).");
            isValid = false;
        }

        // Validasi Presence + Length Check
        if (nama.isEmpty()) {
            setErrorField(tfNamaPetugas, lblErrorNamaPetugas, "Nama lengkap wajib diisi.");
            isValid = false;
        } else if (nama.length() < 3) {
            setErrorField(tfNamaPetugas, lblErrorNamaPetugas, "Nama minimal 3 karakter.");
            isValid = false;
        }

        // Validasi Format Email menggunakan Regex
        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            setErrorField(tfEmailPetugas, lblErrorEmailPetugas, "Format email tidak valid (cth: andi@waykanan.go.id).");
            isValid = false;
        }

        // Validasi CheckBox sertifikasi
        if (!chkSertifikasi.isSelected()) {
            lblErrorSertifikasi.setText("Wajib memiliki sertifikasi K3 & kalibrasi lapangan.");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Petugas Gagal",
                    "Periksa kembali kolom ID Petugas, Nama, Email, dan sertifikasi lapangan.");
            return;
        }

        pusatWayKanan.tambahPetugas(new Petugas(idP, nama, email));
        resetFormPetugas();
        refreshSemuaTampilan();
        lblStatusBar.setText("Petugas baru terdaftar: " + nama + " (" + idP + ")");
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Pendaftaran Sukses",
                "Petugas " + nama + " berhasil didaftarkan ke HashMap sistem.");
    }

    // =========================================================================
    // TAB 3: INSPEKSI LAPANGAN (ASSOCIATION) & FILE I/O LOG
    // =========================================================================

    @FXML
    private void handleProsesInspeksi(ActionEvent event) {
        String idP = tfIdPetugasInspeksi.getText().trim().toUpperCase();
        int idxSensor = cbPilihSensor.getSelectionModel().getSelectedIndex();
        LocalDate tglInspeksi = dpTanggalInspeksi.getValue();

        if (idP.isEmpty() || idxSensor < 0 || tglInspeksi == null) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Form Belum Lengkap",
                    "Lengkapi ID Petugas, pilihan perangkat sensor, dan tanggal inspeksi.");
            return;
        }

        Petugas petugas = pusatWayKanan.getPetugas(idP);
        if (petugas == null) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Petugas Tidak Ditemukan",
                    "ID \"" + idP + "\" belum terdaftar. Daftarkan di tab Manajemen Petugas terlebih dahulu.");
            return;
        }

        SensorLingkungan item = pusatWayKanan.getSensorInt(idxSensor);
        if (!item.isAktifBeroperasi()) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Sensor Non-Aktif",
                    "Sensor \"" + item.getIdSensor() + "\" sedang berstatus non-aktif / maintenance.");
            return;
        }

        String struk = InspeksiLapangan.prosesInspeksiGUI(petugas, item, tglInspeksi);
        taLogInspeksi.setText(pusatWayKanan.bacaLogInspeksiTeks());
        lblStatusBar.setText("Inspeksi lapangan dicatat untuk " + petugas.getNama() + ".");
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Struk Inspeksi Lapangan",
                "Inspeksi Berhasil Dicatat", struk);
    }

    @FXML
    private void handleMuatLog(ActionEvent event) {
        taLogInspeksi.setText(pusatWayKanan.bacaLogInspeksiTeks());
        lblStatusBar.setText("File log_inspeksi.txt berhasil dimuat ulang.");
    }

    // =========================================================================
    // AKSI TOOLBAR TOP (TEXT INPUT DIALOG, SIMPAN, LOGOUT)
    // =========================================================================

    @FXML
    private void handleUbahNamaPusat(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Ubah Nama Posko", "Pembaruan Identitas Command Center",
                "Masukkan nama pusat monitoring baru:", pusatWayKanan.getNamaPusat());

        hasil.ifPresent(namaBaru -> {
            if (namaBaru.trim().length() < 3) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Nama Terlalu Pendek",
                        "Nama pusat monitoring minimal 3 karakter.");
            } else {
                pusatWayKanan.setNamaPusat(namaBaru.trim());
                lblJudulPusat.setText(pusatWayKanan.getNamaPusat().toUpperCase());
                lblStatusBar.setText("Nama posko diubah menjadi: " + namaBaru.trim());
            }
        });
    }

    @FXML
    public void handleSimpanData() {
        pusatWayKanan.simpanDataKeFile();
        lblStatusBar.setText("Data sistem berhasil disimpan ke data_smartriver.dat.");
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Penyimpanan Berhasil",
                "Seluruh data sensor dan petugas telah diserialisasi ke data_smartriver.dat.");
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Logout", "Keluar dari Dashboard",
                "Data akan disimpan otomatis sebelum kembali ke halaman Login. Lanjutkan?");
        if (setuju && onLogoutCallback != null) {
            pusatWayKanan.simpanDataKeFile();
            onLogoutCallback.run();
        }
    }

    // =========================================================================
    // HELPER INTERNAL PEMBARUAN UI & RESET
    // =========================================================================

    private void refreshSemuaTampilan() {
        muatListSensor(tfCariSensor.getText());

        lvPetugas.getItems().clear();
        for (Petugas p : pusatWayKanan.getDaftarPetugas()) {
            lvPetugas.getItems().add(p.getIdPetugas() + " — " + p.getNama() + " (" + p.getEmail() + ")");
        }

        cbPilihSensor.getItems().clear();
        for (SensorLingkungan s : pusatWayKanan.getDaftarSensor()) {
            cbPilihSensor.getItems().add(s.getIdSensor() + " - Kec. " + s.getLokasiKecamatan() + " (" + s.getZonaSungai() + ")");
        }

        taLogInspeksi.setText(pusatWayKanan.bacaLogInspeksiTeks());
        lblStatistik.setText("Sensor: " + pusatWayKanan.getJumlahSensor()
                           + " | Petugas: " + pusatWayKanan.getJumlahPetugas());
    }

    private void muatListSensor(String filter) {
        lvSensor.getItems().clear();
        indeksTampil.clear();

        String kunci = (filter == null) ? "" : filter.trim().toLowerCase();
        List<SensorLingkungan> semua = pusatWayKanan.getDaftarSensor();

        for (int i = 0; i < semua.size(); i++) {
            SensorLingkungan s = semua.get(i);
            if (kunci.isEmpty() || s.getIdSensor().toLowerCase().contains(kunci)
                    || s.getLokasiKecamatan().toLowerCase().contains(kunci)) {
                lvSensor.getItems().add((indeksTampil.size() + 1) + ". " + s.getInfoTeks()
                                      + " [" + s.getZonaSungai() + "]");
                indeksTampil.add(i);
            }
        }
    }

    private void setErrorField(TextField field, Label labelError, String pesan) {
        field.setStyle("-fx-border-color: #dc2626;");
        labelError.setText(pesan);
    }

    private void bersihkanErrorSensor() {
        tfIdSensor.setStyle("");      lblErrorId.setText("");
        tfLokasi.setStyle("");        lblErrorLokasi.setText("");
        cbZonaSungai.setStyle("");    lblErrorZona.setText("");
        tfTahun.setStyle("");         lblErrorTahun.setText("");
        dpTanggalPasang.setStyle(""); lblErrorTanggal.setText("");
        tfKhusus.setStyle("");        lblErrorKhusus.setText("");
    }

    private void resetFormSensor() {
        bersihkanErrorSensor();
        tfIdSensor.clear();
        tfLokasi.clear();
        tfTahun.clear();
        tfKhusus.clear();
        taCatatanTeknis.clear();
        dpTanggalPasang.setValue(LocalDate.now());
        chkAktifBeroperasi.setSelected(true);
    }

    private void bersihkanErrorPetugas() {
        tfIdPetugas.setStyle("");    lblErrorIdPetugas.setText("");
        tfNamaPetugas.setStyle("");  lblErrorNamaPetugas.setText("");
        tfEmailPetugas.setStyle(""); lblErrorEmailPetugas.setText("");
        lblErrorSertifikasi.setText("");
    }

    private void resetFormPetugas() {
        bersihkanErrorPetugas();
        tfIdPetugas.clear();
        tfNamaPetugas.clear();
        tfEmailPetugas.clear();
        chkSertifikasi.setSelected(false);
    }
}