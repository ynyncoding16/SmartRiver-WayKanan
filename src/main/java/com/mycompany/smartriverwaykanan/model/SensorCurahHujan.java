package com.mycompany.smartriverwaykanan.model;

import com.mycompany.smartriverwaykanan.model.DapatDikalibrasi;

public class SensorCurahHujan extends SensorLingkungan implements DapatDikalibrasi {
    private int curahHujanMm;

    public SensorCurahHujan(String id, String lokasi, int tahun, int curahHujanMm) throws Exception {
        super(id, lokasi, tahun);
        if (curahHujanMm < 0) {
            throw new Exception("Curah hujan tidak boleh bernilai negatif!");
        }
        this.curahHujanMm = curahHujanMm;
    }

    public int getCurahHujanMm() { return this.curahHujanMm; }

    @Override
    public String getInfoTeks() {
        String status = (this.curahHujanMm > 50) ? "HUJAN LEBAT" : "NORMAL";
        return String.format("[Rainfall   ] ID: %s | Kec. %s | Thn: %d | Curah Hujan: %d mm/jam (%s)",
                getIdSensor(), getLokasiKecamatan(), getTahunPasang(), this.curahHujanMm, status);
    }

    @Override
    public void tampilkanInfo() {
        System.out.printf("[Sensor Rainfall   ] ");
        super.tampilkanInfo();
        System.out.printf(" | Curah Hujan: %d mm/jam%n", this.curahHujanMm);
    }

    @Override
    public void cekStatus() {
        if (this.curahHujanMm > 50) {
            System.out.println("   [WARNING] Hujan Lebat Terdeteksi! Waspada erosi bantaran sungai.");
        } else {
            System.out.println("   [AMAN] Curah hujan ringan/sedang. Kondisi cuaca stabil.");
        }
    }

    @Override
    public void hitungRisikoBahaya() {
        if (this.curahHujanMm > 50) {
            System.out.println("   [RISIKO] Bahaya Sedang-Tinggi: Potensi peningkatan debit hulu sungai.");
        } else {
            System.out.println("   [RISIKO] Bahaya Rendah: Tidak ada ancaman cuaca ekstrem.");
        }
    }

    @Override
    public void lakukanKalibrasi() {
        System.out.println("   [KALIBRASI] Pembersihan corong penakar curah hujan (tipping bucket) selesai.");
    }
}