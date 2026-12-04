package com.dorminity.model;

import com.dorminity.exception.KamarPenuhException;

public interface IManajemenKamar {

    int cekKapasitas(String nomorKamar);

    void tambahPenghuni(String nomorKamar, Mahasiswa mhs) throws KamarPenuhException;
}