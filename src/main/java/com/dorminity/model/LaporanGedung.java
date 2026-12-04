package com.dorminity.model;

import com.dorminity.exception.LaporanInvalidException;

/**
 * Laporan kerusakan fasilitas umum gedung, misalnya lorong.
 */
public class LaporanGedung extends Laporan {

    private String lokasiFasilitas;

    public LaporanGedung() {
        super();
    }

    public LaporanGedung(String deskripsi, String lokasiFasilitas) throws LaporanInvalidException {
        super(deskripsi);
        this.lokasiFasilitas = lokasiFasilitas;
    }

    public String getLokasiFasilitas() {
        return lokasiFasilitas;
    }

    public void setLokasiFasilitas(String lokasiFasilitas) {
        this.lokasiFasilitas = lokasiFasilitas;
    }

    @Override
    public String getLokasi() {
        return lokasiFasilitas;
    }
}
