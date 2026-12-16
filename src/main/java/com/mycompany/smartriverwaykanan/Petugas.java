package com.mycompany.smartriverwaykanan;

import java.io.Serializable;

public class Petugas implements Serializable {
    private static final long serialVersionUID = 1L;
    private String idPetugas;
    private String nama;

    public Petugas(String idPetugas, String nama) {
        this.idPetugas = idPetugas;
        this.nama = nama;
    }

    public String getIdPetugas() { return idPetugas; }
    public String getNama() { return nama; }
}