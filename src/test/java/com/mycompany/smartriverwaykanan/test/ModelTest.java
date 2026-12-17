package com.mycompany.smartriverwaykanan.test;

import com.mycompany.smartriverwaykanan.model.*;
import java.io.File;
import java.time.LocalDate;
import java.util.List;

public class ModelTest {
    public static void main(String[] args) {
        System.out.println("=== MENJALANKAN UNIT & INTEGRATION TEST SMART RIVER WAY KANAN ===");

        // TC-01 (Positive): Pembuatan objek SensorKetinggianAir valid
        try {
            SensorKetinggianAir sensor = new SensorKetinggianAir("S-101", "Banjit", 2026, 150);
            assert "S-101".equals(sensor.getIdSensor()) : "ID sensor tidak sesuai";
            System.out.println("[PASS] TC-01: Pembuatan objek SensorKetinggianAir valid.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-01: " + e.getMessage());
        }

        // TC-02 (Negative): Menolak tahun pasang di luar rentang valid
        try {
            new SensorKetinggianAir("S-102", "Kasui", 1990, 120);
            System.out.println("[FAIL] TC-02: Seharusnya melempar Exception.");
        } catch (Exception e) {
            System.out.println("[PASS] TC-02: Tahun pasang tidak valid berhasil ditolak -> " + e.getMessage());
        }

        // TC-03 (Negative): Menolak ID Petugas tidak sesuai format
        try {
            new Petugas("X99", "Jeno", "jeno@waykanan.go.id");
            System.out.println("[FAIL] TC-03: Seharusnya menolak format ID petugas salah.");
        } catch (Exception e) {
            System.out.println("[PASS] TC-03: Validasi format ID Petugas tepat -> " + e.getMessage());
        }

        // TC-04 (Negative & Encapsulation): Daftar sensor read-only
        try {
            PusatMonitoring model = new PusatMonitoring("Uji Enkapsulasi");
            model.tambahSensor(new SensorCurahHujan("S-103", "Bahuga", 2025, 45));
            List<SensorLingkungan> readOnly = model.getDaftarSensor();
            readOnly.clear();
            System.out.println("[FAIL] TC-04: Seharusnya melempar UnsupportedOperationException.");
        } catch (UnsupportedOperationException e) {
            System.out.println("[PASS] TC-04: Enkapsulasi unmodifiableList berhasil terjaga.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-04: " + e.getMessage());
        }

        // TC-05 (Integration): Uji simpan ke file (.dat) dan muat kembali
        try {
            PusatMonitoring modelSimpan = new PusatMonitoring("Uji I/O");
            modelSimpan.tambahSensor(new SensorKetinggianAir("S-999", "Blambangan Umpu", 2026, 180));
            modelSimpan.simpanDataKeFile();

            PusatMonitoring modelMuat = new PusatMonitoring("Uji I/O");
            modelMuat.muatDataDariFile();
            SensorLingkungan ditemukan = modelMuat.cariSensorObjek("S-999");
            assert ditemukan != null : "Sensor S-999 gagal dimuat dari file";
            System.out.println("[PASS] TC-05: Integrasi File I/O (Simpan & Muat) berhasil.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-05: " + e.getMessage());
        }
    }
}