package com.mycompany.smartriverwaykanan;

import com.mycompany.smartriverwaykanan.model.SensorKetinggianAir;
import com.mycompany.smartriverwaykanan.model.Petugas;
import com.mycompany.smartriverwaykanan.model.PusatMonitoring;
import com.mycompany.smartriverwaykanan.model.SensorCurahHujan;
import com.mycompany.smartriverwaykanan.model.CCTVBantaranSungai;
import com.mycompany.smartriverwaykanan.view.DialogHelper;
import com.mycompany.smartriverwaykanan.controller.DashboardController;
import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.*;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class SmartRiverWayKanan extends Application {

    private PusatMonitoring pusatWayKanan;
    private Stage primaryStage;
    private Scene sceneLogin;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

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
            pusatWayKanan.tambahPetugas(new Petugas("PTG-01", "Andi Saputra", "andi@waykanan.go.id"));
            pusatWayKanan.tambahPetugas(new Petugas("PTG-02", "Rina Marlina", "rina@waykanan.go.id"));
            pusatWayKanan.tambahPetugas(new Petugas("PTG-03", "Budi Santoso", "budi@waykanan.go.id"));
        }

        sceneLogin = buatSceneLogin();

        primaryStage.setTitle("Smart River Way Kanan - Login Petugas");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(430);
        primaryStage.setMinHeight(330);
        primaryStage.centerOnScreen();

        // WindowEvent + event.consume() untuk konfirmasi sebelum menutup aplikasi
        primaryStage.setOnCloseRequest(event -> {
            boolean tutup = DialogHelper.tampilkanKonfirmasi(
                    "Konfirmasi Keluar", "Tutup Aplikasi Smart River Way Kanan",
                    "Simpan seluruh perubahan data ke Harddisk dan tutup aplikasi?");
            if (tutup) {
                pusatWayKanan.simpanDataKeFile();
                System.out.println("Aplikasi ditutup. Data otomatis tersimpan.");
            } else {
                event.consume(); // Membatalkan penutupan jendela
            }
        });

        primaryStage.show();
    }

    // =========================================================================
    // SCENE 1: HALAMAN LOGIN (JAVA PROGRAMMATIC)
    // =========================================================================
    private Scene buatSceneLogin() {
        VBox rootLogin = new VBox(14);
        rootLogin.setPadding(new Insets(25));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #f0f7f4;");

        Label lblJudul = new Label("SMART RIVER WAY KANAN");
        lblJudul.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #1b4332;");

        Label lblSub = new Label("Sistem Monitoring DAS & Mitigasi Banjir");
        lblSub.setStyle("-fx-font-size: 12px; -fx-text-fill: #2d6a4f;");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setAlignment(Pos.CENTER);

        TextField tfUsername = new TextField();
        tfUsername.setPromptText("Masukkan username (admin)");
        tfUsername.setPrefWidth(220);

        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Masukkan password (waykanan123)");

        grid.add(new Label("Username:"), 0, 0);
        grid.add(tfUsername, 1, 0);
        grid.add(new Label("Password:"), 0, 1);
        grid.add(pfPassword, 1, 1);

        Label lblPesanLogin = new Label("");
        lblPesanLogin.setStyle("-fx-text-fill: #dc2626; -fx-font-size: 11px;");

        Button btnMasuk = new Button("Masuk Dashboard");
        btnMasuk.setId("btnMasuk");
        btnMasuk.setStyle("-fx-background-color: #2d6a4f; -fx-text-fill: white; -fx-font-weight: bold;");

        Button btnReset = new Button("Reset");
        btnReset.setId("btnReset");
        btnReset.setStyle("-fx-background-color: #d8e2dc; -fx-text-fill: #1b4332;");

        HBox boxTombol = new HBox(10, btnMasuk, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        // Logika proses login dengan validasi input
        Runnable prosesLogin = () -> {
            String user = tfUsername.getText().trim();
            String pass = pfPassword.getText().trim();

            if (user.isEmpty() || pass.isEmpty()) {
                lblPesanLogin.setText("Username dan Password wajib diisi!");
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Login Gagal",
                        "Kolom Kosong", "Silakan isi Username dan Password terlebih dahulu.");
                return;
            }

            if (user.equalsIgnoreCase("admin") && pass.equals("waykanan123")) {
                lblPesanLogin.setText("");
                tfUsername.clear();
                pfPassword.clear();
                bukaDashboardFXML(user.toUpperCase());
            } else {
                lblPesanLogin.setText("Username atau Password salah! (Gunakan: admin / waykanan123)");
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Autentikasi Ditolak",
                        "Kredensial Tidak Valid", "Username atau password yang Anda masukkan salah.");
            }
        };

        // ActionEvent memanfaatkan event.getSource()
        btnMasuk.setOnAction(event -> {
            Button sumber = (Button) event.getSource();
            if ("btnMasuk".equals(sumber.getId())) {
                prosesLogin.run();
            }
        });

        btnReset.setOnAction(event -> {
            tfUsername.clear();
            pfPassword.clear();
            lblPesanLogin.setText("");
        });

        // KeyEvent ENTER pada PasswordField & TextField
        pfPassword.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                prosesLogin.run();
            }
        });

        rootLogin.getChildren().addAll(lblJudul, lblSub, grid, lblPesanLogin, boxTombol);
        return new Scene(rootLogin, 430, 330);
    }

    // =========================================================================
    // SCENE 2: MEMUAT DASHBOARD FXML DENGAN ERROR HANDLING
    // =========================================================================
    private void bukaDashboardFXML(String namaOperator) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/mycompany/smartriverwaykanan/DashboardView.fxml")
            );
            Parent rootDashboard = loader.load();

            DashboardController controller = loader.getController();
            controller.initData(pusatWayKanan, namaOperator, this::kembaliKeLogin);

            Scene sceneDashboard = new Scene(rootDashboard);

            // Shortcut Keyboard Ctrl+S untuk menyimpan data kapan saja
            sceneDashboard.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
                if (event.isControlDown() && event.getCode() == KeyCode.S) {
                    controller.handleSimpanData();
                    event.consume();
                }
            });

            primaryStage.setResizable(true);
            primaryStage.setTitle("Smart River Way Kanan - Dashboard Monitoring (FXML)");
            primaryStage.setScene(sceneDashboard);
            primaryStage.centerOnScreen();

        } catch (IOException e) {
            e.printStackTrace();
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Error Pemuatan FXML",
                    "Gagal Membuka DashboardView.fxml",
                    "Pastikan file DashboardView.fxml berada di src/main/resources/com/mycompany/smartriverwaykanan/\nDetail: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Sistem",
                    "Terjadi Error Saat Inisialisasi Dashboard", e.getMessage());
        }
    }

    private void kembaliKeLogin() {
        primaryStage.setResizable(false);
        primaryStage.setTitle("Smart River Way Kanan - Login Petugas");
        primaryStage.setScene(sceneLogin);
        primaryStage.centerOnScreen();
    }

    public static void main(String[] args) {
        launch(args);
    }
}