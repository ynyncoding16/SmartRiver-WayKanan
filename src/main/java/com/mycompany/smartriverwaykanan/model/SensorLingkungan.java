package com.mycompany.smartriverwaykanan.model;

import java.io.Serializable;
import java.time.LocalDate;

public abstract class SensorLingkungan implements Serializable {
    private static final long serialVersionUID = 1L;
    private String idSensor;
    private String lokasiKecamatan;
    private int tahunPasang;

    protected String zonaSungai = "Hulu Way Umpu";
    protected LocalDate tanggalPemasangan;
    protected String catatanTeknis = "-";
    protected boolean aktifBeroperasi = true;

    public static int totalSensor = 0;

    public SensorLingkungan(String idSensor, String lokasiKecamatan, int tahunPasang) throws Exception {
        if (idSensor == null || idSensor.trim().isEmpty() || lokasiKecamatan == null || lokasiKecamatan.trim().isEmpty()) {
            throw new Exception("ID Sensor dan Lokasi Kecamatan tidak boleh kosong!");
        }
        if (tahunPasang < 2001 || tahunPasang > 2026) {
            throw new IllegalArgumentException("Tahun pasang harus berada di antara 2001 dan 2026!");
        }
        this.idSensor = idSensor;
        this.lokasiKecamatan = lokasiKecamatan;
        this.tahunPasang = tahunPasang;
        totalSensor++;
    }

    public String getIdSensor() { return this.idSensor; }
    public String getLokasiKecamatan() { return this.lokasiKecamatan; }
    public int getTahunPasang() { return this.tahunPasang; }

    public String getZonaSungai() { return (zonaSungai == null) ? "Hulu Way Umpu" : zonaSungai; }
    public void setZonaSungai(String zonaSungai) { this.zonaSungai = zonaSungai; }

    public LocalDate getTanggalPemasangan() { return tanggalPemasangan; }
    public void setTanggalPemasangan(LocalDate tanggalPemasangan) { this.tanggalPemasangan = tanggalPemasangan; }

    public String getCatatanTeknis() { return (catatanTeknis == null || catatanTeknis.isBlank()) ? "-" : catatanTeknis; }
    public void setCatatanTeknis(String catatanTeknis) { this.catatanTeknis = catatanTeknis; }

    public boolean isAktifBeroperasi() { return aktifBeroperasi; }
    public void setAktifBeroperasi(boolean aktifBeroperasi) { this.aktifBeroperasi = aktifBeroperasi; }

    public void setTahunPasang(int tahunPasang) throws Exception {
        if (tahunPasang >= 2001 && tahunPasang <= 2026) {
            this.tahunPasang = tahunPasang;
        } else {
            throw new IllegalArgumentException("Tahun pasang tidak valid!");
        }
    }

    public String getInfoTeks() {
        return String.format("ID: %s | Lokasi: %s | Thn: %d",
                this.idSensor, this.lokasiKecamatan, this.tahunPasang);
    }

    public String getDetailLengkap() {
        String tgl = (tanggalPemasangan != null) ? tanggalPemasangan.toString() : "-";
        String status = aktifBeroperasi ? "Aktif Beroperasi" : "Non-Aktif / Maintenance";
        return getInfoTeks()
             + "\nZona DAS        : " + getZonaSungai()
             + "\nTanggal Pasang  : " + tgl
             + "\nStatus Operasi  : " + status
             + "\nCatatan Teknis  : " + getCatatanTeknis();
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