package com.dorminity.model;

public class GedungPutra extends Gedung {

    public GedungPutra() {
        super();
    }

    public GedungPutra(String namaGedung) {
        super(namaGedung);
    }

    @Override
    public boolean validasiGender(Mahasiswa mhs) {
        return mhs.getJenisKelamin() != null
                && (mhs.getJenisKelamin().equalsIgnoreCase("Laki-laki")
                        || mhs.getJenisKelamin().equalsIgnoreCase("L"));
    }
}
