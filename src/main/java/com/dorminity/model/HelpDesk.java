package com.dorminity.model;

import com.dorminity.exception.KamarPenuhException;

public class HelpDesk extends User {

    private String shiftKerja;

    public HelpDesk() {
        super();
    }

    public HelpDesk(String nomorInduk, String nama, String password, String shiftKerja) {
        super(nomorInduk, nama, password);
        this.shiftKerja = shiftKerja;
    }

    @Override
    public void tampilkanProfil() {
        // Model tidak boleh melakukan I/O; data profil dibaca lewat getter oleh Servlet/JSP.
    }

    public String getShiftKerja() {
        return shiftKerja;
    }

    public void setShiftKerja(String shiftKerja) {
        this.shiftKerja = shiftKerja;
    }

    public void alokasiKamar(Gedung gedung, String nomorKamar, Mahasiswa mhs) throws KamarPenuhException {
        if (gedung == null || mhs == null) {
            return;
        }
        gedung.tambahPenghuni(nomorKamar, mhs);
    }
}