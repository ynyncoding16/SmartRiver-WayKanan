package com.mycompany.smartriverwaykanan;

import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class SmartRiverWayKanan extends Application {

    private PusatMonitoring pusatWayKanan;

    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    private Label lblPetugasAktif;
    private Label lblStatistik;
    private Label lblStatusBar;
    private TextArea taDaftarSensor;
    private TextField tfCari;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        // Inisialisasi model & muat data biner (Deserialization)
        pusatWayKanan = new PusatMonitoring("Smart River Way Kanan");
        pusatWayKanan.aktifkanPusat();
        pusatWayKanan.muatDataDariFile();

        if (pusatWayKanan.getJumlahSensor() == 0) {
            try {
                pusatWayKanan.tambahSensor(new SensorKetinggianAir("S-001", "Blambangan Umpu", 2024, 230));
                pusatWayKanan.tambahSensor(new SensorCurahHujan("S-002", "Kasui", 2025, 65));
                pusatWayKanan.tambahSensor(new CCTVBantaranSungai("C-001", "Baradatu", 2024, "4K Ultra HD"));
                pusatWayKanan.tambahSensor(new SensorKetinggianAir("S-003", "Bahuga", 2026, 120));
            } catch (Exception e) {
                System.out.println("Gagal memuat sensor awal: " + e.getMessage());
            }
            pusatWayKanan.tambahPetugas(new Petugas("PTG-01", "Andi Saputra"));
            pusatWayKanan.tambahPetugas(new Petugas("PTG-02", "Rina Marlina"));
            pusatWayKanan.tambahPetugas(new Petugas("PTG-03", "Budi Santoso"));
        }

        // Bangun 2 Scene berbeda
        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboard();

        // Pengaturan Stage (Window)
        primaryStage.setTitle("Smart River Way Kanan - Login Petugas");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(430);
        primaryStage.setMinHeight(330);
        primaryStage.centerOnScreen();

        // Auto-save (Serialization) saat tombol [X] jendela ditekan
        primaryStage.setOnCloseRequest(event -> {
            pusatWayKanan.simpanDataKeFile();
            System.out.println("Aplikasi ditutup. Data otomatis tersimpan.");
        });

        primaryStage.show();
    }

    // =========================================================================
    // SCENE 1: HALAMAN LOGIN (VBox, GridPane, dan HBox)
    // =========================================================================
    private Scene buatSceneLogin() {
        VBox rootLogin = new VBox(15);
        rootLogin.setPadding(new Insets(25));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #f0f7f4;");

        Label lblJudul = new Label("SMART RIVER WAY KANAN");
        lblJudul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1b4332;");
        Label lblSubjudul = new Label("Login Command Center (admin / 1234)");
        lblSubjudul.setStyle("-fx-font-size: 12px; -fx-text-fill: #52796f;");

        GridPane gridForm = new GridPane();
        gridForm.setHgap(10);
        gridForm.setVgap(10);
        gridForm.setAlignment(Pos.CENTER);

        Label lblUser = new Label("Username:");
        TextField tfUsername = new TextField();
        tfUsername.setPromptText("Masukkan username...");
        tfUsername.setPrefWidth(210);

        Label lblPass = new Label("Password:");
        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Masukkan password...");
        pfPassword.setPrefWidth(210);

        gridForm.add(lblUser, 0, 0);
        gridForm.add(tfUsername, 1, 0);
        gridForm.add(lblPass, 0, 1);
        gridForm.add(pfPassword, 1, 1);

        Label lblInfoLogin = new Label("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
        lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #555555;");

        Button btnLogin = new Button("Masuk");
        btnLogin.setStyle("-fx-background-color: #2d6a4f; -fx-text-fill: white; -fx-font-weight: bold;");
        btnLogin.setPrefWidth(100);

        Button btnReset = new Button("Reset");
        btnReset.setStyle("-fx-background-color: #d8e2dc; -fx-text-fill: #1b4332;");
        btnReset.setPrefWidth(100);

        HBox boxTombol = new HBox(10, btnLogin, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        rootLogin.getChildren().addAll(lblJudul, lblSubjudul, gridForm, boxTombol, lblInfoLogin);
        Scene scene = new Scene(rootLogin, 430, 310);

        Runnable aksiLogin = () -> {
            String user = tfUsername.getText().trim();
            String pass = pfPassword.getText();

            if (user.equalsIgnoreCase("admin") && pass.equals("1234")) {
                lblPetugasAktif.setText("Operator: " + user);
                perbaruiTampilanSensor();
                lblStatusBar.setText("Berhasil login sebagai " + user + ".");

                // Pindah ke Scene Dashboard pada Stage yang sama
                primaryStage.setTitle("Smart River Command Center Way Kanan - Dashboard");
                primaryStage.setScene(sceneDashboard);
                primaryStage.setResizable(true);
                primaryStage.setMinWidth(880);
                primaryStage.setMinHeight(580);
                primaryStage.centerOnScreen();

                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #555555;");
            } else {
                lblInfoLogin.setText("Login gagal! Gunakan username 'admin' dan password '1234'.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #dc2626;");
            }
        };

        // 1. ActionEvent
        btnLogin.setOnAction(event -> aksiLogin.run());
        pfPassword.setOnAction(event -> aksiLogin.run());
        btnReset.setOnAction(event -> {
            tfUsername.clear();
            pfPassword.clear();
            lblInfoLogin.setText("Form login telah dibersihkan.");
            lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #555555;");
        });

        // 2. MouseEvent (Hover)
        btnLogin.setOnMouseEntered(event ->
                btnLogin.setStyle("-fx-background-color: #1b4332; -fx-text-fill: white; -fx-font-weight: bold;"));
        btnLogin.setOnMouseExited(event ->
                btnLogin.setStyle("-fx-background-color: #2d6a4f; -fx-text-fill: white; -fx-font-weight: bold;"));

        // 3. KeyEvent (ESC)
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Shortcut [ESC] ditekan: Form direset.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #0284c7;");
            }
        });

        return scene;
    }

    // =========================================================================
    // SCENE 2: DASHBOARD UTAMA (BorderPane, HBox, VBox, GridPane)
    // =========================================================================
    private Scene buatSceneDashboard() {
        BorderPane rootDashboard = new BorderPane();

        // --- ZONA TOP: Navbar (HBox) ---
        HBox navbar = new HBox(15);
        navbar.setPadding(new Insets(12, 20, 12, 20));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setStyle("-fx-background-color: #1b4332;");

        Label lblAppTitle = new Label("SMART RIVER COMMAND CENTER - WAY KANAN");
        lblAppTitle.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        lblPetugasAktif = new Label("Operator: -");
        lblPetugasAktif.setStyle("-fx-text-fill: #d8f3dc; -fx-font-size: 13px;");

        Button btnLogout = new Button("Logout");
        btnLogout.setStyle("-fx-background-color: #dc2626; -fx-text-fill: white; -fx-font-weight: bold;");

        navbar.getChildren().addAll(lblAppTitle, spacer, lblPetugasAktif, btnLogout);
        rootDashboard.setTop(navbar);

        // --- ZONA LEFT: Sidebar Kontrol (VBox) ---
        VBox sidebar = new VBox(12);
        sidebar.setPadding(new Insets(15));
        sidebar.setPrefWidth(220);
        sidebar.setStyle("-fx-background-color: #e9f5db; -fx-border-color: #b7e4c7; -fx-border-width: 0 1 0 0;");

        Label lblMenu = new Label("PANEL KONTROL");
        lblMenu.setStyle("-fx-font-weight: bold; -fx-text-fill: #1b4332;");

        lblStatistik = new Label();
        lblStatistik.setStyle("-fx-font-size: 12px; -fx-text-fill: #2d6a4f;");

        Button btnSimpanFile = new Button("Simpan Data (.dat)");
        btnSimpanFile.setMaxWidth(Double.MAX_VALUE);

        Button btnRefresh = new Button("Muat Ulang Daftar");
        btnRefresh.setMaxWidth(Double.MAX_VALUE);

        Label lblHintMouse = new Label("Tip: Klik ganda area daftar sensor untuk refresh cepat.");
        lblHintMouse.setWrapText(true);
        lblHintMouse.setStyle("-fx-font-size: 11px; -fx-text-fill: #52796f;");

        sidebar.getChildren().addAll(lblMenu, lblStatistik, btnSimpanFile, btnRefresh, lblHintMouse);
        rootDashboard.setLeft(sidebar);

        // --- ZONA CENTER: Form Tambah Sensor + Live Search + Daftar Sensor ---
        VBox kontenUtama = new VBox(12);
        kontenUtama.setPadding(new Insets(15));

        Label lblFormHeader = new Label("Tambah Perangkat Sensor Baru");
        lblFormHeader.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1b4332;");

        GridPane gridSensor = new GridPane();
        gridSensor.setHgap(10);
        gridSensor.setVgap(8);

        ComboBox<String> cbJenis = new ComboBox<>();
        cbJenis.getItems().addAll("Sensor Ketinggian Air", "Sensor Curah Hujan", "CCTV Bantaran Sungai");
        cbJenis.setValue("Sensor Ketinggian Air");
        cbJenis.setPrefWidth(220);

        TextField tfIdSensor = new TextField();
        tfIdSensor.setPromptText("Contoh: S-004");
        tfIdSensor.setPrefWidth(220);

        TextField tfLokasi = new TextField();
        tfLokasi.setPromptText("Contoh: Banjit");

        TextField tfTahun = new TextField();
        tfTahun.setPromptText("Contoh: 2026");

        Label lblKhusus = new Label("Ketinggian Air (cm):");
        TextField tfKhusus = new TextField();
        tfKhusus.setPromptText("Contoh: 185");

        Button btnTambah = new Button("Tambah Sensor");
        btnTambah.setStyle("-fx-background-color: #2d6a4f; -fx-text-fill: white; -fx-font-weight: bold;");

        gridSensor.add(new Label("Jenis Sensor:"), 0, 0);
        gridSensor.add(cbJenis, 1, 0);
        gridSensor.add(new Label("ID Sensor:"), 0, 1);
        gridSensor.add(tfIdSensor, 1, 1);
        gridSensor.add(new Label("Lokasi Kecamatan:"), 0, 2);
        gridSensor.add(tfLokasi, 1, 2);
        gridSensor.add(new Label("Tahun Pasang:"), 0, 3);
        gridSensor.add(tfTahun, 1, 3);
        gridSensor.add(lblKhusus, 0, 4);
        gridSensor.add(tfKhusus, 1, 4);
        gridSensor.add(btnTambah, 1, 5);

        HBox barCari = new HBox(10);
        barCari.setAlignment(Pos.CENTER_LEFT);
        tfCari = new TextField();
        tfCari.setPromptText("Ketik ID atau Kecamatan untuk Live Search...");
        HBox.setHgrow(tfCari, Priority.ALWAYS);
        barCari.getChildren().addAll(new Label("Cari Sensor:"), tfCari);

        taDaftarSensor = new TextArea();
        taDaftarSensor.setEditable(false);
        taDaftarSensor.setPrefRowCount(8);
        taDaftarSensor.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 12px;");
        VBox.setVgrow(taDaftarSensor, Priority.ALWAYS);

        kontenUtama.getChildren().addAll(lblFormHeader, gridSensor, barCari, taDaftarSensor);
        rootDashboard.setCenter(kontenUtama);

        // --- ZONA BOTTOM: Status Bar (HBox) ---
        HBox statusBar = new HBox();
        statusBar.setPadding(new Insets(8, 15, 8, 15));
        statusBar.setStyle("-fx-background-color: #f0f7f4; -fx-border-color: #b7e4c7; -fx-border-width: 1 0 0 0;");
        lblStatusBar = new Label("Siap digunakan.");
        lblStatusBar.setStyle("-fx-font-size: 12px; -fx-text-fill: #1b4332;");
        statusBar.getChildren().add(lblStatusBar);
        rootDashboard.setBottom(statusBar);

        // 1. ActionEvent: Ubah label atribut khusus sesuai jenis sensor
        cbJenis.setOnAction(event -> {
            String jenis = cbJenis.getValue();
            if ("Sensor Ketinggian Air".equals(jenis)) {
                lblKhusus.setText("Ketinggian Air (cm):");
                tfKhusus.setPromptText("Contoh: 185");
            } else if ("Sensor Curah Hujan".equals(jenis)) {
                lblKhusus.setText("Curah Hujan (mm/jam):");
                tfKhusus.setPromptText("Contoh: 75");
            } else {
                lblKhusus.setText("Resolusi Kamera:");
                tfKhusus.setPromptText("Contoh: 1080p Full HD");
            }
        });

        // 2. ActionEvent: Tambah sensor baru ke PusatMonitoring
        btnTambah.setOnAction(event -> {
            try {
                String jenis = cbJenis.getValue();
                String id = tfIdSensor.getText().trim();
                String lokasi = tfLokasi.getText().trim();
                int tahun = Integer.parseInt(tfTahun.getText().trim());

                if (id.isEmpty() || lokasi.isEmpty() || tfKhusus.getText().trim().isEmpty()) {
                    lblStatusBar.setText("Gagal: Semua kolom wajib diisi!");
                    return;
                }

                if ("Sensor Ketinggian Air".equals(jenis)) {
                    int cm = Integer.parseInt(tfKhusus.getText().trim());
                    pusatWayKanan.tambahSensor(new SensorKetinggianAir(id, lokasi, tahun, cm));
                } else if ("Sensor Curah Hujan".equals(jenis)) {
                    int mm = Integer.parseInt(tfKhusus.getText().trim());
                    pusatWayKanan.tambahSensor(new SensorCurahHujan(id, lokasi, tahun, mm));
                } else {
                    String resolusi = tfKhusus.getText().trim();
                    pusatWayKanan.tambahSensor(new CCTVBantaranSungai(id, lokasi, tahun, resolusi));
                }

                tfIdSensor.clear();
                tfLokasi.clear();
                tfTahun.clear();
                tfKhusus.clear();
                perbaruiTampilanSensor();
                lblStatusBar.setText("Sukses: Sensor \"" + id + "\" berhasil ditambahkan.");
            } catch (NumberFormatException e) {
                lblStatusBar.setText("Error: Tahun pasang / ketinggian air / curah hujan harus berupa angka!");
            } catch (Exception e) {
                lblStatusBar.setText("Error: " + e.getMessage());
            }
        });

        // 3. ActionEvent: Simpan data (.dat) & Refresh
        btnSimpanFile.setOnAction(event -> {
            pusatWayKanan.simpanDataKeFile();
            lblStatusBar.setText("Data sensor & petugas berhasil disimpan ke data_smartriver.dat.");
        });

        btnRefresh.setOnAction(event -> {
            tfCari.clear();
            perbaruiTampilanSensor();
            lblStatusBar.setText("Daftar sensor berhasil dimuat ulang.");
        });

        // 4. ActionEvent: Logout -> Kembali ke Scene Login
        btnLogout.setOnAction(event -> {
            pusatWayKanan.simpanDataKeFile();
            primaryStage.setTitle("Smart River Way Kanan - Login Petugas");
            primaryStage.setScene(sceneLogin);
            primaryStage.setResizable(false);
            primaryStage.setMinWidth(430);
            primaryStage.setMinHeight(330);
            primaryStage.setWidth(430);
            primaryStage.setHeight(330);
            primaryStage.centerOnScreen();
        });

        // 5. KeyEvent: Live Search
        tfCari.setOnKeyReleased(event -> {
            String kataKunci = tfCari.getText();
            taDaftarSensor.setText(pusatWayKanan.cariSensorLiveTeks(kataKunci));
            lblStatusBar.setText("Filter pencarian aktif: \"" + kataKunci + "\"");
        });

        // 6. MouseEvent: Hover & Double-Click
        btnTambah.setOnMouseEntered(event -> {
            btnTambah.setStyle("-fx-background-color: #1b4332; -fx-text-fill: white; -fx-font-weight: bold;");
            lblStatusBar.setText("Klik untuk menambahkan perangkat sensor baru.");
        });
        btnTambah.setOnMouseExited(event ->
                btnTambah.setStyle("-fx-background-color: #2d6a4f; -fx-text-fill: white; -fx-font-weight: bold;"));

        taDaftarSensor.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                tfCari.clear();
                perbaruiTampilanSensor();
                lblStatusBar.setText("Double-click terdeteksi: Daftar sensor disegarkan.");
            }
        });

        return new Scene(rootDashboard, 880, 580);
    }

    private void perbaruiTampilanSensor() {
        taDaftarSensor.setText(pusatWayKanan.getSemuaSensorTeks());
        lblStatistik.setText(
                "Sistem: " + pusatWayKanan.getNamaPusat() + "\n"
              + "Total Sensor : " + pusatWayKanan.getJumlahSensor() + "\n"
              + "Total Petugas: " + pusatWayKanan.getJumlahPetugas()
        );
    }

    public static void main(String[] args) {
        launch(args);
    }
}