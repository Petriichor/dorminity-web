package com.dorminity.model;

import com.dorminity.exception.LaporanInvalidException;
import java.util.Comparator;
import java.util.PriorityQueue;

/**
 * Kelas abstrak induk seluruh laporan kerusakan fasilitas asrama.
 * Status perbaikan: "Menunggu", "Diproses", atau "Selesai".
 */
public abstract class Laporan implements IStatusTracker {

    private int nomorTiket;
    private String deskripsi;
    private String status;

    private static int nomorTiketTerakhir = 0;

    /**
     * Antrean laporan yang menunggu diperbaiki.
     * Urutan: LaporanGedung (fasilitas umum) lebih dulu, lalu nomor tiket terkecil.
     */
    private static PriorityQueue<Laporan> antreanPerbaikan = new PriorityQueue<>(
            Comparator.comparing((Laporan l) -> !(l instanceof LaporanGedung))
                      .thenComparingInt(Laporan::getNomorTiket));

    /**
     * Constructor kosong (standar JavaBean). Tidak membuat nomor tiket baru
     * dan tidak memasukkan objek ke antrean, sehingga aman dipakai DAO
     * untuk membentuk objek dari data yang sudah tersimpan.
     */
    protected Laporan() {
        this.status = "Menunggu";
    }

    /**
     * Constructor untuk laporan baru: memvalidasi deskripsi, membuat nomor tiket
     * otomatis, dan memasukkan laporan ke antrean perbaikan.
     *
     * @throws LaporanInvalidException jika deskripsi null atau kosong
     */
    protected Laporan(String deskripsi) throws LaporanInvalidException {
        if (deskripsi == null || deskripsi.trim().isEmpty()) {
            throw new LaporanInvalidException("Deskripsi laporan tidak boleh kosong");
        }
        this.deskripsi = deskripsi;
        this.status = "Menunggu";
        synchronized (Laporan.class) {
            this.nomorTiket = ++nomorTiketTerakhir;
            antreanPerbaikan.add(this);
        }
    }

    public int getNomorTiket() {
        return nomorTiket;
    }

    public void setNomorTiket(int nomorTiket) {
        this.nomorTiket = nomorTiket;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public static int getNomorTiketTerakhir() {
        return nomorTiketTerakhir;
    }

    public static void setNomorTiketTerakhir(int nomorTiketTerakhir) {
        Laporan.nomorTiketTerakhir = nomorTiketTerakhir;
    }

    public static PriorityQueue<Laporan> getAntreanPerbaikan() {
        return antreanPerbaikan;
    }

    public static void setAntreanPerbaikan(PriorityQueue<Laporan> antreanPerbaikan) {
        Laporan.antreanPerbaikan = antreanPerbaikan;
    }

    @Override
    public void updateStatusPerbaikan(String statusBaru) {
        this.status = statusBaru;
    }

    /**
     * @return teks lokasi kerusakan, diisi oleh kelas turunan
     */
    public abstract String getLokasi();

    /**
     * Mengambil laporan teratas dari antrean dan mengubah statusnya menjadi "Diproses".
     *
     * @return laporan berikutnya, atau null jika antrean kosong
     */
    public static Laporan ambilLaporanBerikutnya() {
        Laporan laporan;
        synchronized (Laporan.class) {
            laporan = antreanPerbaikan.poll();
        }
        if (laporan != null) {
            laporan.updateStatusPerbaikan("Diproses");
        }
        return laporan;
    }
}
