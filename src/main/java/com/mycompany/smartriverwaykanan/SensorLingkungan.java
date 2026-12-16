package com.mycompany.smartriverwaykanan;

import java.io.Serializable;

public abstract class SensorLingkungan implements Serializable {
    private static final long serialVersionUID = 1L;
    private String idSensor;
    private String lokasiKecamatan;
    private int tahunPasang;

    public static int totalSensor = 0;

    public SensorLingkungan(String idSensor, String lokasiKecamatan, int tahunPasang) throws Exception {
        if (idSensor == null || idSensor.trim().isEmpty() || lokasiKecamatan == null || lokasiKecamatan.trim().isEmpty()) {
            throw new Exception("ID Sensor dan Lokasi Kecamatan tidak boleh kosong!");
        }
        if (tahunPasang <= 2000) {
            throw new Exception("Tahun pasang tidak valid (harus lebih dari tahun 2000)!");
        }
        this.idSensor = idSensor;
        this.lokasiKecamatan = lokasiKecamatan;
        this.tahunPasang = tahunPasang;
        totalSensor++;
    }

    public String getIdSensor() { return this.idSensor; }
    public String getLokasiKecamatan() { return this.lokasiKecamatan; }
    public int getTahunPasang() { return this.tahunPasang; }

    public void setTahunPasang(int tahunPasang) throws Exception {
        if (tahunPasang > 2000) {
            this.tahunPasang = tahunPasang;
        } else {
            throw new Exception("Tahun pasang tidak valid!");
        }
    }

    public String getInfoTeks() {
        return String.format("ID: %s | Lokasi: %s | Thn: %d",
                this.idSensor, this.lokasiKecamatan, this.tahunPasang);
    }

    public void tampilkanInfo() {
        System.out.printf("ID: %-8s | Lokasi: %-16s | Thn: %d", 
                this.idSensor, this.lokasiKecamatan, this.tahunPasang);
    }

    public void cekStatus() {
        System.out.println("-> Status: Sensor memantau kondisi lingkungan umum.");
    }

    public abstract void hitungRisikoBahaya();
}