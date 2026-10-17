package com.mycompany.smartriverwaykanan;

public class SensorKetinggianAir extends SensorLingkungan implements DapatDikalibrasi, DapatKirimSinyal {
    private int ketinggianAirCm;

    public SensorKetinggianAir(String id, String lokasi, int tahun, int ketinggianAirCm) {
        super(id, lokasi, tahun);
        this.ketinggianAirCm = ketinggianAirCm;
    }

    public int getKetinggianAirCm() { return this.ketinggianAirCm; }

    @Override
    public void tampilkanInfo() {
        System.out.printf("[Sensor Water Level] ");
        super.tampilkanInfo();
        System.out.printf(" | Ketinggian Air: %d cm%n", this.ketinggianAirCm);
    }

    @Override
    public void cekStatus() {
        if (this.ketinggianAirCm > 200) {
            System.out.println("   [PERINGATAN] SIAGA BANJIR! Air melampaui batas aman (>200 cm).");
        } else {
            System.out.println("   [AMAN] Status Normal: Aliran air sungai dalam batas aman.");
        }
    }

    @Override
    public void hitungRisikoBahaya() {
        if (this.ketinggianAirCm > 200) {
            System.out.println("   [RISIKO] Tinggi! Potensi banjir luapan air sungai.");
        } else {
            System.out.println("   [RISIKO] Rendah. Debit air stabil.");
        }
    }

    @Override
    public void lakukanKalibrasi() {
        System.out.println("   [KALIBRASI] Uji sensor pelampung air & penyesuaian nol cm berhasil.");
    }

    @Override
    public void kirimSinyalBahaya() {
        System.out.println("   [SINYAL] Mengirim sinyal darurat sirine ke posko BPBD!");
    }
}