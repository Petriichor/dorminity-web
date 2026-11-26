package com.dorminity.model;

public abstract class CatatanDisiplin {
    private String nama;
    private int poin;
    private String tanggal;

    public CatatanDisiplin() {
    }

    public CatatanDisiplin(String namaPelanggaran, int poin, String tanggal) {
        this.nama = namaPelanggaran;
        this.poin = poin;
        this.tanggal = tanggal;
    }

    public abstract void tampilkanDetail();

    public String getDetailInfo() {
        return nama + " (" + tanggal + ") - " + poin + " poin";
    }

    public String getNamaPelanggaran() {
        return nama;
    }

    public void setNamaPelanggaran(String nama) {
        this.nama = nama;
    }

    public int getPoin() {
        return poin;
    }

    public void setPoin(int poin) {
        this.poin = poin;
    }

    public String getTanggal() {
        return tanggal;
    }

    public void setTanggal(String tanggal) {
        this.tanggal = tanggal;
    }
}