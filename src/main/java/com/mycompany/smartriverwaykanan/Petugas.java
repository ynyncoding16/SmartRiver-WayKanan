package com.mycompany.smartriverwaykanan;

import java.io.Serializable;

public class Petugas implements Serializable {
    private static final long serialVersionUID = 1L;
    private String idPetugas;
    private String nama;
    private String email;

    public Petugas(String idPetugas, String nama) {
        this(idPetugas, nama, "-");
    }

    public Petugas(String idPetugas, String nama, String email) {
        this.idPetugas = idPetugas;
        this.nama = nama;
        this.email = email;
    }

    public String getIdPetugas() { return idPetugas; }
    public String getNama() { return nama; }
    public String getEmail() { return (email == null || email.isBlank()) ? "-" : email; }
}