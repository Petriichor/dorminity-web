package com.dorminity.model;

public class AturanPoin {
    private int batasMaksimal;
    private int bobotPelanggaranBerat;
    private int bobotPelanggaranRingan;

    public AturanPoin() {
    }

    public AturanPoin(int batasMaksimal, int bobotPelanggaranBerat, int bobotPelanggaranRingan) {
        this.batasMaksimal = batasMaksimal;
        this.bobotPelanggaranBerat = bobotPelanggaranBerat;
        this.bobotPelanggaranRingan = bobotPelanggaranRingan;
    }

    public int getBatasMaksimal() {
        return batasMaksimal;
    }

    public void setBatasMaksimal(int batasMaksimal) {
        this.batasMaksimal = batasMaksimal;
    }

    public int getBobotPelanggaranBerat() {
        return bobotPelanggaranBerat;
    }

    public void setBobotPelanggaranBerat(int bobotPelanggaranBerat) {
        this.bobotPelanggaranBerat = bobotPelanggaranBerat;
    }

    public int getBobotPelanggaranRingan() {
        return bobotPelanggaranRingan;
    }

    public void setBobotPelanggaranRingan(int bobotPelanggaranRingan) {
        this.bobotPelanggaranRingan = bobotPelanggaranRingan;
    }
}