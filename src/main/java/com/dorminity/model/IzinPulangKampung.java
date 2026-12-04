package com.dorminity.model;

public class IzinPulangKampung extends Izin {

    private String tanggalPulang;
    private String tanggalKembaliAsrama;
    private String alamatTujuan;

    public IzinPulangKampung() {
        super();
    }

    public IzinPulangKampung(String idIzin, String tanggalKeluar, String tanggalKembali, String alasan, String status, Mahasiswa mahasiswa, int totalIzinAktif, String tanggalPulang, String tanggalKembaliAsrama, String alamatTujuan) {
        super(idIzin, tanggalKeluar, tanggalKembali, alasan, status, mahasiswa, totalIzinAktif);
        this.tanggalPulang = tanggalPulang;
        this.tanggalKembaliAsrama = tanggalKembaliAsrama;
        this.alamatTujuan = alamatTujuan;
    }

    @Override
    public boolean validasiAlasan() {
        return super.validasiAlasan()
                && tanggalPulang != null && !tanggalPulang.trim().isEmpty()
                && tanggalKembaliAsrama != null && !tanggalKembaliAsrama.trim().isEmpty()
                && alamatTujuan != null && !alamatTujuan.trim().isEmpty();
    }

    @Override
    public String tampilkanDetail() {
        return "Izin Pulang Kampung"
                + "\nID Izin: " + getIdIzin()
                + "\nTanggal Keluar: " + getTanggalKeluar()
                + "\nTanggal Kembali: " + getTanggalKembali()
                + "\nAlasan: " + getAlasan()
                + "\nStatus: " + getStatus()
                + "\nTanggal Pulang: " + tanggalPulang
                + "\nTanggal Kembali Asrama: " + tanggalKembaliAsrama
                + "\nAlamat Tujuan: " + alamatTujuan;
    }

    public String getTanggalPulang() {
        return tanggalPulang;
    }

    public void setTanggalPulang(String tanggalPulang) {
        this.tanggalPulang = tanggalPulang;
    }

    public String getTanggalKembaliAsrama() {
        return tanggalKembaliAsrama;
    }

    public void setTanggalKembaliAsrama(String tanggalKembaliAsrama) {
        this.tanggalKembaliAsrama = tanggalKembaliAsrama;
    }

    public String getAlamatTujuan() {
        return alamatTujuan;
    }

    public void setAlamatTujuan(String alamatTujuan) {
        this.alamatTujuan = alamatTujuan;
    }
}