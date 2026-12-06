package com.dorminity.dao;

import com.dorminity.model.CatatanDisiplin;
import com.dorminity.model.Mahasiswa;
import com.dorminity.model.PelanggaranBerat;
import com.dorminity.model.PelanggaranRingan;
import com.dorminity.util.KoneksiDB;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DisiplinDAO {

    public Mahasiswa findMahasiswaByNim(String nim) throws SQLException {
        String sql = "SELECT nomor_induk, nama, program_studi, kode_gedung, nomor_kamar "
                   + "FROM users WHERE nomor_induk = ? AND role = 'MAHASISWA'";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nim);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Mahasiswa mhs = new Mahasiswa();
                    mhs.setNim(rs.getString("nomor_induk"));
                    mhs.setNama(rs.getString("nama"));
                    mhs.setProgramStudi(rs.getString("program_studi"));
                    mhs.setNomorKamar(rs.getString("nomor_kamar"));
                    return mhs;
                }
            }
        }
        return null;
    }

    public ArrayList<CatatanDisiplin> getRiwayatByNim(String nim) throws SQLException {
        ArrayList<CatatanDisiplin> daftar = new ArrayList<>();
        String sql = "SELECT nama_pelanggaran, tanggal_kejadian, kategori, poin, sanksi_sosial, wajib_lapor_ortu "
                   + "FROM catatan_disiplin WHERE nim_mahasiswa = ? "
                   + "ORDER BY tanggal_kejadian DESC, id_catatan DESC";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nim);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String kategori = rs.getString("kategori");
                    if ("RINGAN".equalsIgnoreCase(kategori)) {
                        PelanggaranRingan pr = new PelanggaranRingan();
                        pr.setNamaPelanggaran(rs.getString("nama_pelanggaran"));
                        pr.setTanggal(rs.getString("tanggal_kejadian"));
                        pr.setPoin(rs.getInt("poin"));
                        pr.setSanksiSosial(rs.getString("sanksi_sosial"));
                        daftar.add(pr);
                    } else {
                        PelanggaranBerat pb = new PelanggaranBerat();
                        pb.setNamaPelanggaran(rs.getString("nama_pelanggaran"));
                        pb.setTanggal(rs.getString("tanggal_kejadian"));
                        pb.setPoin(rs.getInt("poin"));
                        pb.setLaporOrtu(rs.getBoolean("wajib_lapor_ortu"));
                        daftar.add(pb);
                    }
                }
            }
        }
        return daftar;
    }

    public void insertPelanggaran(String nimMahasiswa, String dicatatOleh, CatatanDisiplin catatan) throws SQLException {
        String sql = "INSERT INTO catatan_disiplin "
                   + "(nim_mahasiswa, dicatat_oleh, nama_pelanggaran, tanggal_kejadian, kategori, poin, sanksi_sosial, wajib_lapor_ortu) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        String kategori = (catatan instanceof PelanggaranRingan) ? "RINGAN" : "BERAT";
        String sanksiSosial = null;
        boolean wajibLaporOrtu = false;

        if (catatan instanceof PelanggaranRingan) {
            sanksiSosial = ((PelanggaranRingan) catatan).getSanksiSosial();
        } else if (catatan instanceof PelanggaranBerat) {
            PelanggaranBerat pb = (PelanggaranBerat) catatan;
            wajibLaporOrtu = pb.isLaporOrtu();
            sanksiSosial = wajibLaporOrtu ? "Wajib Lapor Orang Tua" : "Pembinaan Senior Resident";
        }

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nimMahasiswa);
            ps.setString(2, dicatatOleh);
            ps.setString(3, catatan.getNamaPelanggaran());
            ps.setDate(4, Date.valueOf(catatan.getTanggal()));
            ps.setString(5, kategori);
            ps.setInt(6, catatan.getPoin());
            ps.setString(7, sanksiSosial);
            ps.setBoolean(8, wajibLaporOrtu);
            ps.executeUpdate();
        }
    }
    
    public List<String[]> getDaftarReferensiAturan() throws SQLException {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT nama_pelanggaran, kategori, poin FROM aturan_poin ORDER BY kode_aturan";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new String[]{
                    rs.getString("nama_pelanggaran"),
                    rs.getString("kategori"),
                    String.valueOf(rs.getInt("poin"))
                });
            }
        }
        return list;
    }
}