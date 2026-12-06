package com.dorminity.controller;

import com.dorminity.dao.DisiplinDAO;
import com.dorminity.exception.BatasPoinTerlampauiException;
import com.dorminity.model.AturanPoin;
import com.dorminity.model.CatatanDisiplin;
import com.dorminity.model.Mahasiswa;
import com.dorminity.model.PelanggaranBerat;
import com.dorminity.model.PelanggaranRingan;
import com.dorminity.model.RiwayatPelanggaran;
import com.dorminity.model.SistemKedisiplinan;
import com.dorminity.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;

@WebServlet("/kedisiplinan")
public class DisiplinServlet extends HttpServlet {

    private final DisiplinDAO disiplinDAO = new DisiplinDAO();
    // Batas maksimal 50 poin, Pelanggaran Berat +25 poin, Pelanggaran Ringan +10 poin
    private final AturanPoin aturanDefault = new AturanPoin(50, 25, 10);

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        User userLogin = (session != null) ? (User) session.getAttribute("userLogin") : null;

        boolean isMahasiswa = (userLogin instanceof Mahasiswa);
        // Dukungan parameter ?previewRole=mahasiswa untuk tes tampilan sebelum LoginServlet selesai
        if (userLogin == null && "mahasiswa".equalsIgnoreCase(request.getParameter("previewRole"))) {
            isMahasiswa = true;
        }

        String targetNim;
        if (userLogin instanceof Mahasiswa) {
            targetNim = ((Mahasiswa) userLogin).getNim();
        } else {
            targetNim = request.getParameter("nim");
            if (targetNim == null || targetNim.trim().isEmpty()) {
                targetNim = "103052400102"; // Default akun demo (Budi Santoso - 35 poin)
            } else {
                targetNim = targetNim.trim();
            }
        }

        muatDataKedisiplinan(request, targetNim, isMahasiswa);
        request.getRequestDispatcher("/kedisiplinan.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);
        User userLogin = (session != null) ? (User) session.getAttribute("userLogin") : null;

        if (userLogin instanceof Mahasiswa) {
            response.sendRedirect(request.getContextPath() + "/kedisiplinan");
            return;
        }

        String nimMahasiswa = request.getParameter("nimMahasiswa");
        String namaPelanggaran = request.getParameter("namaPelanggaran");
        String tanggalKejadian = request.getParameter("tanggalKejadian");
        String kategori = request.getParameter("kategori");
        String sanksiSosial = request.getParameter("sanksiSosial");
        boolean wajibLaporOrtu = (request.getParameter("wajibLaporOrtu") != null);

        if (nimMahasiswa != null) nimMahasiswa = nimMahasiswa.trim();
        String pencatatNip = "SR001"; // Fallback demo jika AuthServlet belum digabung

        try {
            Mahasiswa targetMhs = disiplinDAO.findMahasiswaByNim(nimMahasiswa);
            if (targetMhs == null) {
                request.setAttribute("errorMessage", "NIM " + nimMahasiswa + " tidak ditemukan atau bukan Mahasiswa.");
                muatDataKedisiplinan(request, nimMahasiswa, false);
                request.getRequestDispatcher("/kedisiplinan.jsp").forward(request, response);
                return;
            }

            // Sinkronkan data riwayat dari MySQL ke SistemKedisiplinan sebelum pencatatan baru
            ArrayList<CatatanDisiplin> riwayatSebelum = disiplinDAO.getRiwayatByNim(nimMahasiswa);
            SistemKedisiplinan.getDataPelanggaran().put(nimMahasiswa, riwayatSebelum);
            SistemKedisiplinan sistem = new SistemKedisiplinan(targetMhs, aturanDefault);

            // Buat objek polimorfik CatatanDisiplin sesuai kategori
            CatatanDisiplin catatanBaru;
            if ("RINGAN".equalsIgnoreCase(kategori)) {
                String sanksi = (sanksiSosial != null && !sanksiSosial.trim().isEmpty())
                        ? sanksiSosial.trim() : "Membersihkan area koridor";
                catatanBaru = new PelanggaranRingan(namaPelanggaran.trim(), tanggalKejadian, sanksi, aturanDefault);
            } else {
                catatanBaru = new PelanggaranBerat(namaPelanggaran.trim(), tanggalKejadian, wajibLaporOrtu, aturanDefault);
            }

            // 1. Simpan ke database MySQL
            disiplinDAO.insertPelanggaran(nimMahasiswa, pencatatNip, catatanBaru);

            // 2. Evaluasi batas maksimal poin melalui SistemKedisiplinan
            try {
                sistem.catatPelanggaran(catatanBaru);
                request.setAttribute("successMessage",
                        "Catatan pelanggaran berhasil disimpan. Status saat ini: " + sistem.cekStatusSanksi());
            } catch (BatasPoinTerlampauiException e) {
                request.setAttribute("warningMessage", e.getMessage());
            }

        } catch (SQLException e) {
            request.setAttribute("errorMessage", "Gagal memproses database: " + e.getMessage());
        }

        muatDataKedisiplinan(request, nimMahasiswa, false);
        request.getRequestDispatcher("/kedisiplinan.jsp").forward(request, response);
    }

    private void muatDataKedisiplinan(HttpServletRequest request, String nim, boolean isMahasiswa) {
        try {
            request.setAttribute("isMahasiswa", isMahasiswa);
            request.setAttribute("searchedNim", nim);
            request.setAttribute("daftarAturan", disiplinDAO.getDaftarReferensiAturan());

            Mahasiswa targetMhs = disiplinDAO.findMahasiswaByNim(nim);
            if (targetMhs == null) {
                if (request.getAttribute("errorMessage") == null) {
                    request.setAttribute("errorMessage", "Data mahasiswa dengan NIM " + nim + " tidak ditemukan.");
                }
                return;
            }

            ArrayList<CatatanDisiplin> daftarDariDb = disiplinDAO.getRiwayatByNim(nim);
            SistemKedisiplinan.getDataPelanggaran().put(nim, daftarDariDb);

            SistemKedisiplinan sistem = new SistemKedisiplinan(targetMhs, aturanDefault);
            RiwayatPelanggaran riwayat = sistem.cetakRiwayat();

            request.setAttribute("targetMahasiswa", targetMhs);
            request.setAttribute("riwayat", riwayat);
            request.setAttribute("aturanPoin", aturanDefault);
        } catch (SQLException e) {
            request.setAttribute("errorMessage", "Koneksi database bermasalah: " + e.getMessage());
        }
    }
}