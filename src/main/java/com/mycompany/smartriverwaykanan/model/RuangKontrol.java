package com.mycompany.smartriverwaykanan.model;

public class RuangKontrol {
    private String namaRuangan;
    private int kapasitasMonitor;

    public RuangKontrol(String namaRuangan, int kapasitasMonitor) {
        this.namaRuangan = namaRuangan;
        this.kapasitasMonitor = kapasitasMonitor;
    }

    public void bukaRuangan() {
        System.out.println("-> [" + namaRuangan + "] diaktifkan. Kapasitas: " + kapasitasMonitor + " layar pemantau.");
    }
}