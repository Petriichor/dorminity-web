package com.dorminity.dao;

import com.dorminity.exception.LaporanInvalidException;
import com.dorminity.model.Laporan;
import com.dorminity.model.LaporanGedung;
import com.dorminity.model.LaporanKamar;
import com.dorminity.util.KoneksiDB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO fitur Pelaporan Kerusakan. Satu-satunya kelas fitur ini yang bicara ke tabel `laporan`.
 * Objek dibentuk dengan constructor kosong + setter, supaya counter static dan antrean
 * di kelas Laporan tidak ikut terpengaruh (database adalah sumber data utamanya).
 */
public class LaporanDAO {

    private static final String SQL_INSERT_KAMAR =
            "INSERT INTO laporan (nim_pelapor, jenis_laporan, kode_gedung, nomor_kamar, lokasi_detail, deskripsi) "
          + "VALUES (?, 'LAPORAN_KAMAR', (SELECT kode_gedung FROM kamar WHERE nomor_kamar = ?), ?, ?, ?)";

    private static final String SQL_INSERT_GEDUNG =
            "INSERT INTO laporan (nim_pelapor, jenis_laporan, kode_gedung, nomor_kamar, lokasi_detail, deskripsi) "
          + "VALUES (?, 'LAPORAN_GEDUNG', (SELECT kode_gedung FROM users WHERE nomor_induk = ?), NULL, ?, ?)";

    private static final String SQL_SEMUA =
            "SELECT id_laporan, jenis_laporan, nomor_kamar, lokasi_detail, deskripsi, status_laporan "
          + "FROM laporan "
          + "ORDER BY CASE status_laporan WHEN 'MENUNGGU' THEN 1 WHEN 'DIPROSES' THEN 2 ELSE 3 END, "
          + "(jenis_laporan = 'LAPORAN_GEDUNG') DESC, id_laporan ASC";

    private static final String SQL_ANTREAN =
            "SELECT id_laporan, jenis_laporan, nomor_kamar, lokasi_detail, deskripsi, status_laporan "
          + "FROM laporan WHERE status_laporan = 'MENUNGGU' "
          + "ORDER BY (jenis_laporan = 'LAPORAN_GEDUNG') DESC, id_laporan ASC";

    private static final String SQL_DIPROSES_PETUGAS =
            "SELECT id_laporan, jenis_laporan, nomor_kamar, lokasi_detail, deskripsi, status_laporan "
          + "FROM laporan WHERE status_laporan = 'DIPROSES' AND ditangani_oleh = ? ORDER BY id_laporan ASC";

    private static final String SQL_AMBIL_BERIKUTNYA =
            "SELECT id_laporan FROM laporan WHERE status_laporan = 'MENUNGGU' "
          + "ORDER BY (jenis_laporan = 'LAPORAN_GEDUNG') DESC, id_laporan ASC LIMIT 1 FOR UPDATE";

    private static final String SQL_TANGGAL =
            "SELECT id_laporan, DATE(tanggal_lapor) AS tanggal FROM laporan";

    private static final String SQL_JUMLAH_STATUS =
            "SELECT status_laporan, COUNT(*) AS jumlah FROM laporan GROUP BY status_laporan";

    private static final String SQL_TIKET_TERAKHIR =
            "SELECT COALESCE(MAX(id_laporan), 0) FROM laporan";

    private static final String SQL_BY_NIM =
            "SELECT id_laporan, jenis_laporan, nomor_kamar, lokasi_detail, deskripsi, status_laporan "
          + "FROM laporan WHERE nim_pelapor = ? ORDER BY id_laporan DESC";

    private static final String SQL_PELAPOR =
            "SELECT l.id_laporan, u.nama, l.nim_pelapor "
          + "FROM laporan l JOIN users u ON u.nomor_induk = l.nim_pelapor";

    private static final String SQL_KAMAR_MAHASISWA =
            "SELECT nomor_kamar FROM users WHERE nomor_induk = ? AND role = 'MAHASISWA'";

    private static final String SQL_PROSES =
            "UPDATE laporan SET status_laporan = 'DIPROSES', ditangani_oleh = ? "
          + "WHERE id_laporan = ? AND status_laporan = 'MENUNGGU'";

    private static final String SQL_SELESAI =
            "UPDATE laporan SET status_laporan = 'SELESAI' "
          + "WHERE id_laporan = ? AND status_laporan = 'DIPROSES'";

    /**
     * Menyimpan laporan baru dan mengembalikan nomor tiket (id_laporan) yang dibuat database.
     * Status awal otomatis MENUNGGU.
     *
     * @throws LaporanInvalidException jika deskripsi atau lokasi kosong
     */
    public int insertLaporan(String nimPelapor, Laporan laporan) throws SQLException, LaporanInvalidException {
        if (laporan.getDeskripsi() == null || laporan.getDeskripsi().trim().isEmpty()) {
            throw new LaporanInvalidException("Deskripsi laporan tidak boleh kosong");
        }
        String deskripsi = laporan.getDeskripsi().trim();

        try (Connection conn = KoneksiDB.getConnection()) {
            PreparedStatement ps;
            if (laporan instanceof LaporanKamar) {
                String nomorKamar = ((LaporanKamar) laporan).getNomorKamar();
                if (nomorKamar == null || nomorKamar.trim().isEmpty()) {
                    throw new LaporanInvalidException(
                            "Anda belum terdaftar di kamar mana pun, gunakan laporan fasilitas gedung");
                }
                ps = conn.prepareStatement(SQL_INSERT_KAMAR, Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, nimPelapor);
                ps.setString(2, nomorKamar);
                ps.setString(3, nomorKamar);
                ps.setString(4, "Kamar " + nomorKamar);
                ps.setString(5, deskripsi);
            } else if (laporan instanceof LaporanGedung) {
                String lokasi = ((LaporanGedung) laporan).getLokasiFasilitas();
                if (lokasi == null || lokasi.trim().isEmpty()) {
                    throw new LaporanInvalidException("Lokasi fasilitas tidak boleh kosong");
                }
                ps = conn.prepareStatement(SQL_INSERT_GEDUNG, Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, nimPelapor);
                ps.setString(2, nimPelapor);
                ps.setString(3, lokasi.trim());
                ps.setString(4, deskripsi);
            } else {
                throw new LaporanInvalidException("Jenis laporan tidak dikenal");
            }

            try (PreparedStatement stmt = ps) {
                stmt.executeUpdate();
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        int id = keys.getInt(1);
                        laporan.setNomorTiket(id);
                        return id;
                    }
                }
            }
        }
        return 0;
    }

    /** Semua laporan untuk petugas: Menunggu dulu (gedung lebih dulu, lalu nomor tiket), lalu Diproses, lalu Selesai. */
    public List<Laporan> getSemuaLaporan() throws SQLException {
        List<Laporan> daftar = new ArrayList<>();
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SEMUA);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(mapRow(rs));
            }
        }
        return daftar;
    }

    /** Laporan milik satu mahasiswa, yang terbaru di atas. */
    public List<Laporan> getLaporanByNim(String nim) throws SQLException {
        List<Laporan> daftar = new ArrayList<>();
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_BY_NIM)) {
            ps.setString(1, nim);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(mapRow(rs));
                }
            }
        }
        return daftar;
    }

    /** Peta nomor tiket ke "Nama (NIM)" pelapor, untuk ditampilkan di tabel petugas. */
    public Map<Integer, String> getPelaporPerTiket() throws SQLException {
        Map<Integer, String> peta = new HashMap<>();
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_PELAPOR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                peta.put(rs.getInt("id_laporan"), rs.getString("nama") + " (" + rs.getString("nim_pelapor") + ")");
            }
        }
        return peta;
    }

    /** Nomor kamar mahasiswa, atau null jika belum punya kamar. */
    public String findNomorKamar(String nim) throws SQLException {
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_KAMAR_MAHASISWA)) {
            ps.setString(1, nim);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("nomor_kamar");
                }
            }
        }
        return null;
    }

    /**
     * Mengubah status perbaikan. Urutan wajib: Menunggu -> Diproses -> Selesai.
     *
     * @param statusBaru   "Diproses" atau "Selesai"
     * @param nipPetugas   nomor induk petugas yang menangani (dipakai saat "Diproses")
     * @return true jika status berubah, false jika tiket tidak ada atau urutannya tidak sah
     */
    public boolean updateStatusPerbaikan(int nomorTiket, String statusBaru, String nipPetugas) throws SQLException {
        try (Connection conn = KoneksiDB.getConnection()) {
            if ("Diproses".equals(statusBaru)) {
                try (PreparedStatement ps = conn.prepareStatement(SQL_PROSES)) {
                    ps.setString(1, nipPetugas);
                    ps.setInt(2, nomorTiket);
                    return ps.executeUpdate() > 0;
                }
            } else if ("Selesai".equals(statusBaru)) {
                try (PreparedStatement ps = conn.prepareStatement(SQL_SELESAI)) {
                    ps.setInt(1, nomorTiket);
                    return ps.executeUpdate() > 0;
                }
            }
        }
        return false;
    }

    /** Antrean perbaikan: hanya tiket Menunggu, gedung lebih dulu lalu nomor tiket terkecil. */
    public List<Laporan> getAntreanMenunggu() throws SQLException {
        List<Laporan> daftar = new ArrayList<>();
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_ANTREAN);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(mapRow(rs));
            }
        }
        return daftar;
    }

    /** Tiket berstatus Diproses yang sedang ditangani petugas ini. */
    public List<Laporan> getSedangDiproses(String nipPetugas) throws SQLException {
        List<Laporan> daftar = new ArrayList<>();
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_DIPROSES_PETUGAS)) {
            ps.setString(1, nipPetugas);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(mapRow(rs));
                }
            }
        }
        return daftar;
    }

    /**
     * Padanan ambilLaporanBerikutnya() di class Laporan, tetapi membaca antrean dari database:
     * gedung didahulukan, lalu nomor tiket terkecil. Tiket langsung menjadi Diproses.
     *
     * @return nomor tiket yang diambil, atau 0 jika antrean kosong
     */
    public int ambilLaporanBerikutnya(String nipPetugas) throws SQLException {
        try (Connection conn = KoneksiDB.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int id = 0;
                try (PreparedStatement ps = conn.prepareStatement(SQL_AMBIL_BERIKUTNYA);
                     ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        id = rs.getInt(1);
                    }
                }
                if (id > 0) {
                    try (PreparedStatement ps = conn.prepareStatement(SQL_PROSES)) {
                        ps.setString(1, nipPetugas);
                        ps.setInt(2, id);
                        ps.executeUpdate();
                    }
                }
                conn.commit();
                return id;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    /** Peta nomor tiket ke tanggal laporan dibuat (yyyy-MM-dd). */
    public Map<Integer, String> getTanggalPerTiket() throws SQLException {
        Map<Integer, String> peta = new HashMap<>();
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_TANGGAL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                peta.put(rs.getInt("id_laporan"), rs.getString("tanggal"));
            }
        }
        return peta;
    }

    /** Jumlah tiket per status, kunci: "Menunggu", "Diproses", "Selesai". */
    public Map<String, Integer> getJumlahPerStatus() throws SQLException {
        Map<String, Integer> jumlah = new HashMap<>();
        jumlah.put("Menunggu", 0);
        jumlah.put("Diproses", 0);
        jumlah.put("Selesai", 0);
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_JUMLAH_STATUS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                jumlah.put(formatStatus(rs.getString("status_laporan")), rs.getInt("jumlah"));
            }
        }
        return jumlah;
    }

    /** Nomor tiket terbesar yang pernah dibuat, 0 jika belum ada laporan. */
    public int getNomorTiketTerakhir() throws SQLException {
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_TIKET_TERAKHIR);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Laporan mapRow(ResultSet rs) throws SQLException {
        Laporan laporan;
        if ("LAPORAN_GEDUNG".equals(rs.getString("jenis_laporan"))) {
            LaporanGedung gedung = new LaporanGedung();
            gedung.setLokasiFasilitas(rs.getString("lokasi_detail"));
            laporan = gedung;
        } else {
            LaporanKamar kamar = new LaporanKamar();
            kamar.setNomorKamar(rs.getString("nomor_kamar"));
            laporan = kamar;
        }
        laporan.setNomorTiket(rs.getInt("id_laporan"));
        laporan.setDeskripsi(rs.getString("deskripsi"));
        laporan.setStatus(formatStatus(rs.getString("status_laporan")));
        return laporan;
    }

    /** MENUNGGU -> "Menunggu", sesuai penulisan status di class Laporan. */
    private String formatStatus(String statusDb) {
        if (statusDb == null || statusDb.isEmpty()) {
            return "";
        }
        return statusDb.substring(0, 1).toUpperCase() + statusDb.substring(1).toLowerCase();
    }
}
