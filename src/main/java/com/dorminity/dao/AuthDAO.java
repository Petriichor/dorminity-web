package com.dorminity.dao;

import com.dorminity.exception.LoginGagalException;
import com.dorminity.model.HelpDesk;
import com.dorminity.model.Mahasiswa;
import com.dorminity.model.SeniorResident;
import com.dorminity.model.User;
import com.dorminity.util.KoneksiDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * DAO untuk autentikasi. Membaca tabel users dan mengembalikan objek
 * Mahasiswa / SeniorResident / HelpDesk sesuai kolom role.
 */
public class AuthDAO {

    private static final String SQL_LOGIN =
            "SELECT nomor_induk, nama, password, role, jenis_kelamin, program_studi, "
            + "kode_gedung, nomor_kamar, blok_tanggung_jawab, jumlah_mahasiswa_binaan, shift_kerja "
            + "FROM users WHERE nomor_induk = ?";

    /**
     * @return user yang berhasil login (password tidak ikut disimpan di objek)
     * @throws LoginGagalException jika nomor induk tidak ada atau password salah
     * @throws SQLException jika koneksi/query database bermasalah
     */
    public User login(String nomorInduk, String password) throws LoginGagalException, SQLException {
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_LOGIN)) {
            ps.setString(1, nomorInduk);
            try (ResultSet rs = ps.executeQuery()) {
                // Password dibandingkan di Java (case-sensitive); collation MySQL case-insensitive.
                if (!rs.next() || password == null || !password.equals(rs.getString("password"))) {
                    throw new LoginGagalException("Nomor induk atau password salah");
                }
                return mapUser(rs);
            }
        }
    }

    private User mapUser(ResultSet rs) throws SQLException {
        String role = rs.getString("role");
        User user;
        switch (role) {
            case "MAHASISWA": {
                Mahasiswa m = new Mahasiswa();
                m.setNomorKamar(rs.getString("nomor_kamar"));
                m.setProgramStudi(rs.getString("program_studi"));
                m.setJenisKelamin(rs.getString("jenis_kelamin"));
                m.setGedung(rs.getString("kode_gedung"));
                user = m;
                break;
            }
            case "SENIOR_RESIDENT": {
                SeniorResident sr = new SeniorResident();
                sr.setBlokTanggungJawab(rs.getString("blok_tanggung_jawab"));
                sr.setJumlahMahasiswaBinaan(rs.getInt("jumlah_mahasiswa_binaan"));
                user = sr;
                break;
            }
            case "HELPDESK": {
                HelpDesk hd = new HelpDesk();
                hd.setShiftKerja(rs.getString("shift_kerja"));
                user = hd;
                break;
            }
            default:
                throw new SQLException("Role tidak dikenal: " + role);
        }
        user.setNi(rs.getString("nomor_induk"));
        user.setNama(rs.getString("nama"));
        return user;
    }
}
