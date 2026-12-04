package com.dorminity.model;

public class IzinKeluarMalam extends Izin {

    private String jamKeluar;
    private String jamKembali;
    private String lokasiTujuan;

    public IzinKeluarMalam() {
        super();
    }

    public IzinKeluarMalam(String idIzin, String tanggalKeluar, String tanggalKembali, String alasan, String status, Mahasiswa mahasiswa, int totalIzinAktif, String jamKeluar, String jamKembali, String lokasiTujuan) {
        super(idIzin, tanggalKeluar, tanggalKembali, alasan, status, mahasiswa, totalIzinAktif);
        this.jamKeluar = jamKeluar;
        this.jamKembali = jamKembali;
        this.lokasiTujuan = lokasiTujuan;
    }

    @Override
    public boolean validasiAlasan() {
        return super.validasiAlasan()
                && jamKeluar != null && !jamKeluar.trim().isEmpty()
                && jamKembali != null && !jamKembali.trim().isEmpty()
                && lokasiTujuan != null && !lokasiTujuan.trim().isEmpty();
    }

    @Override
    public String tampilkanDetail() {
        return "Izin Keluar Malam"
                + "\nID Izin: " + getIdIzin()
                + "\nTanggal Keluar: " + getTanggalKeluar()
                + "\nTanggal Kembali: " + getTanggalKembali()
                + "\nAlasan: " + getAlasan()
                + "\nStatus: " + getStatus()
                + "\nJam Keluar: " + jamKeluar
                + "\nJam Kembali: " + jamKembali
                + "\nLokasi Tujuan: " + lokasiTujuan;
    }

    public String getJamKeluar() {
        return jamKeluar;
    }

    public void setJamKeluar(String jamKeluar) {
        this.jamKeluar = jamKeluar;
    }

    public String getJamKembali() {
        return jamKembali;
    }

    public void setJamKembali(String jamKembali) {
        this.jamKembali = jamKembali;
    }

    public String getLokasiTujuan() {
        return lokasiTujuan;
    }

    public void setLokasiTujuan(String lokasiTujuan) {
        this.lokasiTujuan = lokasiTujuan;
    }
}