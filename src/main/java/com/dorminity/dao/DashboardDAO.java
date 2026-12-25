package com.dorminity.dao;

import com.dorminity.util.KoneksiDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * DAO untuk angka-angka ringkasan di halaman dashboard (hanya SELECT COUNT).
 */
public class DashboardDAO {

    // Mahasiswa
    public int hitungIzinMenunggu(String nomorInduk) throws SQLException {
        return hitung("SELECT COUNT(*) FROM perizinan WHERE nim_mahasiswa = ? AND status_izin = 'MENUNGGU'", nomorInduk);
    }

    public int hitungLaporanDibuat(String nomorInduk) throws SQLException {
        return hitung("SELECT COUNT(*) FROM laporan WHERE nim_pelapor = ?", nomorInduk);
    }

    // Senior Resident & HelpDesk
    public int hitungPengajuanMenunggu() throws SQLException {
        return hitung("SELECT COUNT(*) FROM perizinan WHERE status_izin = 'MENUNGGU'");
    }

    public int hitungLaporanTerbuka() throws SQLException {
        return hitung("SELECT COUNT(*) FROM laporan WHERE status_laporan <> 'SELESAI'");
    }

    // HelpDesk
    public int hitungKamarTerisi() throws SQLException {
        return hitung("SELECT COUNT(*) FROM kamar WHERE terisi > 0");
    }

    public int hitungPengajuanHariIni() throws SQLException {
        return hitung("SELECT COUNT(*) FROM perizinan WHERE DATE(created_at) = CURDATE()");
    }

    public int hitungLaporanBelumDitangani() throws SQLException {
        return hitung("SELECT COUNT(*) FROM laporan WHERE status_laporan = 'MENUNGGU'");
    }

    private int hitung(String sql, String... params) throws SQLException {
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setString(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }
}
