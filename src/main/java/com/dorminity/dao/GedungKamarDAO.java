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

/**
 * DAO fitur Gedung & Kamar.
 *
 * ASUMSI SKEMA dorminity.sql (sesuaikan dengan file SQL terbaru jika berbeda):
 *   gedung         (nama_gedung VARCHAR PK, jenis_gedung CHAR(1))      -- 'L' = putra, 'P' = putri
 *   kamar          (nomor_kamar VARCHAR PK, nama_gedung VARCHAR FK,
 *                   kapasitas INT, status VARCHAR)                     -- 'Tersedia' / 'Perbaikan'
 *   mahasiswa      (nim VARCHAR PK, nama VARCHAR, jenis_kelamin VARCHAR,
 *                   nomor_kamar VARCHAR NULL)                          -- NULL = belum dialokasi
 *   penghuni_kamar (nim VARCHAR PK/FK, nomor_kamar VARCHAR,
 *                   nama_gedung VARCHAR, tanggal_checkin DATE)
 */
public class GedungKamarDAO {

    public List<KamarView> getDaftarKamar(String filterGedung) throws SQLException {
        List<KamarView> list = new ArrayList<KamarView>();
        StringBuilder sql = new StringBuilder(
                "SELECT k.nomor_kamar, k.nama_gedung, k.kapasitas, k.status, "
                        + "COUNT(m.nim) AS terisi, "
                        + "GROUP_CONCAT(m.nama ORDER BY m.nama SEPARATOR ', ') AS penghuni "
                        + "FROM kamar k "
                        + "LEFT JOIN mahasiswa m ON m.nomor_kamar = k.nomor_kamar ");
        boolean filter = filterGedung != null && !filterGedung.isEmpty() && !"Semua".equalsIgnoreCase(filterGedung);
        if (filter) {
            sql.append("WHERE k.nama_gedung = ? ");
        }
        sql.append("GROUP BY k.nomor_kamar, k.nama_gedung, k.kapasitas, k.status "
                + "ORDER BY k.nama_gedung, k.nomor_kamar");

        try (Connection conn = KoneksiDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (filter) {
                ps.setString(1, filterGedung);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String penghuni = rs.getString("penghuni");
                    list.add(new KamarView(
                            rs.getString("nomor_kamar"),
                            rs.getString("nama_gedung"),
                            rs.getInt("kapasitas"),
                            rs.getInt("terisi"),
                            rs.getString("status"),
                            penghuni == null ? "" : penghuni));
                }
            }
        }
        return list;
    }

    public List<String> getNamaGedungList() throws SQLException {
        List<String> list = new ArrayList<String>();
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

    /** @return 'L' (putra) atau 'P' (putri), null jika gedung tidak ada. */
    public String getJenisGedung(String namaGedung) throws SQLException {
        String sql = "SELECT jenis_gedung FROM gedung WHERE nama_gedung = ?";
        try (Connection conn = KoneksiDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, namaGedung);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("jenis_gedung") : null;
            }
        }
    }

    public Mahasiswa getMahasiswaByNim(String nim) throws SQLException {
        String sql = "SELECT nim, nama, jenis_kelamin, nomor_kamar FROM mahasiswa WHERE nim = ?";
        try (Connection conn = KoneksiDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nim);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new Mahasiswa(
                        rs.getString("nim"),
                        rs.getString("nama"),
                        rs.getString("jenis_kelamin"),
                        rs.getString("nomor_kamar"));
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
        return getIntScalar("SELECT COUNT(*) FROM mahasiswa WHERE nomor_kamar IS NOT NULL");
    }

    public int getJumlahKamarPenuh() throws SQLException {
        String sql = "SELECT COUNT(*) FROM ("
                + "SELECT k.nomor_kamar FROM kamar k "
                + "LEFT JOIN mahasiswa m ON m.nomor_kamar = k.nomor_kamar "
                + "GROUP BY k.nomor_kamar, k.kapasitas "
                + "HAVING COUNT(m.nim) >= k.kapasitas) AS kamar_penuh";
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

    /**
     * Alokasi kamar: verifikasi kamar + kapasitas, lalu update mahasiswa dan
     * catat riwayat penghuni. Dijalankan dalam satu transaksi.
     *
     * @throws KamarPenuhException jika kamar sudah penuh
     * @throws SQLException jika kamar tidak ditemukan / sedang perbaikan / error DB
     */
    public void alokasikanKamar(String nim, String namaGedung, String nomorKamar,
            Date tanggalCheckin) throws KamarPenuhException, SQLException {

        Connection conn = null;
        try {
            conn = KoneksiDB.getConnection();
            conn.setAutoCommit(false);

            int kapasitas;
            String statusKamar;
            String sqlKamar = "SELECT kapasitas, status FROM kamar WHERE nomor_kamar = ? AND nama_gedung = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlKamar)) {
                ps.setString(1, nomorKamar);
                ps.setString(2, namaGedung);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        throw new SQLException("Kamar " + nomorKamar + " di " + namaGedung + " tidak ditemukan.");
                    }
                    kapasitas = rs.getInt("kapasitas");
                    statusKamar = rs.getString("status");
                }
            }

            if ("Perbaikan".equalsIgnoreCase(statusKamar)) {
                conn.rollback();
                throw new SQLException("Kamar " + nomorKamar + " sedang dalam perbaikan.");
            }

            int terisi;
            String sqlHitung = "SELECT COUNT(*) FROM mahasiswa WHERE nomor_kamar = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlHitung)) {
                ps.setString(1, nomorKamar);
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
                    "UPDATE mahasiswa SET nomor_kamar = ? WHERE nim = ?")) {
                ps.setString(1, nomorKamar);
                ps.setString(2, nim);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO penghuni_kamar (nim, nomor_kamar, nama_gedung, tanggal_checkin) "
                            + "VALUES (?, ?, ?, ?)")) {
                ps.setString(1, nim);
                ps.setString(2, nomorKamar);
                ps.setString(3, namaGedung);
                ps.setDate(4, tanggalCheckin);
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
