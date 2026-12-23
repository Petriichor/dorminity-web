package com.dorminity.model;

public class SeniorResident extends User implements Approval {

    private String blokTanggungJawab;
    private int jumlahMahasiswaBinaan;

    public SeniorResident() {
        super();
    }

    public SeniorResident(String nomorInduk, String nama, String password,
                          String blokTanggungJawab, int jumlahMahasiswaBinaan) {
        super(nomorInduk, nama, password);
        this.blokTanggungJawab = blokTanggungJawab;
        this.jumlahMahasiswaBinaan = jumlahMahasiswaBinaan;
    }

    @Override
    public void tampilkanProfil() {
        // Model tidak boleh melakukan I/O; data profil dibaca lewat getter oleh Servlet/JSP.
    }

    public String getBlokTanggungJawab() {
        return blokTanggungJawab;
    }

    public void setBlokTanggungJawab(String blok) {
        this.blokTanggungJawab = blok;
    }

    public int getJumlahMahasiswaBinaan() {
        return jumlahMahasiswaBinaan;
    }

    public void setJumlahMahasiswaBinaan(int jumlah) {
        this.jumlahMahasiswaBinaan = jumlah;
    }

    public void tinjauPengajuan(Izin izin) {
        if (izin == null) {
            return;
        }
        if (izin.validasiAlasan()) {
            approve(izin);
        } else {
            reject(izin, "Alasan tidak valid");
        }
    }

    @Override
    public void approve(Izin izin) {
        if (izin != null) {
            izin.setStatus("DISETUJUI");
        }
    }

    @Override
    public void reject(Izin izin, String alasan) {
        if (izin != null) {
            izin.setStatus("DITOLAK");
        }
    }

    public void monitorKamar(Gedung gedung, String nomorKamar) {
        // UML tidak merinci perilakunya. Pemantauan data kamar dilakukan layer DAO/Servlet
        // lewat objek Gedung (mis. cekKapasitas(nomorKamar)).
    }
}
