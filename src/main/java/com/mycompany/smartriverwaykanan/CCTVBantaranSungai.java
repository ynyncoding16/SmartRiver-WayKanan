package com.mycompany.smartriverwaykanan;

public class CCTVBantaranSungai extends SensorLingkungan implements DapatKirimSinyal {
    private String resolusiKamera;

    public CCTVBantaranSungai(String id, String lokasi, int tahun, String resolusiKamera) {
        super(id, lokasi, tahun);
        this.resolusiKamera = resolusiKamera;
    }

    public String getResolusiKamera() { return this.resolusiKamera; }

    @Override
    public void tampilkanInfo() {
        System.out.printf("[CCTV Surveillance ] ");
        super.tampilkanInfo();
        System.out.printf(" | Resolusi: %s%n", this.resolusiKamera);
    }

    @Override
    public void cekStatus() {
        System.out.println("   [LIVE] Streaming CCTV Aktif. Visual sungai terpantau lancar.");
    }

    @Override
    public void hitungRisikoBahaya() {
        System.out.println("   [RISIKO] Pemantauan visual langsung area bantaran sungai.");
    }

    @Override
    public void kirimSinyalBahaya() {
        System.out.println("   [SINYAL] Mengirim feed video darurat & foto tangkapan layar ke server!");
    }
}