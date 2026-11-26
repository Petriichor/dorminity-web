package com.dorminity.model;

public class Mahasiswa {
    private String nim;
    private String nama;
    private String jurusan;
    private String kodeKamar;

    public Mahasiswa() {
    }

    public Mahasiswa(String nim, String nama, String jurusan, String kodeKamar) {
        this.nim = nim;
        this.nama = nama;
        this.jurusan = jurusan;
        this.kodeKamar = kodeKamar;
    }

    public String getNim() {
        return nim;
    }

    public void setNim(String nim) {
        this.nim = nim;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getJurusan() {
        return jurusan;
    }

    public void setJurusan(String jurusan) {
        this.jurusan = jurusan;
    }

    public String getKodeKamar() {
        return kodeKamar;
    }

    public void setKodeKamar(String kodeKamar) {
        this.kodeKamar = kodeKamar;
    }
}