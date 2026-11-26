package com.dorminity.model;

public class PelanggaranRingan extends CatatanDisiplin {
    private String sanksiSosial;

    public PelanggaranRingan() {
        super();
    }

    public PelanggaranRingan(String nama, String tanggal, String sanksiSosial, AturanPoin aturan) {
        super(nama, aturan.getBobotPelanggaranRingan(), tanggal);
        this.sanksiSosial = sanksiSosial;
    }

    @Override
    public void tampilkanDetail() {
        System.out.println("[Pelanggaran Ringan] " + getNamaPelanggaran()
                + " | Tanggal: " + getTanggal()
                + " | Poin: " + getPoin()
                + " | Sanksi Sosial: " + sanksiSosial);
    }

    @Override
    public String getDetailInfo() {
        return "Ringan | Sanksi Sosial: " + sanksiSosial;
    }

    public String getSanksiSosial() {
        return sanksiSosial;
    }

    public void setSanksiSosial(String sanksiSosial) {
        this.sanksiSosial = sanksiSosial;
    }
}