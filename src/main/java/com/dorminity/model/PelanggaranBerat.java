package com.dorminity.model;

public class PelanggaranBerat extends CatatanDisiplin {
    private boolean laporOrtu;

    public PelanggaranBerat() {
        super();
    }

    public PelanggaranBerat(String nama, String tanggal, boolean laporOrtu, AturanPoin aturan) {
        super(nama, aturan.getBobotPelanggaranBerat(), tanggal);
        this.laporOrtu = laporOrtu;
    }

    @Override
    public void tampilkanDetail() {
        System.out.println("[Pelanggaran Berat] " + getNamaPelanggaran()
                + " | Tanggal: " + getTanggal()
                + " | Poin: " + getPoin()
                + " | Lapor Ortu: " + (laporOrtu ? "Ya" : "Tidak"));
    }

    @Override
    public String getDetailInfo() {
        return "Berat | Lapor Ortu: " + (laporOrtu ? "Ya" : "Tidak");
    }

    public boolean isLaporOrtu() {
        return laporOrtu;
    }

    public void setLaporOrtu(boolean laporOrtu) {
        this.laporOrtu = laporOrtu;
    }
}