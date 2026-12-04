package com.dorminity.model;

public class Kamar {

    private int nomorKamar;
    private int kapasitas;

    public Kamar() {
    }

    public Kamar(int nomorKamar, int kapasitas) {
        this.nomorKamar = nomorKamar;
        this.kapasitas = kapasitas;
    }

    public int getNomorKamar() {
        return nomorKamar;
    }

    public void setNomorKamar(int nomorKamar) {
        this.nomorKamar = nomorKamar;
    }

    public int getKapasitas() {
        return kapasitas;
    }

    public void setKapasitas(int kapasitas) {
        this.kapasitas = kapasitas;
    }
}
