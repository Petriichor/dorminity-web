package com.dorminity.model;

import com.dorminity.exception.KamarPenuhException;
import java.util.ArrayList;
import java.util.HashMap;

public abstract class Gedung implements IManajemenKamar {

    private String namaGedung;
    private HashMap<String, ArrayList<Mahasiswa>> daftarKamar;
    public static final int MAX_KAPASITAS = 4;

    public Gedung() {
        this.daftarKamar = new HashMap<>();
    }

    public Gedung(String namaGedung) {
        this.namaGedung = namaGedung;
        this.daftarKamar = new HashMap<>();
    }

    public String getNamaGedung() {
        return namaGedung;
    }

    public void setNamaGedung(String namaGedung) {
        this.namaGedung = namaGedung;
    }

    public HashMap<String, ArrayList<Mahasiswa>> getDaftarKamar() {
        return daftarKamar;
    }

    public void setDaftarKamar(HashMap<String, ArrayList<Mahasiswa>> daftarKamar) {
        this.daftarKamar = daftarKamar;
    }

    public abstract boolean validasiGender(Mahasiswa mhs);

    @Override
    public int cekKapasitas(String nomorKamar) {
        ArrayList<Mahasiswa> penghuni = daftarKamar.get(nomorKamar);
        return (penghuni == null) ? 0 : penghuni.size();
    }

    @Override
    public void tambahPenghuni(String nomorKamar, Mahasiswa mhs) throws KamarPenuhException {
        if (mhs == null || !validasiGender(mhs)) {
            throw new KamarPenuhException(
                    "Jenis kelamin mahasiswa tidak sesuai dengan ketentuan gedung " + namaGedung);
        }
        ArrayList<Mahasiswa> penghuni = daftarKamar.get(nomorKamar);
        if (penghuni == null) {
            penghuni = new ArrayList<>();
            daftarKamar.put(nomorKamar, penghuni);
        }
        if (penghuni.size() >= MAX_KAPASITAS) {
            throw new KamarPenuhException(
                    "Kamar " + nomorKamar + " pada " + namaGedung
                            + " sudah penuh (maksimal " + MAX_KAPASITAS + " penghuni)");
        }
        penghuni.add(mhs);
        mhs.setNomorKamar(nomorKamar);
        mhs.setGedung(namaGedung);
    }
}