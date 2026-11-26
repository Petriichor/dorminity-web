package com.dorminity.model;

import java.util.ArrayList;
import java.util.List;

public class RiwayatPelanggaran {
    private String nimMahasiswa;
    private int totalPoin;
    private String statusSanksi;
    private List<CatatanDisiplin> daftarPelanggaran;

    public RiwayatPelanggaran() {
        this.daftarPelanggaran = new ArrayList<>();
    }

    public RiwayatPelanggaran(String nimMahasiswa, int totalPoin, String statusSanksi, List<CatatanDisiplin> daftarPelanggaran) {
        this.nimMahasiswa = nimMahasiswa;
        this.totalPoin = totalPoin;
        this.statusSanksi = statusSanksi;
        this.daftarPelanggaran = daftarPelanggaran;
    }

    public String getNimMahasiswa() {
        return nimMahasiswa;
    }

    public void setNimMahasiswa(String nimMahasiswa) {
        this.nimMahasiswa = nimMahasiswa;
    }

    public int getTotalPoin() {
        return totalPoin;
    }

    public void setTotalPoin(int totalPoin) {
        this.totalPoin = totalPoin;
    }

    public String getStatusSanksi() {
        return statusSanksi;
    }

    public void setStatusSanksi(String statusSanksi) {
        this.statusSanksi = statusSanksi;
    }

    public List<CatatanDisiplin> getDaftarPelanggaran() {
        return daftarPelanggaran;
    }

    public void setDaftarPelanggaran(List<CatatanDisiplin> daftarPelanggaran) {
        this.daftarPelanggaran = daftarPelanggaran;
    }
}