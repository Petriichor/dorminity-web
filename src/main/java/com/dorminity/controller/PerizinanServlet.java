package com.dorminity.controller;

import com.dorminity.dao.PerizinanDAO;
import com.dorminity.exception.IzinInvalid;
import com.dorminity.model.Izin;
import com.dorminity.model.IzinKeluarMalam;
import com.dorminity.model.IzinPulangKampung;
import com.dorminity.model.Mahasiswa;
import com.dorminity.model.SeniorResident;
import com.dorminity.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

@WebServlet("/perizinan")
public class PerizinanServlet extends HttpServlet {

    // Selama LoginServlet belum digabung. WAJIB diubah ke false setelah fitur login di-merge.
    private static final boolean MODE_PREVIEW = true;
    private static final String NIM_PREVIEW = "103052400101";
    private static final String NIP_PREVIEW = "SR001";

    private final PerizinanDAO perizinanDAO = new PerizinanDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User user = ambilUser(request);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // Pesan sekali tampil dari proses POST sebelumnya
        HttpSession session = request.getSession();
        for (String key : new String[]{"successMessage", "errorMessage"}) {
            request.setAttribute(key, session.getAttribute("izin." + key));
            session.removeAttribute("izin." + key);
        }

        boolean isMahasiswa = user instanceof Mahasiswa;
        request.setAttribute("isMahasiswa", isMahasiswa);
        request.setAttribute("bisaMemproses", user instanceof SeniorResident);
        request.setAttribute("hariIni", hariIni().toString());

        try {
            request.setAttribute("daftarIzin", isMahasiswa
                    ? perizinanDAO.getIzinByNim(user.getNi())
                    : perizinanDAO.getSemuaIzin());
        } catch (SQLException e) {
            log("Gagal memuat data perizinan", e);
            request.setAttribute("daftarIzin", new ArrayList<Izin>());
            request.setAttribute("errorMessage", "Koneksi database bermasalah, data izin tidak bisa dimuat.");
        }
        request.getRequestDispatcher("/perizinan.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        User user = ambilUser(request);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String aksi = request.getParameter("aksi");
        HttpSession session = request.getSession();
        try {
            if ("ajukan".equals(aksi) && user instanceof Mahasiswa) {
                ajukan(request, (Mahasiswa) user);
                session.setAttribute("izin.successMessage", "Pengajuan izin terkirim dan menunggu persetujuan.");
            } else if (("setujui".equals(aksi) || "tolak".equals(aksi)) && user instanceof SeniorResident) {
                proses(request, (SeniorResident) user, "setujui".equals(aksi));
                session.setAttribute("izin.successMessage",
                        "setujui".equals(aksi) ? "Pengajuan disetujui." : "Pengajuan ditolak.");
            } else {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }
        } catch (IzinInvalid e) {
            session.setAttribute("izin.errorMessage", e.getMessage());
        } catch (SQLException e) {
            log("Gagal menyimpan data perizinan", e);
            session.setAttribute("izin.errorMessage", "Gagal menyimpan ke database.");
        }

        String preview = MODE_PREVIEW && user instanceof Mahasiswa && "mahasiswa".equals(request.getParameter("previewRole"))
                ? "?previewRole=mahasiswa" : "";
        response.sendRedirect(request.getContextPath() + "/perizinan" + preview);
    }

    private User ambilUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("userLogin") : null;
        if (user != null || !MODE_PREVIEW) {
            return user;
        }
        if ("mahasiswa".equalsIgnoreCase(request.getParameter("previewRole"))) {
            Mahasiswa mhs = new Mahasiswa();
            mhs.setNim(NIM_PREVIEW);
            return mhs;
        }
        SeniorResident sr = new SeniorResident();
        sr.setNi(NIP_PREVIEW);
        return sr;
    }

    private void ajukan(HttpServletRequest request, Mahasiswa mhs) throws IzinInvalid, SQLException {
        String jenis = request.getParameter("jenisIzin");
        String mulai = param(request, "tanggalMulai");
        String selesai = param(request, "tanggalSelesai");
        String alasan = param(request, "alasan");
        String tujuan = param(request, "tujuan");
        String jamKembali = param(request, "jamKembali");

        Izin izin;
        if ("KELUAR_MALAM".equals(jenis)) {
            IzinKeluarMalam malam = new IzinKeluarMalam();
            malam.setJamKeluar("-"); // tabel perizinan tidak menyimpan jam keluar
            malam.setJamKembali(jamKembali);
            malam.setLokasiTujuan(tujuan);
            izin = malam;
        } else if ("PULANG_KAMPUNG".equals(jenis)) {
            IzinPulangKampung pulang = new IzinPulangKampung();
            pulang.setTanggalPulang(mulai);
            pulang.setTanggalKembaliAsrama(selesai);
            pulang.setAlamatTujuan(tujuan);
            izin = pulang;
        } else {
            throw new IzinInvalid("Jenis izin tidak dikenal.");
        }
        izin.setMahasiswa(mhs);
        izin.setAlasan(alasan);
        izin.setTanggalKeluar(mulai);
        izin.setTanggalKembali(selesai);

        if (!izin.validasiAlasan()) {
            throw new IzinInvalid("Semua kolom wajib diisi.");
        }
        if (tujuan.length() > 150) {
            throw new IzinInvalid("Tujuan maksimal 150 karakter.");
        }
        try {
            LocalDate tglMulai = LocalDate.parse(mulai);
            if (tglMulai.isBefore(hariIni())) {
                throw new IzinInvalid("Tanggal mulai tidak boleh sudah lewat.");
            }
            if (LocalDate.parse(selesai).isBefore(tglMulai)) {
                throw new IzinInvalid("Tanggal selesai tidak boleh sebelum tanggal mulai.");
            }
            if (izin instanceof IzinKeluarMalam) {
                LocalTime.parse(jamKembali);
            }
        } catch (DateTimeParseException e) {
            throw new IzinInvalid("Format tanggal atau jam tidak valid.");
        }
        perizinanDAO.insertIzin(izin);
    }

    private void proses(HttpServletRequest request, SeniorResident sr, boolean setuju)
            throws IzinInvalid, SQLException {
        int id;
        try {
            id = Integer.parseInt(param(request, "idIzin"));
        } catch (NumberFormatException e) {
            throw new IzinInvalid("ID izin tidak valid.");
        }
        Izin izin = new IzinPulangKampung(); // hanya pembawa status untuk Approval
        if (setuju) {
            sr.approve(izin);
        } else {
            sr.reject(izin, "Ditolak Senior Resident");
        }
        if (!perizinanDAO.updateStatus(id, izin.getStatus().toUpperCase(), sr.getNi())) {
            throw new IzinInvalid("Pengajuan tidak ditemukan atau sudah diproses.");
        }
    }

    private static LocalDate hariIni() {
        return LocalDate.now(ZoneId.of("Asia/Jakarta"));
    }

    private static String param(HttpServletRequest request, String nama) {
        String nilai = request.getParameter(nama);
        return nilai == null ? "" : nilai.trim();
    }
}
