package com.mycompany.smartriverwaykanan.model;

import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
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

    public String getNamaPusat() { return this.namaPusat; }
    public void setNamaPusat(String namaPusat) { this.namaPusat = namaPusat; }
    public int getJumlahPetugas() { return this.dataPetugas.size(); }
    public int getJumlahSensor() { return this.daftarSensor.size(); }

    public boolean isIdPetugasTerdaftar(String idPetugas) {
        return dataPetugas.containsKey(idPetugas);
    }

    public boolean isIdSensorTerdaftar(String idSensor) {
        for (SensorLingkungan s : daftarSensor) {
            if (s.getIdSensor().equalsIgnoreCase(idSensor.trim())) {
                return true;
            }
        }
        return false;
    }

    public List<SensorLingkungan> getDaftarSensor() {
        return Collections.unmodifiableList(this.daftarSensor);
    }

    public ArrayList<Petugas> getDaftarPetugas() {
        return new ArrayList<>(this.dataPetugas.values());
    }

    public void hapusSensor(int index) {
        if (index < 0 || index >= daftarSensor.size()) {
            throw new IndexOutOfBoundsException("Indeks sensor tidak valid.");
        }
        daftarSensor.remove(index);
        SensorLingkungan.totalSensor = daftarSensor.size();
    }

    public SensorLingkungan cariSensorObjek(String idSensor) throws SensorTidakDitemukanException {
        for (SensorLingkungan s : daftarSensor) {
            if (s.getIdSensor().equalsIgnoreCase(idSensor.trim())) {
                return s;
            }
        }
        throw new SensorTidakDitemukanException(
                "Sensor dengan ID '" + idSensor + "' tidak terdaftar di sistem.");
    }

    public String bacaLogInspeksiTeks() {
        File fileLog = new File("log_inspeksi.txt");
        if (!fileLog.exists()) {
            return "Belum ada catatan inspeksi pada log_inspeksi.txt.";
        }
        StringBuilder sb = new StringBuilder();
        try (Scanner mesinBaca = new Scanner(fileLog)) {
            while (mesinBaca.hasNextLine()) {
                sb.append(mesinBaca.nextLine()).append("\n");
            }
        } catch (FileNotFoundException e) {
            return "Gagal membaca file log: " + e.getMessage();
        }
        return sb.toString();
    }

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

    public void bacaLogInspeksi() {
        System.out.println("\n--- Riwayat Log Inspeksi Lapangan ---");
        System.out.println(bacaLogInspeksiTeks());
    }

    public void tambahSensor(SensorLingkungan s) {
        daftarSensor.add(s);
        System.out.println("Sukses! Sensor ditambahkan. (Total Sensor: " + daftarSensor.size() + ")");
    }

    public void tambahPetugas(Petugas p) {
        dataPetugas.put(p.getIdPetugas(), p);
        System.out.println("Berhasil menambahkan petugas lapangan!");
    }

    public Petugas getPetugas(String idPetugas) { return dataPetugas.get(idPetugas); }
    public SensorLingkungan getSensorInt(int index) { return daftarSensor.get(index); }
}