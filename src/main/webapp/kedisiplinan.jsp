<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.dorminity.model.Mahasiswa" %>
<%@ page import="com.dorminity.model.RiwayatPelanggaran" %>
<%@ page import="com.dorminity.model.CatatanDisiplin" %>
<%@ page import="com.dorminity.model.PelanggaranRingan" %>
<%@ page import="com.dorminity.model.PelanggaranBerat" %>
<%@ page import="java.util.List" %>
<%
    Boolean isMahasiswaObj = (Boolean) request.getAttribute("isMahasiswa");
    boolean isMahasiswa = (isMahasiswaObj != null && isMahasiswaObj);

    String searchedNim = (String) request.getAttribute("searchedNim");
    if (searchedNim == null) searchedNim = "";

    Mahasiswa targetMhs = (Mahasiswa) request.getAttribute("targetMahasiswa");
    RiwayatPelanggaran riwayat = (RiwayatPelanggaran) request.getAttribute("riwayat");
    List<String[]> daftarAturan = (List<String[]>) request.getAttribute("daftarAturan");

    String successMessage = (String) request.getAttribute("successMessage");
    String warningMessage = (String) request.getAttribute("warningMessage");
    String errorMessage = (String) request.getAttribute("errorMessage");

    int totalPoin = (riwayat != null) ? riwayat.getTotalPoin() : 0;
    String statusSanksi = (riwayat != null) ? riwayat.getStatusSanksi() : "Data Tidak Tersedia";

    String badgeClass = "bg-success-subtle text-success border border-success-subtle";
    if (totalPoin > 50) {
        badgeClass = "bg-danger text-white";
    } else if (totalPoin > 0) {
        badgeClass = "bg-warning-subtle text-dark border border-warning";
    }
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dorminity - Sistem Kedisiplinan Mahasiswa</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/style.css" rel="stylesheet">
</head>
<body>

    <jsp:include page="/WEB-INF/components/sidebar.jsp">
        <jsp:param name="activeMenu" value="kedisiplinan" />
    </jsp:include>

    <div class="main-wrapper">
        <jsp:include page="/WEB-INF/components/header.jsp">
            <jsp:param name="pageTitle" value="Sistem Kedisiplinan Mahasiswa" />
            <jsp:param name="pageSubtitle" value="Pencatatan Pelanggaran & Evaluasi Poin Asrama" />
        </jsp:include>

        <main class="p-4">
            <!-- Alert Feedback / Exception -->
            <% if (warningMessage != null) { %>
                <div class="alert border-0 text-white d-flex align-items-center gap-2 mb-4" style="background-color: #FE0000; border-radius: 10px;">
                    <i class="bi bi-exclamation-triangle-fill fs-5"></i>
                    <div><strong>Batas Poin Terlampaui!</strong> <%= warningMessage %></div>
                </div>
            <% } %>
            <% if (successMessage != null) { %>
                <div class="alert alert-success border-0 d-flex align-items-center gap-2 mb-4" style="border-radius: 10px;">
                    <i class="bi bi-check-circle-fill fs-5"></i>
                    <div><%= successMessage %></div>
                </div>
            <% } %>
            <% if (errorMessage != null) { %>
                <div class="alert alert-danger border-0 d-flex align-items-center gap-2 mb-4" style="border-radius: 10px;">
                    <i class="bi bi-x-circle-fill fs-5"></i>
                    <div><%= errorMessage %></div>
                </div>
            <% } %>

            <!-- 3 Kartu KPI Atas -->
            <div class="row g-3 mb-4">
                <div class="col-md-4">
                    <div class="card-dorminity p-4 h-100">
                        <div class="text-gray-muted small fw-semibold mb-1">NIM Mahasiswa</div>
                        <div class="fs-3 fw-bold text-maroon"><%= searchedNim %></div>
                        <% if (targetMhs != null) { %>
                            <div class="text-gray-muted small mt-1">
                                <%= targetMhs.getNama() %>
                                <%= (targetMhs.getNomorKamar() != null) ? " &bull; Kamar " + targetMhs.getNomorKamar() : "" %>
                            </div>
                        <% } %>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="card-dorminity p-4 h-100">
                        <div class="text-gray-muted small fw-semibold mb-1">Total Poin Pelanggaran</div>
                        <div class="fs-3 fw-bold text-maroon"><%= totalPoin %> Poin</div>
                        <div class="text-gray-muted small mt-1">Batas Maksimal: 50 Poin</div>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="card-dorminity p-4 h-100">
                        <div class="text-gray-muted small fw-semibold mb-2">Status Sanksi</div>
                        <span class="badge rounded-pill px-3 py-2 fw-semibold <%= badgeClass %>">
                            <%= statusSanksi %>
                        </span>
                    </div>
                </div>
            </div>

            <!-- Konten Bawah: 2 Kolom untuk SR/HelpDesk, Full-Width untuk Mahasiswa -->
            <div class="row g-4">
                <% if (!isMahasiswa) { %>
                <!-- Kiri: Form Catat Pelanggaran Baru (Khusus SR / HelpDesk) -->
                <div class="col-lg-5">
                    <div class="card-dorminity p-4 h-100">
                        <h5 class="fw-bold text-maroon mb-3">Catat Pelanggaran Baru</h5>
                        <form action="${pageContext.request.contextPath}/kedisiplinan" method="post">
                            <div class="mb-3">
                                <label class="form-label fw-semibold small">NIM Mahasiswa</label>
                                <input type="text" name="nimMahasiswa" class="form-control"
                                       value="<%= searchedNim %>" placeholder="Contoh: 103052400102" required>
                            </div>

                            <div class="mb-3">
                                <label class="form-label fw-semibold small">Nama Pelanggaran</label>
                                <input type="text" name="namaPelanggaran" list="referensiPelanggaran"
                                       class="form-control" placeholder="Pilih atau ketik pelanggaran..." required>
                                <datalist id="referensiPelanggaran">
                                    <% if (daftarAturan != null) {
                                        for (String[] a : daftarAturan) { %>
                                            <option value="<%= a[0] %>">[<%= a[1] %> +<%= a[2] %> Poin]</option>
                                    <%  }
                                    } %>
                                </datalist>
                            </div>

                            <div class="mb-3">
                                <label class="form-label fw-semibold small">Tanggal Kejadian</label>
                                <input type="date" name="tanggalKejadian" class="form-control" required>
                            </div>

                            <div class="mb-3">
                                <label class="form-label fw-semibold small">Kategori Pelanggaran</label>
                                <select name="kategori" id="kategoriSelect" class="form-select" onchange="toggleKategoriFields()">
                                    <option value="RINGAN">Pelanggaran Ringan (+10 Poin)</option>
                                    <option value="BERAT">Pelanggaran Berat (+25 Poin)</option>
                                </select>
                            </div>

                            <div class="mb-3" id="sanksiSosialGroup">
                                <label class="form-label fw-semibold small">Sanksi Sosial</label>
                                <input type="text" name="sanksiSosial" class="form-control"
                                       placeholder="Membersihkan area koridor">
                            </div>

                            <div class="form-check mb-4" id="laporOrtuGroup" style="display: none;">
                                <input class="form-check-input" type="checkbox" name="wajibLaporOrtu" id="wajibLaporOrtu" checked>
                                <label class="form-check-label small fw-semibold" for="wajibLaporOrtu">
                                    Wajib Lapor Orang Tua
                                </label>
                            </div>

                            <button type="submit" class="btn btn-maroon w-100">Simpan Catatan</button>
                        </form>
                    </div>
                </div>
                <% } %>

                <!-- Kanan (atau Penuh): Tabel Riwayat Pelanggaran -->
                <div class="<%= isMahasiswa ? "col-12" : "col-lg-7" %>">
                    <div class="card-dorminity p-4 h-100">
                        <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
                            <h5 class="fw-bold text-maroon mb-0">Riwayat Pelanggaran</h5>

                            <% if (!isMahasiswa) { %>
                            <form action="${pageContext.request.contextPath}/kedisiplinan" method="get" class="d-flex gap-2">
                                <input type="text" name="nim" class="form-control form-control-sm"
                                       placeholder="Cari NIM..." value="<%= searchedNim %>" style="width: 180px;">
                                <button type="submit" class="btn btn-charcoal btn-sm px-3">Cek</button>
                            </form>
                            <% } %>
                        </div>

                        <div class="table-responsive">
                            <table class="table table-dorminity align-middle mb-0">
                                <thead>
                                    <tr>
                                        <th>Tanggal</th>
                                        <th>Pelanggaran</th>
                                        <th>Kategori &amp; Sanksi</th>
                                        <th class="text-end">Poin</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <%
                                        List<CatatanDisiplin> daftarPelanggaran = (riwayat != null) ? riwayat.getDaftarPelanggaran() : null;
                                        if (daftarPelanggaran != null && !daftarPelanggaran.isEmpty()) {
                                            for (CatatanDisiplin item : daftarPelanggaran) {
                                                boolean isRingan = (item instanceof PelanggaranRingan);
                                                String pillStyle = isRingan
                                                        ? "background-color: #FEF3C7; color: #92400E;"
                                                        : "background-color: #FEE2E2; color: #B30000;";
                                    %>
                                    <tr>
                                        <td class="text-maroon fw-medium"><%= item.getTanggal() %></td>
                                        <td class="text-maroon"><%= item.getNamaPelanggaran() %></td>
                                        <td>
                                            <span class="badge rounded-pill px-3 py-1 fw-semibold" style="<%= pillStyle %>">
                                                <%= item.getDetailInfo() %>
                                            </span>
                                        </td>
                                        <td class="text-end fw-bold text-maroon">+<%= item.getPoin() %></td>
                                    </tr>
                                    <%
                                            }
                                        } else {
                                    %>
                                    <tr>
                                        <td colspan="4" class="text-center text-gray-muted py-4">
                                            Belum ada catatan pelanggaran untuk NIM ini.
                                        </td>
                                    </tr>
                                    <% } %>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>
            </div>
        </main>
    </div>

    <script>
        function toggleKategoriFields() {
            const kategori = document.getElementById("kategoriSelect").value;
            const sanksiGroup = document.getElementById("sanksiSosialGroup");
            const laporGroup = document.getElementById("laporOrtuGroup");

            if (kategori === "RINGAN") {
                sanksiGroup.style.display = "block";
                laporGroup.style.display = "none";
            } else {
                sanksiGroup.style.display = "none";
                laporGroup.style.display = "block";
            }
        }
    </script>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>