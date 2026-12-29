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
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Map;

@WebServlet("/kedisiplinan")
public class DisiplinServlet extends HttpServlet {

    private final DisiplinDAO disiplinDAO = new DisiplinDAO();
    // Batas maksimal 50 poin; default poin manual: Berat +25, Ringan +10
    private final AturanPoin aturanDefault = new AturanPoin(50, 25, 10);

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        User userLogin = (session != null) ? (User) session.getAttribute("userLogin") : null;

        boolean isMahasiswa = (userLogin instanceof Mahasiswa);
        if (userLogin == null && "mahasiswa".equalsIgnoreCase(request.getParameter("previewRole"))) {
            isMahasiswa = true;
        }

        String targetNim;
        if (userLogin instanceof Mahasiswa) {
            targetNim = ((Mahasiswa) userLogin).getNim();
        } else {
            // Default kosong — tidak membuka data mahasiswa mana pun sebelum NIM dicari
            targetNim = trimSafe(request.getParameter("nim"));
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

        String nimMahasiswa = trimSafe(request.getParameter("nimMahasiswa"));
        String kodeAturan = trimSafe(request.getParameter("kodeAturan"));
        String namaManual = trimSafe(request.getParameter("namaManual"));
        String kategoriManual = trimSafe(request.getParameter("kategoriManual"));
        String poinManualStr = trimSafe(request.getParameter("poinManual"));
        String tanggalKejadian = trimSafe(request.getParameter("tanggalKejadian"));
        String sanksiPilihan = trimSafe(request.getParameter("sanksiSosialPilihan"));
        String sanksiManual = trimSafe(request.getParameter("sanksiSosialManual"));

        String pencatatNip = "SR001"; // Fallback demo jika getter nip/ni User belum diseragamkan

        // Validasi input dasar
        if (nimMahasiswa.isEmpty() || kodeAturan.isEmpty() || tanggalKejadian.isEmpty()) {
            forwardError(request, response, nimMahasiswa,
                    "NIM mahasiswa, jenis pelanggaran, dan tanggal kejadian wajib diisi.");
            return;
        }

        try {
            LocalDate.parse(tanggalKejadian);
        } catch (DateTimeParseException e) {
            forwardError(request, response, nimMahasiswa, "Format tanggal kejadian tidak valid.");
            return;
        }

        try {
            Mahasiswa targetMhs = disiplinDAO.findMahasiswaByNim(nimMahasiswa);
            if (targetMhs == null) {
                forwardError(request, response, nimMahasiswa,
                        "NIM " + nimMahasiswa + " tidak ditemukan atau bukan Mahasiswa.");
                return;
            }

            String kodeAturanDb = null;
            String namaFinal;
            String kategoriFinal;
            int poinFinal;
            String sanksiDefault = "";

            if ("LAINNYA".equalsIgnoreCase(kodeAturan)) {
                if (namaManual.isEmpty()) {
                    forwardError(request, response, nimMahasiswa,
                            "Nama pelanggaran wajib diisi untuk kategori Lainnya.");
                    return;
                }
                if (!"RINGAN".equalsIgnoreCase(kategoriManual) && !"BERAT".equalsIgnoreCase(kategoriManual)) {
                    forwardError(request, response, nimMahasiswa,
                            "Setiap pelanggaran manual wajib dikategorikan sebagai Ringan atau Berat.");
                    return;
                }

                namaFinal = namaManual;
                kategoriFinal = kategoriManual.toUpperCase();

                if (poinManualStr.isEmpty()) {
                    poinFinal = "BERAT".equals(kategoriFinal)
                            ? aturanDefault.getBobotPelanggaranBerat()
                            : aturanDefault.getBobotPelanggaranRingan();
                } else {
                    try {
                        poinFinal = Integer.parseInt(poinManualStr);
                    } catch (NumberFormatException e) {
                        forwardError(request, response, nimMahasiswa, "Bobot poin harus berupa angka bulat.");
                        return;
                    }
                    if (poinFinal < 1 || poinFinal > 100) {
                        forwardError(request, response, nimMahasiswa, "Bobot poin manual harus antara 1 sampai 100.");
                        return;
                    }
                }
            } else {
                Map<String, Object> aturan = disiplinDAO.cariAturanByKode(kodeAturan);
                if (aturan == null) {
                    forwardError(request, response, nimMahasiswa,
                            "Aturan pelanggaran dengan kode " + kodeAturan + " tidak ditemukan.");
                    return;
                }

                kodeAturanDb = (String) aturan.get("kodeAturan");
                namaFinal = (String) aturan.get("namaPelanggaran");
                kategoriFinal = ((String) aturan.get("kategori")).toUpperCase();
                poinFinal = (int) aturan.get("poin");
                Object defObj = aturan.get("sanksiDefault");
                sanksiDefault = (defObj != null) ? defObj.toString().trim() : "";
            }

            ArrayList<CatatanDisiplin> riwayatSebelum = disiplinDAO.getRiwayatByNim(nimMahasiswa);
            SistemKedisiplinan.getDataPelanggaran().put(nimMahasiswa, riwayatSebelum);
            SistemKedisiplinan sistem = new SistemKedisiplinan(targetMhs, aturanDefault);

            CatatanDisiplin catatanBaru;
            boolean isBerat = "BERAT".equalsIgnoreCase(kategoriFinal);

            if (!isBerat) {
                String sanksiFinal;
                if ("CUSTOM".equalsIgnoreCase(sanksiPilihan)) {
                    if (sanksiManual.isEmpty()) {
                        forwardError(request, response, nimMahasiswa,
                                "Silakan isi deskripsi sanksi sosial manual.");
                        return;
                    }
                    sanksiFinal = sanksiManual;
                } else if (!sanksiPilihan.isEmpty()) {
                    sanksiFinal = sanksiPilihan;
                } else {
                    sanksiFinal = !sanksiDefault.isEmpty() ? sanksiDefault : "Membersihkan area koridor lantai";
                }

                PelanggaranRingan pr = new PelanggaranRingan();
                pr.setNamaPelanggaran(namaFinal);
                pr.setTanggal(tanggalKejadian);
                pr.setPoin(poinFinal);
                pr.setSanksiSosial(sanksiFinal);
                catatanBaru = pr;
            } else {
                PelanggaranBerat pb = new PelanggaranBerat();
                pb.setNamaPelanggaran(namaFinal);
                pb.setTanggal(tanggalKejadian);
                pb.setPoin(poinFinal);
                pb.setLaporOrtu(true);
                catatanBaru = pb;
            }

            disiplinDAO.insertPelanggaran(nimMahasiswa, pencatatNip, kodeAturanDb, catatanBaru);

            if (isBerat) {
                request.setAttribute("notifOrtuMessage",
                        "Pelanggaran berat terdeteksi: notifikasi laporan otomatis telah dikirim kepada orang tua "
                        + targetMhs.getNama() + " (" + nimMahasiswa + ").");
            }

            try {
                sistem.catatPelanggaran(catatanBaru);
                request.setAttribute("successMessage",
                        "Catatan pelanggaran berhasil disimpan (" + kategoriFinal + ", +" + poinFinal
                        + " poin). Status saat ini: " + sistem.cekStatusSanksi());
            } catch (BatasPoinTerlampauiException e) {
                request.setAttribute("warningMessage", e.getMessage());
            }

        } catch (SQLException e) {
            request.setAttribute("errorMessage", "Gagal memproses database: " + e.getMessage());
        }

        muatDataKedisiplinan(request, nimMahasiswa, false);
        request.getRequestDispatcher("/kedisiplinan.jsp").forward(request, response);
    }

    private void forwardError(HttpServletRequest request, HttpServletResponse response, String nim, String msg)
            throws ServletException, IOException {
        request.setAttribute("errorMessage", msg);
        muatDataKedisiplinan(request, trimSafe(nim), false);
        request.getRequestDispatcher("/kedisiplinan.jsp").forward(request, response);
    }

    private String trimSafe(String value) {
        return (value != null) ? value.trim() : "";
    }

    private void muatDataKedisiplinan(HttpServletRequest request, String nim, boolean isMahasiswa) {
        String nimBersih = trimSafe(nim);
        try {
            request.setAttribute("isMahasiswa", isMahasiswa);
            request.setAttribute("searchedNim", nimBersih);
            request.setAttribute("daftarAturan", disiplinDAO.getDaftarReferensiAturan());

            // Tampilan awal tanpa NIM terpilih: jangan query atau tampilkan error
            if (nimBersih.isEmpty()) {
                return;
            }

            Mahasiswa targetMhs = disiplinDAO.findMahasiswaByNim(nimBersih);
            if (targetMhs == null) {
                if (request.getAttribute("errorMessage") == null) {
                    request.setAttribute("errorMessage", "Data mahasiswa dengan NIM " + nimBersih + " tidak ditemukan.");
                }
                return;
            }

            ArrayList<CatatanDisiplin> daftarDariDb = disiplinDAO.getRiwayatByNim(nimBersih);
            SistemKedisiplinan.getDataPelanggaran().put(nimBersih, daftarDariDb);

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