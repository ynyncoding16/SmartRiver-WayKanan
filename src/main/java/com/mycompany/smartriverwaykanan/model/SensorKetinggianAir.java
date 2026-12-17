package com.mycompany.smartriverwaykanan.model;

import com.mycompany.smartriverwaykanan.model.DapatKirimSinyal;
import com.mycompany.smartriverwaykanan.model.DapatDikalibrasi;

public class SensorKetinggianAir extends SensorLingkungan implements DapatDikalibrasi, DapatKirimSinyal {
    private int ketinggianAirCm;

    public SensorKetinggianAir(String id, String lokasi, int tahun, int ketinggianAirCm) throws Exception {
        super(id, lokasi, tahun);
        if (ketinggianAirCm < 0) {
            throw new Exception("Ketinggian air tidak boleh bernilai negatif!");
        }
        this.ketinggianAirCm = ketinggianAirCm;
    }

    public int getKetinggianAirCm() { return this.ketinggianAirCm; }

    @Override
    public String getInfoTeks() {
        String status = (this.ketinggianAirCm > 200) ? "SIAGA 1 BANJIR" : "AMAN";
        return String.format("[Water Level] ID: %s | Kec. %s | Thn: %d | Tinggi Air: %d cm (%s)",
                getIdSensor(), getLokasiKecamatan(), getTahunPasang(), this.ketinggianAirCm, status);
    }

    @Override
    public void tampilkanInfo() {
        System.out.printf("[Sensor Water Level] ");
        super.tampilkanInfo();
        System.out.printf(" | Ketinggian Air: %d cm%n", this.ketinggianAirCm);
    }

    @Override
    public void cekStatus() {
        if (this.ketinggianAirCm > 200) {
            System.out.println("   [WARNING] SIAGA 1 BANJIR! Ketinggian air melampaui batas aman (>200 cm).");
        } else {
            System.out.println("   [AMAN] Status Normal: Aliran air sungai dalam batas wajar.");
        }
    }

    @Override
    public void hitungRisikoBahaya() {
        if (this.ketinggianAirCm > 200) {
            System.out.println("   [RISIKO] Bahaya Tinggi: Potensi luapan sungai ke pemukiman warga.");
        } else {
            System.out.println("   [RISIKO] Bahaya Rendah: Debit air masih terkendali.");
        }
    }

    @Override
    public void lakukanKalibrasi() {
        System.out.println("   [KALIBRASI] Kalibrasi pelampung ultrasonik ketinggian air selesai.");
    }

    @Override
    public void kirimSinyalBahaya() {
        System.out.println("   [SINYAL] Sirine peringatan dini banjir diaktifkan ke posko!");
    }
}