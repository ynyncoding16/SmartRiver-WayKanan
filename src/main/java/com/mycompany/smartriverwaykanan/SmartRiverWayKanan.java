package com.mycompany.smartriverwaykanan;

import java.util.InputMismatchException;
import java.util.Scanner;

public class SmartRiverWayKanan {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        PusatMonitoring pusatWayKanan = new PusatMonitoring("Smart River Command Center Way Kanan");
        pusatWayKanan.aktifkanPusat();
        
        // DEMO DESERIALIZATION: Memuat data otomatis dari file .dat saat aplikasi mulai
        pusatWayKanan.muatDataDariFile();

        // Data awal otomatis diisi kalau file .dat belum ada (run pertama kali)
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

        boolean isRunning = true;

        while (isRunning) {
            System.out.println("\nMenu Utama:");
            System.out.println("1. Tambah Sensor");
            System.out.println("2. Lihat Daftar Sensor");
            System.out.println("3. Cari Sensor");
            System.out.println("4. Manajemen Petugas");
            System.out.println("5. Inspeksi Lapangan");
            System.out.println("6. Baca File Log Inspeksi (Demo File I/O Teks)");
            System.out.println("7. Simpan & Keluar (Demo Serialization)");
            System.out.print("Pilih Menu (1-7): ");

            try {
                int pilihan = scanner.nextInt();
                scanner.nextLine();

                switch (pilihan) {
                    case 1 -> {
                        System.out.println("\n-- Pilih Jenis Sensor --");
                        System.out.println("1. Sensor Ketinggian Air");
                        System.out.println("2. Sensor Curah Hujan");
                        System.out.println("3. CCTV Bantaran Sungai");
                        System.out.print("Pilihan (1/2/3): ");
                        int jenis = scanner.nextInt();
                        scanner.nextLine();

                        System.out.print("Masukkan ID Sensor: ");
                        String id = scanner.nextLine();
                        System.out.print("Masukkan Lokasi Kecamatan: ");
                        String lokasi = scanner.nextLine();
                        System.out.print("Masukkan Tahun Pasang: ");
                        int tahun = scanner.nextInt();
                        scanner.nextLine();

                        if (jenis == 1) {
                            System.out.print("Masukkan Ketinggian Air (cm): ");
                            int cm = scanner.nextInt();
                            scanner.nextLine();
                            pusatWayKanan.tambahSensor(new SensorKetinggianAir(id, lokasi, tahun, cm));
                        } else if (jenis == 2) {
                            System.out.print("Masukkan Curah Hujan (mm/jam): ");
                            int mm = scanner.nextInt();
                            scanner.nextLine();
                            pusatWayKanan.tambahSensor(new SensorCurahHujan(id, lokasi, tahun, mm));
                        } else if (jenis == 3) {
                            System.out.print("Masukkan Resolusi Kamera: ");
                            String res = scanner.nextLine();
                            pusatWayKanan.tambahSensor(new CCTVBantaranSungai(id, lokasi, tahun, res));
                        } else {
                            throw new Exception("Jenis sensor tidak valid!");
                        }
                    }
                    case 2 -> {
                        System.out.println("\n--- Daftar Sensor di Pusat Monitoring ---");
                        pusatWayKanan.lihatSemuaSensor();
                    }
                    case 3 -> {
                        System.out.println("\n-- Fitur Cari Sensor --");
                        System.out.print("Masukkan ID / Lokasi Sensor: ");
                        String kataKunci = scanner.nextLine();

                        try {
                            pusatWayKanan.cariSensor(kataKunci);
                        } catch (SensorTidakDitemukanException e) {
                            System.out.println("Peringatan: " + e.getMessage());
                        }
                    }
                    case 4 -> {
                        System.out.println("\n-- Kelola Petugas --");
                        System.out.println("1. Tambah Petugas");
                        System.out.println("2. Cari Petugas");
                        System.out.println("3. Lihat Semua");
                        System.out.print("Pilih: ");
                        int menuP = scanner.nextInt();
                        scanner.nextLine();

                        if (menuP == 1) {
                            System.out.print("Masukkan ID Petugas: ");
                            String idP = scanner.nextLine();
                            System.out.print("Masukkan Nama: ");
                            String namaP = scanner.nextLine();
                            pusatWayKanan.tambahPetugas(new Petugas(idP, namaP));
                        } else if (menuP == 2) {
                            System.out.print("ID Petugas yg dicari: ");
                            pusatWayKanan.cariPetugas(scanner.nextLine());
                        } else if (menuP == 3) {
                            pusatWayKanan.lihatSemuaPetugas();
                        }
                    }
                    case 5 -> {
                        System.out.println("\n-- Sistem Inspeksi Lapangan (Asosiasi) --");
                        System.out.print("Masukkan ID Petugas Bertugas (misal PTG-01): ");
                        String inputId = scanner.nextLine();

                        Petugas petugas = pusatWayKanan.getPetugas(inputId);

                        if (petugas == null) {
                            System.out.println("Gagal: Petugas belum terdaftar!");
                        } else if (pusatWayKanan.getJumlahSensor() == 0) {
                            System.out.println("Gagal: Belum ada sensor yang bisa diinspeksi.");
                        } else {
                            pusatWayKanan.lihatSemuaSensor();
                            System.out.print("Pilih Nomor Sensor yg ingin diinspeksi: ");
                            int noSensor = scanner.nextInt() - 1;
                            scanner.nextLine();

                            if (noSensor >= 0 && noSensor < pusatWayKanan.getJumlahSensor()) {
                                SensorLingkungan itemSensor = pusatWayKanan.getSensorInt(noSensor);
                                InspeksiLapangan.prosesInspeksi(petugas, itemSensor);
                            } else {
                                System.out.println("Nomor sensor tidak valid!");
                            }
                        }
                    }
                    case 6 -> {
                        // DEMO MEMBACA FILE TEKS
                        pusatWayKanan.bacaLogInspeksi();
                    }
                    case 7 -> {
                        System.out.println("Menyimpan sesi ke database internal...");
                        // DEMO SERIALIZATION: Membekukan seluruh data memori ke file sebelum keluar
                        pusatWayKanan.simpanDataKeFile();
                        System.out.println("Terima kasih telah menggunakan Smart River Command Center!");
                        isRunning = false;
                    }
                    default -> System.out.println("Pilihan tidak valid.");
                }
            } catch (InputMismatchException e) {
                System.out.println("\n[FATAL ERROR] Input tidak valid! Masukkan angka.");
                scanner.nextLine();
            } catch (Exception e) {
                System.out.println("\n[ERROR SISTEM] Terjadi kegagalan: " + e.getMessage());
            }
        }

        scanner.close();
    }
}