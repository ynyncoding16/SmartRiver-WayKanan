package com.mycompany.smartriverwaykanan;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

public class PusatMonitoring {
    private String namaPusat;
    
    // COMPOSITION
    private RuangKontrol ruangKontrolUtama;
    
    // AGGREGATION
    private ArrayList<SensorLingkungan> daftarSensor;
    private HashMap<String, Petugas> dataPetugas;

    public PusatMonitoring(String namaPusat) {
        this.namaPusat = namaPusat;
        this.ruangKontrolUtama = new RuangKontrol("Ruang Kontrol Utama Way Kanan", 12);
        this.daftarSensor = new ArrayList<>();
        this.dataPetugas = new HashMap<>();
    }

    public void aktifkanPusat() {
        System.out.println("\n*** Menginisialisasi sistem " + this.namaPusat + " ***");
        ruangKontrolUtama.bukaRuangan();
    }

    // --- HELPER GUI JAVAFX ---
    public String getNamaPusat() {
        return this.namaPusat;
    }

    public int getJumlahPetugas() {
        return this.dataPetugas.size();
    }

    public String getSemuaSensorTeks() {
        if (daftarSensor.isEmpty()) {
            return "Belum ada data sensor yang tersimpan di sistem.";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < daftarSensor.size(); i++) {
            sb.append(i + 1).append(". ")
              .append(daftarSensor.get(i).getInfoTeks())
              .append("\n");
        }
        return sb.toString();
    }

    public String cariSensorLiveTeks(String kataKunci) {
        if (kataKunci == null || kataKunci.trim().isEmpty()) {
            return getSemuaSensorTeks();
        }
        StringBuilder sb = new StringBuilder();
        int nomor = 1;
        String key = kataKunci.trim().toLowerCase();
        for (SensorLingkungan s : daftarSensor) {
            if (s.getIdSensor().toLowerCase().contains(key) ||
                s.getLokasiKecamatan().toLowerCase().contains(key)) {
                sb.append(nomor++).append(". ")
                  .append(s.getInfoTeks())
                  .append("\n");
            }
        }
        if (sb.length() == 0) {
            return "Tidak ada sensor yang cocok dengan kata kunci: \"" + kataKunci + "\"";
        }
        return sb.toString();
    }

    // --- FITUR SERIALIZATION ---
    public void simpanDataKeFile() {
        try {
            FileOutputStream fileKeluar = new FileOutputStream("data_smartriver.dat");
            ObjectOutputStream mesinPembeku = new ObjectOutputStream(fileKeluar);

            mesinPembeku.writeObject(this.daftarSensor);
            mesinPembeku.writeObject(this.dataPetugas);

            mesinPembeku.close();
            System.out.println("-> [SYSTEM LOG] Seluruh data berhasil disimpan (Serialization) ke dalam Harddisk!");
        } catch (Exception e) {
            System.out.println("-> [SYSTEM ERROR] Gagal menyimpan data: " + e.getMessage());
        }
    }

    // --- FITUR DESERIALIZATION ---
    @SuppressWarnings("unchecked")
    public void muatDataDariFile() {
        try {
            File cekFile = new File("data_smartriver.dat");
            if (!cekFile.exists()) return;

            FileInputStream fileMasuk = new FileInputStream(cekFile);
            ObjectInputStream mesinPembangkit = new ObjectInputStream(fileMasuk);

            this.daftarSensor = (ArrayList<SensorLingkungan>) mesinPembangkit.readObject();
            this.dataPetugas = (HashMap<String, Petugas>) mesinPembangkit.readObject();

            SensorLingkungan.totalSensor = this.daftarSensor.size();

            mesinPembangkit.close();
            System.out.println("-> [SYSTEM LOG] Data sistem berhasil dimuat ulang (Deserialization) dari penyimpanan.");
        } catch (Exception e) {
            System.out.println("-> [SYSTEM ERROR] Gagal memuat data: " + e.getMessage());
        }
    }

    // --- FITUR MEMBACA FILE TEKS (READ) ---
    public void bacaLogInspeksi() {
        System.out.println("\n--- Riwayat Log Inspeksi Lapangan ---");
        try {
            File fileLog = new File("log_inspeksi.txt");
            if (!fileLog.exists()) {
                System.out.println("Belum ada log inspeksi lapangan.");
                return;
            }
            Scanner mesinBaca = new Scanner(fileLog);
            while (mesinBaca.hasNextLine()) {
                System.out.println(mesinBaca.nextLine());
            }
            mesinBaca.close();
        } catch (FileNotFoundException e) {
            System.out.println("Gagal membuka file log.");
        }
    }

    public void tambahSensor(SensorLingkungan s) {
        daftarSensor.add(s);
        System.out.println("Sukses! Sensor ditambahkan. (Total Sensor: " + daftarSensor.size() + ")");
    }

    public void tambahPetugas(Petugas p) {
        dataPetugas.put(p.getIdPetugas(), p);
        System.out.println("Berhasil menambahkan petugas lapangan!");
    }

    public void lihatSemuaSensor() {
        if (daftarSensor.isEmpty()) {
            System.out.println("Belum ada data sensor yang tersimpan.");
            return;
        }
        for (int i = 0; i < daftarSensor.size(); i++) {
            System.out.print((i + 1) + ". ");
            daftarSensor.get(i).tampilkanInfo();
            daftarSensor.get(i).cekStatus();
            daftarSensor.get(i).hitungRisikoBahaya();
            System.out.println();
        }
    }

    public void cariSensor(String kataKunci) throws SensorTidakDitemukanException {
        System.out.println("Mencari Sensor dengan ID / Lokasi: " + kataKunci);
        boolean ditemukan = false;
        for (SensorLingkungan s : daftarSensor) {
            if (s.getIdSensor().equalsIgnoreCase(kataKunci) || 
                s.getLokasiKecamatan().toLowerCase().contains(kataKunci.toLowerCase())) {
                s.tampilkanInfo();
                s.cekStatus();
                ditemukan = true;
            }
        }
        if (!ditemukan) {
            throw new SensorTidakDitemukanException("Gagal: Sensor dengan kata kunci '" + kataKunci + "' tidak terdaftar.");
        }
    }

    public void cariPetugas(String idPetugas) {
        if (dataPetugas.containsKey(idPetugas)) {
            System.out.println("Ditemukan! Nama: " + dataPetugas.get(idPetugas).getNama());
        } else {
            System.out.println("Petugas dengan ID tersebut tidak terdaftar.");
        }
    }

    public void lihatSemuaPetugas() {
        System.out.println("Total Petugas Terdaftar: " + dataPetugas.size());
        for (Petugas p : dataPetugas.values()) {
            System.out.println("- ID: " + p.getIdPetugas() + " | Nama: " + p.getNama());
        }
    }

    public Petugas getPetugas(String idPetugas) { return dataPetugas.get(idPetugas); }
    public SensorLingkungan getSensorInt(int index) { return daftarSensor.get(index); }
    public int getJumlahSensor() { return daftarSensor.size(); }
}