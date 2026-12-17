package com.mycompany.smartriverwaykanan.model;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;

public class InspeksiLapangan {
    public static void prosesInspeksi(Petugas petugas, SensorLingkungan sensor) {
        prosesInspeksiGUI(petugas, sensor, LocalDate.now());
    }

    public static String prosesInspeksiGUI(Petugas petugas, SensorLingkungan sensor, LocalDate tanggalInspeksi) {
        StringBuilder struk = new StringBuilder();
        struk.append("Petugas   : ").append(petugas.getNama()).append(" (").append(petugas.getIdPetugas()).append(")\n");
        struk.append("Perangkat : ").append(sensor.getIdSensor()).append(" - Kec. ").append(sensor.getLokasiKecamatan()).append("\n");
        struk.append("Tanggal   : ").append(tanggalInspeksi).append("\n");
        struk.append("Status    : Berhasil dicatat di sistem monitoring.\n");

        if (sensor instanceof DapatDikalibrasi) {
            ((DapatDikalibrasi) sensor).lakukanKalibrasi();
            struk.append("Tindakan  : Kalibrasi sensor fisik telah dijalankan.\n");
        }
        if (sensor instanceof DapatKirimSinyal) {
            ((DapatKirimSinyal) sensor).kirimSinyalBahaya();
            struk.append("Sinyal    : Uji transmisi sinyal darurat ke posko aktif.");
        }

        try (FileWriter pipaTulis = new FileWriter("log_inspeksi.txt", true)) {
            String log = "[" + tanggalInspeksi + "] Petugas: " + petugas.getNama()
                       + " (" + petugas.getIdPetugas() + ") | Sensor: "
                       + sensor.getIdSensor() + " - Kec. " + sensor.getLokasiKecamatan() + "\n";
            pipaTulis.write(log);
        } catch (IOException e) {
            struk.append("\n[Peringatan Log] Gagal menulis log_inspeksi.txt: ").append(e.getMessage());
        }

        return struk.toString();
    }
}