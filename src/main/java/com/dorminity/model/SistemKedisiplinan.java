package com.dorminity.model;

import com.dorminity.exception.BatasPoinTerlampauiException;
import java.util.ArrayList;
import java.util.HashMap;

public class SistemKedisiplinan implements EvalSanksi {
    private static HashMap<String, ArrayList<CatatanDisiplin>> dataPelanggaran = new HashMap<>();
    private Mahasiswa mahasiswa;
    private AturanPoin aturan;

    public SistemKedisiplinan(Mahasiswa mahasiswa, AturanPoin aturan) {
        this.mahasiswa = mahasiswa;
        this.aturan = aturan;
        if (mahasiswa != null && mahasiswa.getNim() != null) {
            dataPelanggaran.putIfAbsent(mahasiswa.getNim(), new ArrayList<>());
        }
    }

    public void catatPelanggaran(CatatanDisiplin catatan) throws BatasPoinTerlampauiException {
        String nim = mahasiswa.getNim();
        dataPelanggaran.putIfAbsent(nim, new ArrayList<>());
        dataPelanggaran.get(nim).add(catatan);

        int totalSaatIni = hitungTotalPoin();
        if (totalSaatIni > aturan.getBatasMaksimal()) {
            throw new BatasPoinTerlampauiException(
                "Peringatan! Total poin mahasiswa (" + totalSaatIni +
                ") telah melampaui batas maksimal (" + aturan.getBatasMaksimal() + ")."
            );
        }
    }

    public RiwayatPelanggaran cetakRiwayat() {
        String nim = mahasiswa.getNim();
        ArrayList<CatatanDisiplin> list = dataPelanggaran.getOrDefault(nim, new ArrayList<>());
        return new RiwayatPelanggaran(
            nim,
            hitungTotalPoin(),
            cekStatusSanksi(),
            new ArrayList<>(list)
        );
    }

    @Override
    public int hitungTotalPoin() {
        String nim = mahasiswa.getNim();
        ArrayList<CatatanDisiplin> list = dataPelanggaran.get(nim);
        if (list == null) {
            return 0;
        }
        int total = 0;
        for (CatatanDisiplin c : list) {
            total += c.getPoin();
        }
        return total;
    }

    @Override
    public String cekStatusSanksi() {
        int total = hitungTotalPoin();
        int batas = aturan.getBatasMaksimal();

        if (total == 0) {
            return "Aman (Tidak Ada Pelanggaran)";
        } else if (total <= batas / 2) {
            return "Peringatan Ringan";
        } else if (total <= batas) {
            return "Surat Peringatan (Mendekati Batas)";
        } else {
            return "Sanksi Berat / Evaluasi Pemulangan (Batas Terlampaui)";
        }
    }

    public static HashMap<String, ArrayList<CatatanDisiplin>> getDataPelanggaran() {
        return dataPelanggaran;
    }

    public Mahasiswa getMahasiswa() {
        return mahasiswa;
    }

    public void setMahasiswa(Mahasiswa mahasiswa) {
        this.mahasiswa = mahasiswa;
    }

    public AturanPoin getAturan() {
        return aturan;
    }

    public void setAturan(AturanPoin aturan) {
        this.aturan = aturan;
    }
}