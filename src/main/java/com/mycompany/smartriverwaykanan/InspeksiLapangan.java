package com.mycompany.smartriverwaykanan;

import java.io.FileWriter;
import java.io.IOException;

public class InspeksiLapangan {
    public static void prosesInspeksi(Petugas petugas, SensorLingkungan sensor) {
        System.out.println("\n===== STRUK INSPEKSI LAPANGAN =====");
        System.out.println("Petugas   : " + petugas.getNama() + " (" + petugas.getIdPetugas() + ")");
        System.out.println("Perangkat : " + sensor.getIdSensor() + " - Kec. " + sensor.getLokasiKecamatan());
        System.out.println("Status    : Berhasil dicatat di sistem monitoring.");

        sensor.cekStatus();

        if (sensor instanceof DapatDikalibrasi) {
            ((DapatDikalibrasi) sensor).lakukanKalibrasi();
        }
        if (sensor instanceof DapatKirimSinyal) {
            ((DapatKirimSinyal) sensor).kirimSinyalBahaya();
        }
        System.out.println("===================================");

        // FILE I/O (WRITE): Mencatat riwayat inspeksi ke file teks log_inspeksi.txt
        try (FileWriter pipaTulis = new FileWriter("log_inspeksi.txt", true)) {
            String log = "Petugas: " + petugas.getNama() + " (" + petugas.getIdPetugas() + ") | Sensor: " 
                       + sensor.getIdSensor() + " - Kec. " + sensor.getLokasiKecamatan() + "\n";
            pipaTulis.write(log);
        } catch (IOException e) {
            System.out.println("Peringatan: Gagal menulis log inspeksi ke file. " + e.getMessage());
        }
    }
}