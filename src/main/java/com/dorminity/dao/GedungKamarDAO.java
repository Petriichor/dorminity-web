package com.dorminity.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.dorminity.exception.KamarPenuhException;
import com.dorminity.model.Mahasiswa;
import com.dorminity.util.KoneksiDB;

public class GedungKamarDAO {

    public List<KamarView> getDaftarKamar(String filterGedung) throws SQLException {
        List<KamarView> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT k.nomor_kamar, g.nama_gedung, k.kapasitas, k.status_kamar, "
                        + "COUNT(u.nomor_induk) AS terisi, "
                        + "GROUP_CONCAT(u.nama ORDER BY u.nama SEPARATOR ', ') AS penghuni "
                        + "FROM kamar k "
                        + "JOIN gedung g ON g.kode_gedung = k.kode_gedung "
                        + "LEFT JOIN users u ON u.kode_gedung = k.kode_gedung "
                        + "AND u.nomor_kamar = k.nomor_kamar AND u.role = 'MAHASISWA' ");

        boolean filter = filterGedung != null
                && !filterGedung.isBlank()
                && !"Semua".equalsIgnoreCase(filterGedung);
        if (filter) {
            sql.append("WHERE g.nama_gedung = ? OR g.kode_gedung = ? ");
        }
        sql.append("GROUP BY k.kode_gedung, k.nomor_kamar, g.nama_gedung, k.kapasitas, k.status_kamar "
                + "ORDER BY g.nama_gedung, k.nomor_kamar");

        try (Connection conn = KoneksiDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (filter) {
                ps.setString(1, filterGedung);
                ps.setString(2, filterGedung);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String penghuni = rs.getString("penghuni");
                    list.add(new KamarView(
                            rs.getString("nomor_kamar"),
                            rs.getString("nama_gedung"),
                            rs.getInt("kapasitas"),
                            rs.getInt("terisi"),
                            rs.getString("status_kamar"),
                            penghuni == null ? "" : penghuni));
                }
            }
        }
        return list;
    }

    public List<String> getNamaGedungList() throws SQLException {
        List<String> list = new ArrayList<>();
        String sql = "SELECT nama_gedung FROM gedung ORDER BY nama_gedung";
        try (Connection conn = KoneksiDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getString("nama_gedung"));
            }
        }
        return list;
    }

    public String getJenisGedung(String namaGedung) throws SQLException {
        String sql = "SELECT jenis_gedung FROM gedung WHERE nama_gedung = ? OR kode_gedung = ?";
        try (Connection conn = KoneksiDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, namaGedung);
            ps.setString(2, namaGedung);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("jenis_gedung") : null;
            }
        }
    }

    public Mahasiswa getMahasiswaByNim(String nomorInduk) throws SQLException {
        String sql = "SELECT nomor_induk, nama, jenis_kelamin, nomor_kamar "
                + "FROM users WHERE nomor_induk = ? AND role = 'MAHASISWA'";
        try (Connection conn = KoneksiDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nomorInduk);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Mahasiswa mhs = new Mahasiswa();
                mhs.setNim(rs.getString("nomor_induk"));
                mhs.setNama(rs.getString("nama"));
                mhs.setJenisKelamin(rs.getString("jenis_kelamin"));
                mhs.setNomorKamar(rs.getString("nomor_kamar"));
                return mhs;
            }
        }
    }

    public int getTotalKamar() throws SQLException {
        return getIntScalar("SELECT COUNT(*) FROM kamar");
    }

    public int getTotalKapasitas() throws SQLException {
        return getIntScalar("SELECT COALESCE(SUM(kapasitas), 0) FROM kamar");
    }

    public int getTotalPenghuniTerisi() throws SQLException {
        return getIntScalar(
                "SELECT COUNT(*) FROM users WHERE nomor_kamar IS NOT NULL AND role = 'MAHASISWA'");
    }

    public int getJumlahKamarPenuh() throws SQLException {
        String sql = "SELECT COUNT(*) FROM ("
                + "SELECT k.kode_gedung, k.nomor_kamar FROM kamar k "
                + "LEFT JOIN users u ON u.kode_gedung = k.kode_gedung "
                + "AND u.nomor_kamar = k.nomor_kamar AND u.role = 'MAHASISWA' "
                + "GROUP BY k.kode_gedung, k.nomor_kamar, k.kapasitas "
                + "HAVING COUNT(u.nomor_induk) >= k.kapasitas) AS kamar_penuh";
        return getIntScalar(sql);
    }

    private int getIntScalar(String sql) throws SQLException {
        try (Connection conn = KoneksiDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public void alokasikanKamar(String nomorInduk, String namaGedung, String nomorKamar,
            Date tanggalCheckin) throws KamarPenuhException, SQLException {

        Connection conn = null;
        try {
            conn = KoneksiDB.getConnection();
            conn.setAutoCommit(false);

            String kodeGedung;
            int kapasitas;
            String statusKamar;
            String sqlKamar = "SELECT k.kode_gedung, k.kapasitas, k.status_kamar "
                    + "FROM kamar k JOIN gedung g ON g.kode_gedung = k.kode_gedung "
                    + "WHERE k.nomor_kamar = ? AND (g.nama_gedung = ? OR k.kode_gedung = ?) "
                    + "FOR UPDATE";
            try (PreparedStatement ps = conn.prepareStatement(sqlKamar)) {
                ps.setString(1, nomorKamar);
                ps.setString(2, namaGedung);
                ps.setString(3, namaGedung);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        throw new SQLException(
                                "Kamar " + nomorKamar + " di " + namaGedung + " tidak ditemukan.");
                    }
                    kodeGedung = rs.getString("kode_gedung");
                    kapasitas = rs.getInt("kapasitas");
                    statusKamar = rs.getString("status_kamar");
                }
            }

            if ("PERBAIKAN".equalsIgnoreCase(statusKamar)) {
                conn.rollback();
                throw new SQLException("Kamar " + nomorKamar + " sedang dalam perbaikan.");
            }

            int terisi;
            String sqlHitung = "SELECT COUNT(*) FROM users "
                    + "WHERE kode_gedung = ? AND nomor_kamar = ? AND role = 'MAHASISWA'";
            try (PreparedStatement ps = conn.prepareStatement(sqlHitung)) {
                ps.setString(1, kodeGedung);
                ps.setString(2, nomorKamar);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    terisi = rs.getInt(1);
                }
            }

            if (terisi >= kapasitas) {
                conn.rollback();
                throw new KamarPenuhException(
                        "Kamar " + nomorKamar + " sudah penuh (" + terisi + "/" + kapasitas + ").");
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE users SET kode_gedung = ?, nomor_kamar = ? WHERE nomor_induk = ?")) {
                ps.setString(1, kodeGedung);
                ps.setString(2, nomorKamar);
                ps.setString(3, nomorInduk);
                if (ps.executeUpdate() == 0) {
                    conn.rollback();
                    throw new SQLException("User dengan nomor induk " + nomorInduk + " tidak terupdate.");
                }
            }

            int terisiBaru = terisi + 1;
            String statusBaru = terisiBaru >= kapasitas ? "PENUH" : "TERSEDIA";
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE kamar SET terisi = ?, status_kamar = ? "
                            + "WHERE kode_gedung = ? AND nomor_kamar = ?")) {
                ps.setInt(1, terisiBaru);
                ps.setString(2, statusBaru);
                ps.setString(3, kodeGedung);
                ps.setString(4, nomorKamar);
                ps.executeUpdate();
            }

            conn.commit();
        } catch (SQLException | KamarPenuhException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }
}
