package com.dorminity.model;

public class GedungPutri extends Gedung {

    public GedungPutri() {
        super();
    }

    public GedungPutri(String namaGedung) {
        super(namaGedung);
    }

    @Override
    public boolean validasiGender(Mahasiswa mhs) {
        return mhs.getJenisKelamin() != null
                && (mhs.getJenisKelamin().equalsIgnoreCase("Perempuan")
                        || mhs.getJenisKelamin().equalsIgnoreCase("P"));
    }
}
