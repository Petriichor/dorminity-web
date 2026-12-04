package com.dorminity.model;

import com.dorminity.exception.LaporanInvalidException;

/**
 * Laporan kerusakan di dalam kamar penghuni.
 */
public class LaporanKamar extends Laporan {

    private String nomorKamar;

    public LaporanKamar() {
        super();
    }

    public LaporanKamar(String deskripsi, String nomorKamar) throws LaporanInvalidException {
        super(deskripsi);
        this.nomorKamar = nomorKamar;
    }

    public String getNomorKamar() {
        return nomorKamar;
    }

    public void setNomorKamar(String nomorKamar) {
        this.nomorKamar = nomorKamar;
    }

    @Override
    public String getLokasi() {
        return "Kamar " + nomorKamar;
    }
}
