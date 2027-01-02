package com.dorminity.controller;

import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import com.dorminity.dao.GedungKamarDAO;
import com.dorminity.exception.KamarPenuhException;
import com.dorminity.model.Mahasiswa;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/gedung-kamar")
public class GedungKamarServlet extends HttpServlet {

    private GedungKamarDAO dao;

    @Override
    public void init() {
        this.dao = new GedungKamarDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userLogin") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        response.setCharacterEncoding("UTF-8");

        try {
            String filterGedung = request.getParameter("gedung");
            if (filterGedung != null) {
                filterGedung = filterGedung.trim();
            }

            request.setAttribute("selectedGedung", filterGedung);
            request.setAttribute("listKamar", dao.getDaftarKamar(filterGedung));
            request.setAttribute("listKamarSemua", dao.getDaftarKamar("Semua"));
            request.setAttribute("listGedung", dao.getNamaGedungList());
            request.setAttribute("totalKamar", dao.getTotalKamar());
            request.setAttribute("totalKapasitas", dao.getTotalKapasitas());
            request.setAttribute("totalPenghuni", dao.getTotalPenghuniTerisi());
            request.setAttribute("jumlahKamarPenuh", dao.getJumlahKamarPenuh());

            Object flash = session.getAttribute("flashMessage");
            if (flash != null) {
                request.setAttribute("flashMessage", flash.toString());
                request.setAttribute("flashType", session.getAttribute("flashType"));
                session.removeAttribute("flashMessage");
                session.removeAttribute("flashType");
            }

            RequestDispatcher rd = request.getRequestDispatcher("/gedung-kamar.jsp");
            if (!response.isCommitted()) {
                rd.forward(request, response);
            }
        } catch (SQLException e) {
            log("Gagal memuat data gedung & kamar", e);
            if (!response.isCommitted()) {
                response.reset();
                throw new ServletException("Gagal memuat data gedung & kamar", e);
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userLogin") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        Object user = session.getAttribute("userLogin");
        Object sessionRole = session.getAttribute("userRole");

        boolean isHelpDesk =
                (sessionRole != null && "HelpDesk".equalsIgnoreCase(sessionRole.toString().trim()))
                || (user != null && "HelpDesk".equalsIgnoreCase(user.getClass().getSimpleName()))
                || "HelpDesk".equalsIgnoreCase(getRole(user).trim());

        if (!isHelpDesk) {
            setFlash(session, "danger", "Fitur alokasi kamar khusus HelpDesk.");
            response.sendRedirect(request.getContextPath() + "/gedung-kamar");
            return;
        }

        String nim = trim(request.getParameter("nim"));
        String nama = trim(request.getParameter("nama"));
        String namaGedung = trim(request.getParameter("gedung"));
        String nomorKamar = trim(request.getParameter("nomorKamar"));
        String tgl = trim(request.getParameter("tanggalCheckin"));

        try {
            if (nim.isEmpty() || namaGedung.isEmpty() || nomorKamar.isEmpty()) {
                throw new IllegalArgumentException("NIM, Gedung, dan Nomor Kamar wajib diisi.");
            }

            Date tanggalCheckin;
            try {
                tanggalCheckin = Date.valueOf(LocalDate.parse(tgl));
            } catch (DateTimeParseException | NullPointerException ex) {
                throw new IllegalArgumentException("Format tanggal check-in tidak valid.");
            }

            Mahasiswa mhs = dao.getMahasiswaByNim(nim);
            if (mhs == null) {
                throw new IllegalArgumentException("NIM " + nim + " tidak terdaftar sebagai mahasiswa.");
            }

            // Validasi gender mahasiswa terhadap jenis gedung
            String jenisGedung = dao.getJenisGedung(namaGedung);
            if (jenisGedung == null) {
                throw new IllegalArgumentException("Gedung " + namaGedung + " tidak ditemukan.");
            }

            String jk = mhs.getJenisKelamin() == null ? "" : mhs.getJenisKelamin().trim().toUpperCase();
            String jg = jenisGedung.trim().toUpperCase();

            boolean isGedungPutra = "L".equals(jg) || "PUTRA".equals(jg) || "PRIA".equals(jg);
            boolean isGedungPutri = "P".equals(jg) || "PUTRI".equals(jg) || "WANITA".equals(jg);

            boolean isMhsLaki = "L".equals(jk) || "LAKI-LAKI".equals(jk) || "MALE".equals(jk) || "PRIA".equals(jk);
            boolean isMhsPerempuan = "P".equals(jk) || "PEREMPUAN".equals(jk) || "FEMALE".equals(jk) || "WANITA".equals(jk);

            if ((isGedungPutra && !isMhsLaki) || (isGedungPutri && !isMhsPerempuan)) {
                throw new IllegalArgumentException(
                        "Jenis kelamin mahasiswa tidak sesuai dengan ketentuan " + namaGedung + ".");
            }

            dao.alokasikanKamar(nim, namaGedung, nomorKamar, tanggalCheckin);
            setFlash(session, "success",
                    "Kamar " + nomorKamar + " (" + namaGedung + ") berhasil dialokasikan untuk " + mhs.getNama() + ".");

        } catch (KamarPenuhException e) {
            setFlash(session, "danger", "Alokasi gagal: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            setFlash(session, "warning", e.getMessage());
        } catch (SQLException e) {
            setFlash(session, "danger", "Terjadi kesalahan database: " + e.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/gedung-kamar");
    }

    private String getRole(Object user) {
        if (user == null) {
            return "";
        }
        if (user instanceof String) {
            return (String) user;
        }
        String[] candidateMethods = {"getRole", "getPeran", "getRoleName", "getUserRole"};
        for (String methodName : candidateMethods) {
            try {
                Object role = user.getClass().getMethod(methodName).invoke(user);
                if (role != null) {
                    return role.toString();
                }
            } catch (ReflectiveOperationException ignored) {
                // Coba nama method berikutnya
            }
        }
        return "";
    }

    private String trim(String s) {
        return s == null ? "" : s.trim();
    }

    private void setFlash(HttpSession session, String type, String message) {
        session.setAttribute("flashMessage", message);
        session.setAttribute("flashType", type);
    }
}
