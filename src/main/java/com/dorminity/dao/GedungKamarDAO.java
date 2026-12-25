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
                "SELECT k.nomor_kamar, g.nama_gedung, k.kapasitas, "
                        + "COUNT(u.nomor_induk) AS terisi, k.status_kamar, "
                        + "GROUP_CONCAT(u.nama ORDER BY u.nama SEPARATOR ', ') AS penghuni "
                        + "FROM kamar k "
                        + "JOIN gedung g ON k.kode_gedung = g.kode_gedung "
                        + "LEFT JOIN users u ON u.nomor_kamar = k.nomor_kamar AND u.role = 'MAHASISWA' ");

        String filterVal = (filterGedung == null) ? "" : filterGedung.trim();
        boolean filter = !filterVal.isEmpty() && !"Semua".equalsIgnoreCase(filterVal);
        if (filter) {
            sql.append("WHERE g.nama_gedung = ? OR g.kode_gedung = ? ");
        }

        sql.append("GROUP BY k.nomor_kamar, g.nama_gedung, k.kapasitas, k.status_kamar "
                + "ORDER BY g.nama_gedung, k.nomor_kamar");

        try (Connection conn = KoneksiDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (filter) {
                ps.setString(1, filterVal);
                ps.setString(2, filterVal);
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
        String sql = "SELECT nama_gedung FROM gedung ORDER BY jenis_gedung, LENGTH(nama_gedung), nama_gedung";
        try (Connection conn = KoneksiDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getString("nama_gedung"));
            }
        }
        return list;
    }

    /**
     * Mengambil jenis gedung dan memetakannya ke format jenis_kelamin users.
     *
     * @param namaGedung nama gedung atau kode gedung
     * @return "L" (PUTRA), "P" (PUTRI), atau null jika gedung tidak ditemukan
     * @throws SQLException jika terjadi error database
     */
    public String getJenisGedung(String namaGedung) throws SQLException {
        String sql = "SELECT jenis_gedung FROM gedung WHERE nama_gedung = ? OR kode_gedung = ?";
        try (Connection conn = KoneksiDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, namaGedung);
            ps.setString(2, namaGedung);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                String jenis = rs.getString("jenis_gedung");
                if ("PUTRA".equalsIgnoreCase(jenis)) {
                    return "L";
                }
                if ("PUTRI".equalsIgnoreCase(jenis)) {
                    return "P";
                }
                return jenis;
            }
        }
    }

    public Mahasiswa getMahasiswaByNim(String nim) throws SQLException {
        String sql = "SELECT nomor_induk, nama, jenis_kelamin, program_studi, kode_gedung, nomor_kamar "
                + "FROM users WHERE nomor_induk = ? AND role = 'MAHASISWA'";
        try (Connection conn = KoneksiDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nim);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Mahasiswa mhs = new Mahasiswa();
                mhs.setNim(rs.getString("nomor_induk"));
                mhs.setNama(rs.getString("nama"));
                mhs.setJenisKelamin(rs.getString("jenis_kelamin"));
                mhs.setProgramStudi(rs.getString("program_studi"));
                mhs.setGedung(rs.getString("kode_gedung"));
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
        return getIntScalar("SELECT COUNT(*) FROM users WHERE role = 'MAHASISWA' AND nomor_kamar IS NOT NULL");
    }

    public int getJumlahKamarPenuh() throws SQLException {
        String sql = "SELECT COUNT(*) FROM ("
                + "SELECT k.nomor_kamar FROM kamar k "
                + "LEFT JOIN users u ON u.nomor_kamar = k.nomor_kamar AND u.role = 'MAHASISWA' "
                + "WHERE k.status_kamar <> 'PERBAIKAN' "
                + "GROUP BY k.nomor_kamar, k.kapasitas "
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

    /**
     * Alokasi kamar: verifikasi kamar, kapasitas, dan mahasiswa, lalu perbarui
     * tabel users serta kolom terisi dan status_kamar pada tabel kamar dalam satu transaksi.
     * Parameter tanggalCheckin dipertahankan agar kompatibel dengan Servlet,
     * karena skema db_dorminity tidak memiliki tabel riwayat check-in.
     *
     * @param nim nomor induk mahasiswa
     * @param namaGedung nama gedung atau kode gedung tujuan
     * @param nomorKamar nomor kamar tujuan
     * @param tanggalCheckin tanggal check-in (tidak disimpan ke DB pada skema saat ini)
     * @throws KamarPenuhException jika kamar sudah penuh
     * @throws SQLException jika kamar/mahasiswa tidak ditemukan, kamar sedang perbaikan, atau error DB
     */
    public void alokasikanKamar(String nim, String namaGedung, String nomorKamar,
            Date tanggalCheckin) throws KamarPenuhException, SQLException {

        Connection conn = null;
        try {
            conn = KoneksiDB.getConnection();
            conn.setAutoCommit(false);

            String kodeGedung;
            int kapasitas;
            String statusKamar;
            String sqlKamar = "SELECT k.kode_gedung, k.kapasitas, k.status_kamar "
                    + "FROM kamar k JOIN gedung g ON k.kode_gedung = g.kode_gedung "
                    + "WHERE k.nomor_kamar = ? AND (g.nama_gedung = ? OR g.kode_gedung = ?) "
                    + "FOR UPDATE";
            try (PreparedStatement ps = conn.prepareStatement(sqlKamar)) {
                ps.setString(1, nomorKamar);
                ps.setString(2, namaGedung);
                ps.setString(3, namaGedung);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Kamar " + nomorKamar + " di " + namaGedung + " tidak ditemukan.");
                    }
                    kodeGedung = rs.getString("kode_gedung");
                    kapasitas = rs.getInt("kapasitas");
                    statusKamar = rs.getString("status_kamar");
                }
            }

            if ("PERBAIKAN".equalsIgnoreCase(statusKamar)) {
                throw new SQLException("Kamar " + nomorKamar + " sedang dalam perbaikan.");
            }

            String kamarLama;
            String sqlMhs = "SELECT nomor_kamar FROM users WHERE nomor_induk = ? AND role = 'MAHASISWA' FOR UPDATE";
            try (PreparedStatement ps = conn.prepareStatement(sqlMhs)) {
                ps.setString(1, nim);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Mahasiswa dengan NIM " + nim + " tidak ditemukan.");
                    }
                    kamarLama = rs.getString("nomor_kamar");
                }
            }

            if (nomorKamar.equals(kamarLama)) {
                throw new SQLException("Mahasiswa " + nim + " sudah terdaftar di kamar " + nomorKamar + ".");
            }

            int terisi;
            String sqlHitung = "SELECT COUNT(*) FROM users WHERE role = 'MAHASISWA' AND nomor_kamar = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlHitung)) {
                ps.setString(1, nomorKamar);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    terisi = rs.getInt(1);
                }
            }

            if (terisi >= kapasitas) {
                throw new KamarPenuhException(
                        "Kamar " + nomorKamar + " sudah penuh (" + terisi + "/" + kapasitas + ").");
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE users SET kode_gedung = ?, nomor_kamar = ? "
                            + "WHERE nomor_induk = ? AND role = 'MAHASISWA'")) {
                ps.setString(1, kodeGedung);
                ps.setString(2, nomorKamar);
                ps.setString(3, nim);
                if (ps.executeUpdate() == 0) {
                    throw new SQLException("Gagal memperbarui data mahasiswa " + nim + ".");
                }
            }

            int terisiBaru = terisi + 1;
            String statusBaru = (terisiBaru >= kapasitas) ? "PENUH" : "TERSEDIA";
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE kamar SET terisi = ?, status_kamar = ? WHERE nomor_kamar = ?")) {
                ps.setInt(1, terisiBaru);
                ps.setString(2, statusBaru);
                ps.setString(3, nomorKamar);
                ps.executeUpdate();
            }

            // Jika mahasiswa pindah kamar, perbarui juga terisi & status kamar lama
            if (kamarLama != null && !kamarLama.isEmpty()) {
                int terisiLama = 0;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT COUNT(*) FROM users WHERE role = 'MAHASISWA' AND nomor_kamar = ?")) {
                    ps.setString(1, kamarLama);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            terisiLama = rs.getInt(1);
                        }
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE kamar SET terisi = ?, "
                                + "status_kamar = CASE "
                                + "WHEN status_kamar = 'PERBAIKAN' THEN 'PERBAIKAN' "
                                + "WHEN ? >= kapasitas THEN 'PENUH' "
                                + "ELSE 'TERSEDIA' END "
                                + "WHERE nomor_kamar = ?")) {
                    ps.setInt(1, terisiLama);
                    ps.setInt(2, terisiLama);
                    ps.setString(3, kamarLama);
                    ps.executeUpdate();
                }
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