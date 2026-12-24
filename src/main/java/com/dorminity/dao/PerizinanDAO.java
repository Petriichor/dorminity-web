package com.dorminity.dao;

import com.dorminity.model.Izin;
import com.dorminity.model.IzinKeluarMalam;
import com.dorminity.model.IzinPulangKampung;
import com.dorminity.model.Mahasiswa;
import com.dorminity.util.KoneksiDB;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Types;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class PerizinanDAO {

    private static final String SELECT_IZIN =
            "SELECT p.id_izin, p.nim_mahasiswa, u.nama, u.nomor_kamar, p.jenis_izin, p.alasan, p.tujuan, "
          + "p.tanggal_mulai, p.tanggal_selesai, p.jam_kembali, p.status_izin "
          + "FROM perizinan p JOIN users u ON u.nomor_induk = p.nim_mahasiswa ";

    /** Nama mahasiswa dan kamar untuk akun tertentu, atau null jika bukan Mahasiswa. */
    public Mahasiswa findMahasiswaByNim(String nim) throws SQLException {
        return new DisiplinDAO().findMahasiswaByNim(nim);
    }

    /** Semua pengajuan; yang masih MENUNGGU tampil paling atas. */
    public List<Izin> getSemuaIzin() throws SQLException {
        String sql = SELECT_IZIN
                + "ORDER BY (p.status_izin = 'MENUNGGU') DESC, p.created_at DESC, p.id_izin DESC";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return petakan(rs);
        }
    }

    public List<Izin> getIzinByNim(String nim) throws SQLException {
        String sql = SELECT_IZIN
                + "WHERE p.nim_mahasiswa = ? ORDER BY p.created_at DESC, p.id_izin DESC";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nim);
            try (ResultSet rs = ps.executeQuery()) {
                return petakan(rs);
            }
        }
    }

    public void insertIzin(Izin izin) throws SQLException {
        String sql = "INSERT INTO perizinan "
                + "(nim_mahasiswa, jenis_izin, alasan, tujuan, tanggal_mulai, tanggal_selesai, jam_kembali) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, izin.getMahasiswa().getNim());
            ps.setString(3, izin.getAlasan());
            ps.setDate(5, Date.valueOf(izin.getTanggalKeluar()));
            ps.setDate(6, Date.valueOf(izin.getTanggalKembali()));

            if (izin instanceof IzinKeluarMalam) {
                IzinKeluarMalam malam = (IzinKeluarMalam) izin;
                ps.setString(2, "KELUAR_MALAM");
                ps.setString(4, malam.getLokasiTujuan());
                ps.setTime(7, Time.valueOf(LocalTime.parse(malam.getJamKembali())));
            } else {
                ps.setString(2, "PULANG_KAMPUNG");
                ps.setString(4, ((IzinPulangKampung) izin).getAlamatTujuan());
                ps.setNull(7, Types.TIME);
            }
            ps.executeUpdate();
        }
    }

    /**
     * Mengubah status pengajuan yang masih MENUNGGU.
     * @return false jika pengajuan tidak ada atau sudah pernah diproses
     */
    public boolean updateStatus(int idIzin, String status, String nomorIndukSR) throws SQLException {
        String sql = "UPDATE perizinan SET status_izin = ?, approved_by = ? "
                + "WHERE id_izin = ? AND status_izin = 'MENUNGGU'";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, nomorIndukSR);
            ps.setInt(3, idIzin);
            return ps.executeUpdate() == 1;
        }
    }

    private List<Izin> petakan(ResultSet rs) throws SQLException {
        List<Izin> daftar = new ArrayList<>();
        while (rs.next()) {
            Izin izin;
            if ("KELUAR_MALAM".equals(rs.getString("jenis_izin"))) {
                IzinKeluarMalam malam = new IzinKeluarMalam();
                malam.setLokasiTujuan(rs.getString("tujuan"));
                Time jam = rs.getTime("jam_kembali");
                malam.setJamKembali(jam != null ? jam.toLocalTime().toString() : null);
                izin = malam;
            } else {
                IzinPulangKampung pulang = new IzinPulangKampung();
                pulang.setAlamatTujuan(rs.getString("tujuan"));
                pulang.setTanggalPulang(rs.getString("tanggal_mulai"));
                pulang.setTanggalKembaliAsrama(rs.getString("tanggal_selesai"));
                izin = pulang;
            }

            Mahasiswa mhs = new Mahasiswa();
            mhs.setNim(rs.getString("nim_mahasiswa"));
            mhs.setNama(rs.getString("nama"));
            mhs.setNomorKamar(rs.getString("nomor_kamar"));

            izin.setIdIzin(String.valueOf(rs.getInt("id_izin")));
            izin.setMahasiswa(mhs);
            izin.setAlasan(rs.getString("alasan"));
            izin.setTanggalKeluar(rs.getString("tanggal_mulai"));
            izin.setTanggalKembali(rs.getString("tanggal_selesai"));
            izin.setStatus(rs.getString("status_izin"));
            daftar.add(izin);
        }
        return daftar;
    }
}
