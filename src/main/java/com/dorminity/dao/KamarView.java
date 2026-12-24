package com.dorminity.dao;

public class KamarView {

    private String nomorKamar;
    private String namaGedung;
    private int kapasitas;
    private int terisi;
    private String status;      // dari kolom kamar.status, mis. "Tersedia" / "Perbaikan"
    private String penghuni;    // nama penghuni dipisah koma, kosong jika belum ada

    public KamarView() {
    }

    public KamarView(String nomorKamar, String namaGedung, int kapasitas,
            int terisi, String status, String penghuni) {
        this.nomorKamar = nomorKamar;
        this.namaGedung = namaGedung;
        this.kapasitas = kapasitas;
        this.terisi = terisi;
        this.status = status;
        this.penghuni = penghuni;
    }

    public String getNomorKamar() {
        return nomorKamar;
    }

    public void setNomorKamar(String nomorKamar) {
        this.nomorKamar = nomorKamar;
    }

    public String getNamaGedung() {
        return namaGedung;
    }

    public void setNamaGedung(String namaGedung) {
        this.namaGedung = namaGedung;
    }

    public int getKapasitas() {
        return kapasitas;
    }

    public void setKapasitas(int kapasitas) {
        this.kapasitas = kapasitas;
    }

    public int getTerisi() {
        return terisi;
    }

    public void setTerisi(int terisi) {
        this.terisi = terisi;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPenghuni() {
        return penghuni;
    }

    public void setPenghuni(String penghuni) {
        this.penghuni = penghuni;
    }

    public boolean isPenuh() {
        return terisi >= kapasitas;
    }
}
