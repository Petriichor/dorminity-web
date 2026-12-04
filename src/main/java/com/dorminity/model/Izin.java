package com.dorminity.model;

public abstract class Izin {

    private String idIzin;
    private String tanggalKeluar;
    private String tanggalKembali;
    private String alasan;
    private String status;
    private Mahasiswa mahasiswa;

    private static int totalIzinAktif;

    public Izin() {
    }

    public Izin(String idIzin, String tanggalKeluar, String tanggalKembali, String alasan, String status, Mahasiswa mahasiswa, int totalIzinAktif) {
        this.idIzin = idIzin;
        this.tanggalKeluar = tanggalKeluar;
        this.tanggalKembali = tanggalKembali;
        this.alasan = alasan;
        this.status = status;
        this.mahasiswa = mahasiswa;
        Izin.totalIzinAktif = totalIzinAktif;
    }

    public boolean validasiAlasan() {
        return alasan != null && !alasan.trim().isEmpty();
    }

    public abstract String tampilkanDetail();

    public String getIdIzin() {
        return idIzin;
    }

    public void setIdIzin(String idIzin) {
        this.idIzin = idIzin;
    }

    public String getTanggalKeluar() {
        return tanggalKeluar;
    }

    public void setTanggalKeluar(String tanggalKeluar) {
        this.tanggalKeluar = tanggalKeluar;
    }

    public String getTanggalKembali() {
        return tanggalKembali;
    }

    public void setTanggalKembali(String tanggalKembali) {
        this.tanggalKembali = tanggalKembali;
    }

    public String getAlasan() {
        return alasan;
    }

    public void setAlasan(String alasan) {
        this.alasan = alasan;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Mahasiswa getMahasiswa() {
        return mahasiswa;
    }

    public void setMahasiswa(Mahasiswa mahasiswa) {
        this.mahasiswa = mahasiswa;
    }

    public static int getTotalIzinAktif() {
        return totalIzinAktif;
    }

    public static void setTotalIzinAktif(int totalIzinAktif) {
        Izin.totalIzinAktif = totalIzinAktif;
    }
}