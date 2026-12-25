package com.dorminity.controller;

import com.dorminity.dao.LaporanDAO;
import com.dorminity.exception.LaporanInvalidException;
import com.dorminity.model.Laporan;
import com.dorminity.model.LaporanGedung;
import com.dorminity.model.LaporanKamar;
import com.dorminity.model.Mahasiswa;
import com.dorminity.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@WebServlet("/laporan")
public class LaporanServlet extends HttpServlet {

    private static final String FLASH = "laporanFlash";
    private static final String DEMO_NIM_MAHASISWA = "103052400101"; // Raka Mahendra (PUTRA-1-101)
    private static final String DEMO_NIP_PETUGAS = "SR001";          // Fallback jika LoginServlet belum digabung

    private final LaporanDAO laporanDAO = new LaporanDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User userLogin = ambilUserLogin(request);
        boolean isMahasiswa = isMahasiswa(userLogin, request);
        String nim = isMahasiswa ? ambilNim(userLogin) : null;

        ambilFlash(request);

        try {
            if (isMahasiswa) {
                List<Laporan> daftar = laporanDAO.getLaporanByNim(nim);
                request.setAttribute("kamarSaya", laporanDAO.findNomorKamar(nim));
                request.setAttribute("daftarLaporan", daftar);

                int menunggu = 0;
                int diproses = 0;
                int selesai = 0;
                for (Laporan l : daftar) {
                    if ("Menunggu".equals(l.getStatus())) {
                        menunggu++;
                    } else if ("Diproses".equals(l.getStatus())) {
                        diproses++;
                    } else if ("Selesai".equals(l.getStatus())) {
                        selesai++;
                    }
                }
                request.setAttribute("jumlahMenunggu", menunggu);
                request.setAttribute("jumlahDiproses", diproses);
                request.setAttribute("jumlahSelesai", selesai);
            } else {
                String nip = (userLogin != null) ? userLogin.getNi() : DEMO_NIP_PETUGAS;
                Map<String, Integer> jumlah = laporanDAO.getJumlahPerStatus();
                request.setAttribute("daftarLaporan", laporanDAO.getAntreanMenunggu());
                request.setAttribute("daftarDiproses", laporanDAO.getSedangDiproses(nip));
                request.setAttribute("tanggalPerTiket", laporanDAO.getTanggalPerTiket());
                request.setAttribute("jumlahMenunggu", jumlah.get("Menunggu"));
                request.setAttribute("jumlahDiproses", jumlah.get("Diproses"));
                request.setAttribute("nomorTiketTerakhir", laporanDAO.getNomorTiketTerakhir());
            }
        } catch (SQLException e) {
            request.setAttribute("errorMessage", "Koneksi database bermasalah: " + e.getMessage());
        }

        request.setAttribute("isMahasiswa", isMahasiswa);
        request.getRequestDispatcher("/laporan.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        User userLogin = ambilUserLogin(request);
        boolean isMahasiswa = isMahasiswa(userLogin, request);
        String action = request.getParameter("action");

        if ("buat".equals(action)) {
            if (isMahasiswa) {
                buatLaporan(request, ambilNim(userLogin));
            } else {
                flash(request, "errorMessage", "Hanya mahasiswa yang dapat membuat laporan kerusakan.");
            }
        } else if ("ambilBerikutnya".equals(action)) {
            if (!isMahasiswa) {
                ambilBerikutnya(request, userLogin);
            } else {
                flash(request, "errorMessage", "Hanya petugas yang dapat mengambil laporan.");
            }
        } else if ("ubahStatus".equals(action)) {
            if (!isMahasiswa) {
                ubahStatus(request, userLogin);
            } else {
                flash(request, "errorMessage", "Hanya petugas yang dapat mengubah status perbaikan.");
            }
        }

        response.sendRedirect(request.getContextPath() + "/laporan" + queryPreview(userLogin, request));
    }

    private void buatLaporan(HttpServletRequest request, String nim) {
        String jenis = request.getParameter("jenis");
        String deskripsi = request.getParameter("deskripsi");

        try {
            Laporan laporan;
            if ("LAPORAN_KAMAR".equals(jenis)) {
                LaporanKamar kamar = new LaporanKamar();
                kamar.setNomorKamar(laporanDAO.findNomorKamar(nim));
                laporan = kamar;
            } else if ("LAPORAN_GEDUNG".equals(jenis)) {
                LaporanGedung gedung = new LaporanGedung();
                gedung.setLokasiFasilitas(request.getParameter("lokasiFasilitas"));
                laporan = gedung;
            } else {
                throw new LaporanInvalidException("Jenis laporan tidak valid");
            }
            laporan.setDeskripsi(deskripsi);

            int nomorTiket = laporanDAO.insertLaporan(nim, laporan);
            flash(request, "successMessage", "Laporan berhasil dikirim dengan nomor tiket #" + nomorTiket + ".");
        } catch (LaporanInvalidException e) {
            flash(request, "errorMessage", e.getMessage());
        } catch (SQLException e) {
            flash(request, "errorMessage", "Gagal memproses database: " + e.getMessage());
        }
    }

    private void ambilBerikutnya(HttpServletRequest request, User userLogin) {
        String nip = (userLogin != null) ? userLogin.getNi() : DEMO_NIP_PETUGAS;
        try {
            int nomorTiket = laporanDAO.ambilLaporanBerikutnya(nip);
            if (nomorTiket > 0) {
                flash(request, "successMessage", String.format("Tiket #%03d diambil dan kini berstatus Diproses.", nomorTiket));
            } else {
                flash(request, "errorMessage", "Antrean perbaikan kosong, tidak ada laporan yang menunggu.");
            }
        } catch (SQLException e) {
            flash(request, "errorMessage", "Gagal memproses database: " + e.getMessage());
        }
    }

    private void ubahStatus(HttpServletRequest request, User userLogin) {
        String statusBaru = request.getParameter("statusBaru");
        String nip = (userLogin != null) ? userLogin.getNi() : DEMO_NIP_PETUGAS;

        try {
            int nomorTiket = Integer.parseInt(request.getParameter("nomorTiket"));
            boolean berhasil = laporanDAO.updateStatusPerbaikan(nomorTiket, statusBaru, nip);
            if (berhasil) {
                flash(request, "successMessage", "Status tiket #" + String.format("%03d", nomorTiket) + " diubah menjadi " + statusBaru + ".");
            } else {
                flash(request, "errorMessage", "Status tiket #" + nomorTiket
                        + " tidak dapat diubah. Urutannya harus Menunggu, Diproses, lalu Selesai.");
            }
        } catch (NumberFormatException e) {
            flash(request, "errorMessage", "Nomor tiket tidak valid.");
        } catch (SQLException e) {
            flash(request, "errorMessage", "Gagal memproses database: " + e.getMessage());
        }
    }

    private User ambilUserLogin(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return (session != null) ? (User) session.getAttribute("userLogin") : null;
    }

    /** Tanpa login: ?previewRole=mahasiswa untuk tes tampilan mahasiswa, selain itu dianggap petugas. */
    private boolean isMahasiswa(User userLogin, HttpServletRequest request) {
        if (userLogin != null) {
            return userLogin instanceof Mahasiswa;
        }
        return "mahasiswa".equalsIgnoreCase(request.getParameter("previewRole"));
    }

    private String ambilNim(User userLogin) {
        return (userLogin != null) ? userLogin.getNi() : DEMO_NIM_MAHASISWA;
    }

    private String queryPreview(User userLogin, HttpServletRequest request) {
        if (userLogin == null && "mahasiswa".equalsIgnoreCase(request.getParameter("previewRole"))) {
            return "?previewRole=mahasiswa";
        }
        return "";
    }

    /** Pesan disimpan di session lalu redirect, supaya refresh halaman tidak mengirim ulang form. */
    private void flash(HttpServletRequest request, String jenisPesan, String pesan) {
        request.getSession(true).setAttribute(FLASH, new String[]{jenisPesan, pesan});
    }

    private void ambilFlash(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return;
        }
        String[] pesan = (String[]) session.getAttribute(FLASH);
        if (pesan != null) {
            session.removeAttribute(FLASH);
            request.setAttribute(pesan[0], pesan[1]);
        }
    }
}
