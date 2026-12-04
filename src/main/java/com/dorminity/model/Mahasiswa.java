package com.dorminity.model;

import java.util.ArrayList;

public class Mahasiswa extends User {

    private String nomorKamar;
    private String programStudi;
    private String jenisKelamin;
    private ArrayList<Izin> riwayatIzinMahasiswa;
    private String gedung;

    public Mahasiswa() {
        super();
        this.riwayatIzinMahasiswa = new ArrayList<>();
    }

    // Constructor sesuai UML
    public Mahasiswa(String nomorInduk, String nama, String password, String nomorKamar, String programStudi) {
        super(nomorInduk, nama, password);
        this.nomorKamar = nomorKamar;
        this.programStudi = programStudi;
        this.riwayatIzinMahasiswa = new ArrayList<>();
    }

    // Constructor lengkap (semua atribut)
    public Mahasiswa(String nomorInduk, String nama, String password, String nomorKamar, String programStudi,
                     String jenisKelamin, ArrayList<Izin> riwayatIzinMahasiswa, String gedung) {
        super(nomorInduk, nama, password);
        this.nomorKamar = nomorKamar;
        this.programStudi = programStudi;
        this.jenisKelamin = jenisKelamin;
        this.riwayatIzinMahasiswa = (riwayatIzinMahasiswa != null) ? riwayatIzinMahasiswa : new ArrayList<>();
        this.gedung = gedung;
    }

    @Override
    public void tampilkanProfil() {
        // Model tidak boleh melakukan I/O; data profil dibaca lewat getter oleh Servlet/JSP.
    }

    public String getNim() {
        return super.getNi();
    }

    public void setNim(String nim) {
        super.setNi(nim);
    }

    public String getNomorKamar() {
        return nomorKamar;
    }

    public void setNomorKamar(String nomorKamar) {
        this.nomorKamar = nomorKamar;
    }

    public String getProgramStudi() {
        return programStudi;
    }

    public void setProgramStudi(String programStudi) {
        this.programStudi = programStudi;
    }

    public String getJenisKelamin() {
        return jenisKelamin;
    }

    public void setJenisKelamin(String jenisKelamin) {
        this.jenisKelamin = jenisKelamin;
    }

    @Override
    public String getNi() {
        return super.getNi();
    }

    public void ajukanIzin(Izin izin) {
        if (izin != null)  {
            riwayatIzinMahasiswa.add(izin);
        }
    }

    public ArrayList<Izin> lihatRiwayatIzin() {
        return riwayatIzinMahasiswa;
    }

    public ArrayList<Izin> getRiwayatIzinMahasiswa() {
        return riwayatIzinMahasiswa;
    }

    public void setRiwayatIzinMahasiswa(ArrayList<Izin> riwayatIzinMahasiswa) {
        this.riwayatIzinMahasiswa = riwayatIzinMahasiswa;
    }

    public String getGedung() {
        return gedung;
    }

    public void setGedung(String gedung) {
        this.gedung = gedung;
    }
}