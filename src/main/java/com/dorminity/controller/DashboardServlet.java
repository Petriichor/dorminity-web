package com.dorminity.servlet;

import com.dorminity.dao.DashboardDAO;
import com.dorminity.model.HelpDesk;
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
import java.util.ArrayList;
import java.util.List;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private final DashboardDAO dashboardDAO = new DashboardDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        Object obj = (session == null) ? null : session.getAttribute("userLogin");
        if (!(obj instanceof User)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        User user = (User) obj;

        // Tiap kartu: {label, nilai, ikon bootstrap-icons}
        List<String[]> kartu = new ArrayList<>();
        try {
            if (user instanceof Mahasiswa) {
                Mahasiswa m = (Mahasiswa) user;
                kartu.add(new String[]{"Nomor Kamar", teks(m.getNomorKamar()), "bi-door-closed"});
                kartu.add(new String[]{"Gedung", teks(m.getGedung()), "bi-building"});
                kartu.add(new String[]{"Izin Menunggu",
                        String.valueOf(dashboardDAO.hitungIzinMenunggu(m.getNi())), "bi-file-earmark-check"});
                kartu.add(new String[]{"Laporan Dibuat",
                        String.valueOf(dashboardDAO.hitungLaporanDibuat(m.getNi())), "bi-tools"});
            } else if (user instanceof SeniorResident) {
                SeniorResident sr = (SeniorResident) user;
                kartu.add(new String[]{"Blok Tanggung Jawab", teks(sr.getBlokTanggungJawab()), "bi-geo-alt"});
                kartu.add(new String[]{"Mahasiswa Binaan",
                        String.valueOf(sr.getJumlahMahasiswaBinaan()), "bi-people"});
                kartu.add(new String[]{"Pengajuan Menunggu",
                        String.valueOf(dashboardDAO.hitungPengajuanMenunggu()), "bi-hourglass-split"});
                kartu.add(new String[]{"Laporan Terbuka",
                        String.valueOf(dashboardDAO.hitungLaporanTerbuka()), "bi-tools"});
            } else if (user instanceof HelpDesk) {
                HelpDesk hd = (HelpDesk) user;
                kartu.add(new String[]{"Shift Kerja", teks(hd.getShiftKerja()), "bi-clock"});
                kartu.add(new String[]{"Kamar Terisi",
                        String.valueOf(dashboardDAO.hitungKamarTerisi()), "bi-building"});
                kartu.add(new String[]{"Pengajuan Hari Ini",
                        String.valueOf(dashboardDAO.hitungPengajuanHariIni()), "bi-file-earmark-check"});
                kartu.add(new String[]{"Laporan Belum Ditangani",
                        String.valueOf(dashboardDAO.hitungLaporanBelumDitangani()), "bi-tools"});
            }
        } catch (SQLException e) {
            getServletContext().log("Gagal memuat statistik dashboard", e);
            kartu.clear();
            request.setAttribute("errorDb", "Data ringkasan belum bisa dimuat. Periksa koneksi database.");
        }

        request.setAttribute("kartu", kartu);
        request.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(request, response);
    }

    private String teks(String s) {
        return (s == null || s.isEmpty()) ? "-" : s;
    }
}
