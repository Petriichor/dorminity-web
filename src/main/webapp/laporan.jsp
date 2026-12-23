<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.dorminity.model.Laporan" %>
<%@ page import="com.dorminity.model.LaporanGedung" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%!
    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
    private static String tiket(int nomor) {
        return String.format("#%03d", nomor);
    }
%>
<%
    Boolean isMahasiswaObj = (Boolean) request.getAttribute("isMahasiswa");
    boolean isMahasiswa = (isMahasiswaObj != null && isMahasiswaObj);

    List<Laporan> daftarLaporan = (List<Laporan>) request.getAttribute("daftarLaporan");
    List<Laporan> daftarDiproses = (List<Laporan>) request.getAttribute("daftarDiproses");
    Map<Integer, String> tanggalPerTiket = (Map<Integer, String>) request.getAttribute("tanggalPerTiket");
    String kamarSaya = (String) request.getAttribute("kamarSaya");

    Integer jMenunggu = (Integer) request.getAttribute("jumlahMenunggu");
    Integer jDiproses = (Integer) request.getAttribute("jumlahDiproses");
    Integer jSelesai = (Integer) request.getAttribute("jumlahSelesai");
    Integer tiketTerakhir = (Integer) request.getAttribute("nomorTiketTerakhir");
    int menunggu = (jMenunggu != null) ? jMenunggu : 0;
    int diproses = (jDiproses != null) ? jDiproses : 0;
    int selesai = (jSelesai != null) ? jSelesai : 0;
    int nomorTerakhir = (tiketTerakhir != null) ? tiketTerakhir : 0;

    String successMessage = (String) request.getAttribute("successMessage");
    String errorMessage = (String) request.getAttribute("errorMessage");

    String previewQuery = (request.getParameter("previewRole") != null)
            ? "?previewRole=" + esc(request.getParameter("previewRole")) : "";
    String subtitle = isMahasiswa ? "Pelaporan &amp; Pelacakan Perbaikan Fasilitas Asrama"
                                  : "Antrean &amp; Status Perbaikan Fasilitas Asrama";
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dorminity - Laporan Kerusakan</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/style.css" rel="stylesheet">
</head>
<body>

    <jsp:include page="/WEB-INF/components/sidebar.jsp">
        <jsp:param name="activeMenu" value="laporan" />
    </jsp:include>

    <div class="main-wrapper">
        <jsp:include page="/WEB-INF/components/header.jsp">
            <jsp:param name="pageTitle" value="Laporan Kerusakan Fasilitas" />
            <jsp:param name="pageSubtitle" value="<%= subtitle %>" />
        </jsp:include>

        <main class="p-4">
            <% if (successMessage != null) { %>
                <div class="alert alert-success border-0 d-flex align-items-center gap-2 mb-4" style="border-radius: 10px;">
                    <i class="bi bi-check-circle-fill fs-5"></i>
                    <div><%= esc(successMessage) %></div>
                </div>
            <% } %>
            <% if (errorMessage != null) { %>
                <div class="alert alert-danger border-0 d-flex align-items-center gap-2 mb-4" style="border-radius: 10px;">
                    <i class="bi bi-x-circle-fill fs-5"></i>
                    <div><%= esc(errorMessage) %></div>
                </div>
            <% } %>

            <!-- Kartu KPI -->
            <div class="row g-3 mb-4">
                <div class="col-md-4">
                    <div class="card-dorminity p-4 h-100">
                        <div class="text-gray-muted small fw-semibold mb-1"><%= isMahasiswa ? "Menunggu" : "Menunggu Perbaikan" %></div>
                        <div class="fs-3 fw-bold text-maroon"><%= menunggu %> Laporan</div>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="card-dorminity p-4 h-100">
                        <div class="text-gray-muted small fw-semibold mb-1"><%= isMahasiswa ? "Diproses" : "Sedang Diproses" %></div>
                        <div class="fs-3 fw-bold"><%= diproses %> Laporan</div>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="card-dorminity p-4 h-100">
                        <% if (isMahasiswa) { %>
                        <div class="text-gray-muted small fw-semibold mb-1">Selesai</div>
                        <div class="fs-3 fw-bold"><%= selesai %> Laporan</div>
                        <% } else { %>
                        <div class="text-gray-muted small fw-semibold mb-1">Nomor Tiket Terakhir</div>
                        <div class="fs-3 fw-bold"><%= tiket(nomorTerakhir) %></div>
                        <% } %>
                    </div>
                </div>
            </div>

            <% if (isMahasiswa) { %>
            <!-- ================= TAMPILAN MAHASISWA ================= -->
            <div class="row g-4">
                <div class="col-lg-4">
                    <div class="card-dorminity p-4">
                        <h5 class="fw-bold text-maroon mb-3">Buat Laporan Baru</h5>
                        <form action="${pageContext.request.contextPath}/laporan<%= previewQuery %>" method="post">
                            <input type="hidden" name="action" value="buat">

                            <div class="mb-3">
                                <label class="form-label small fw-semibold text-gray-muted">Jenis Laporan</label>
                                <select class="form-select" name="jenis" id="jenisSelect" onchange="toggleJenis()" required>
                                    <option value="LAPORAN_KAMAR">Kerusakan di Kamar Saya</option>
                                    <option value="LAPORAN_GEDUNG">Fasilitas Gedung (area umum)</option>
                                </select>
                            </div>

                            <div class="mb-3" id="blokKamar">
                                <label class="form-label small fw-semibold text-gray-muted">Kamar</label>
                                <input type="text" class="form-control" readonly
                                       value="<%= (kamarSaya != null) ? esc(kamarSaya) : "Belum terdaftar di kamar" %>">
                            </div>

                            <div class="mb-3 d-none" id="blokGedung">
                                <label class="form-label small fw-semibold text-gray-muted">Lokasi Fasilitas</label>
                                <input type="text" class="form-control" name="lokasiFasilitas" id="lokasiFasilitas"
                                       maxlength="100" placeholder="Contoh: Selasar Lantai 2, Dapur Bersama">
                            </div>

                            <div class="mb-3">
                                <label class="form-label small fw-semibold text-gray-muted">Deskripsi Kerusakan</label>
                                <textarea class="form-control" name="deskripsi" rows="4" required
                                          placeholder="Jelaskan kerusakan yang terjadi"></textarea>
                            </div>

                            <button type="submit" class="btn btn-maroon w-100">Kirim Laporan</button>
                        </form>
                    </div>
                </div>

                <div class="col-lg-8">
                    <div class="card-dorminity p-4">
                        <h5 class="fw-bold text-maroon mb-3">Riwayat Laporan Saya</h5>
                        <div class="table-responsive">
                            <table class="table table-dorminity align-middle mb-0">
                                <thead>
                                    <tr>
                                        <th>Tiket</th>
                                        <th>Jenis</th>
                                        <th>Lokasi</th>
                                        <th>Deskripsi</th>
                                        <th>Status</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <%
                                        if (daftarLaporan != null && !daftarLaporan.isEmpty()) {
                                            for (Laporan item : daftarLaporan) {
                                                String status = item.getStatus();
                                                String pillStyle = "background-color: #FEF3C7; color: #92400E;";
                                                if ("Diproses".equals(status)) {
                                                    pillStyle = "background-color: #DBEAFE; color: #1E40AF;";
                                                } else if ("Selesai".equals(status)) {
                                                    pillStyle = "background-color: #DCFCE7; color: #166534;";
                                                }
                                    %>
                                    <tr>
                                        <td class="text-maroon fw-bold"><%= tiket(item.getNomorTiket()) %></td>
                                        <td><%= (item instanceof LaporanGedung) ? "Fasilitas Gedung" : "Kamar" %></td>
                                        <td class="text-maroon"><%= esc(item.getLokasi()) %></td>
                                        <td><%= esc(item.getDeskripsi()) %></td>
                                        <td>
                                            <span class="badge rounded-pill px-3 py-1 fw-semibold" style="<%= pillStyle %>"><%= status %></span>
                                        </td>
                                    </tr>
                                    <%
                                            }
                                        } else {
                                    %>
                                    <tr>
                                        <td colspan="5" class="text-center text-gray-muted py-4">Belum ada laporan kerusakan.</td>
                                    </tr>
                                    <% } %>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>
            </div>

            <% } else { %>
            <!-- ================= TAMPILAN PETUGAS ================= -->
            <div class="row g-4">
                <div class="col-lg-8">
                    <div class="card-dorminity p-4 h-100">
                        <div class="d-flex justify-content-between align-items-start mb-3 gap-3">
                            <div>
                                <h5 class="fw-bold text-maroon mb-0">Antrean Perbaikan</h5>
                                <div class="text-gray-muted small">Fasilitas gedung didahulukan, lalu nomor tiket terkecil</div>
                            </div>
                            <form action="${pageContext.request.contextPath}/laporan<%= previewQuery %>" method="post">
                                <input type="hidden" name="action" value="ambilBerikutnya">
                                <button type="submit" class="btn btn-maroon text-nowrap">Ambil Laporan Berikutnya</button>
                            </form>
                        </div>
                        <div class="table-responsive">
                            <table class="table table-dorminity align-middle mb-0">
                                <thead>
                                    <tr>
                                        <th>#</th>
                                        <th>Tiket</th>
                                        <th>Jenis</th>
                                        <th>Lokasi</th>
                                        <th>Deskripsi</th>
                                        <th>Status</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <%
                                        if (daftarLaporan != null && !daftarLaporan.isEmpty()) {
                                            int urut = 0;
                                            for (Laporan item : daftarLaporan) {
                                                urut++;
                                                boolean isGedung = (item instanceof LaporanGedung);
                                    %>
                                    <tr>
                                        <td class="text-gray-muted"><%= urut %></td>
                                        <td class="text-maroon fw-bold"><%= tiket(item.getNomorTiket()) %></td>
                                        <td>
                                            <% if (isGedung) { %>
                                            <span class="badge rounded-pill px-3 py-1 fw-semibold" style="background-color: #333333; color: #FFFFFF;">Fasilitas Gedung</span>
                                            <% } else { %>
                                            <span class="badge rounded-pill px-3 py-1 fw-semibold" style="background-color: #F1F1F1; color: #333333;">Kamar</span>
                                            <% } %>
                                        </td>
                                        <td class="text-maroon"><%= esc(item.getLokasi()) %></td>
                                        <td><%= esc(item.getDeskripsi()) %></td>
                                        <td>
                                            <span class="badge rounded-pill px-3 py-1 fw-semibold" style="background-color: #FEF3C7; color: #92400E;">Menunggu</span>
                                        </td>
                                    </tr>
                                    <%
                                            }
                                        } else {
                                    %>
                                    <tr>
                                        <td colspan="6" class="text-center text-gray-muted py-4">Antrean kosong, tidak ada laporan yang menunggu.</td>
                                    </tr>
                                    <% } %>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>

                <div class="col-lg-4">
                    <%
                        if (daftarDiproses != null && !daftarDiproses.isEmpty()) {
                            for (Laporan item : daftarDiproses) {
                                String tgl = (tanggalPerTiket != null && tanggalPerTiket.get(item.getNomorTiket()) != null)
                                        ? tanggalPerTiket.get(item.getNomorTiket()) : "-";
                    %>
                    <div class="card-dorminity p-4 mb-3">
                        <div class="d-flex justify-content-between align-items-center mb-2">
                            <h5 class="fw-bold text-maroon mb-0">Sedang Diproses</h5>
                            <span class="badge rounded-pill px-3 py-1 fw-semibold" style="background-color: #DBEAFE; color: #1E40AF;">Diproses</span>
                        </div>
                        <div class="text-gray-muted small">Tiket</div>
                        <div class="fs-2 fw-bold text-maroon mb-2"><%= tiket(item.getNomorTiket()) %></div>

                        <div class="d-flex justify-content-between border-bottom py-2">
                            <span class="text-gray-muted">Jenis</span>
                            <span class="fw-semibold"><%= (item instanceof LaporanGedung) ? "Fasilitas Gedung" : "Kamar" %></span>
                        </div>
                        <div class="d-flex justify-content-between border-bottom py-2">
                            <span class="text-gray-muted">Lokasi</span>
                            <span class="fw-semibold text-end"><%= esc(item.getLokasi()) %></span>
                        </div>
                        <div class="d-flex justify-content-between border-bottom py-2">
                            <span class="text-gray-muted">Dilaporkan</span>
                            <span class="fw-semibold"><%= esc(tgl) %></span>
                        </div>
                        <div class="py-2">
                            <div class="text-gray-muted">Deskripsi</div>
                            <div class="fw-semibold"><%= esc(item.getDeskripsi()) %></div>
                        </div>

                        <div class="text-maroon fw-semibold small mt-2 mb-1">Ubah Status</div>
                        <div class="d-flex rounded p-1 mb-3" style="background-color: #F1F3F6;">
                            <span class="flex-fill text-center small py-1 text-gray-muted">Menunggu</span>
                            <span class="flex-fill text-center small py-1 rounded fw-semibold text-white" style="background-color: #A52015;">Diproses</span>
                            <span class="flex-fill text-center small py-1 text-gray-muted">Selesai</span>
                        </div>

                        <form action="${pageContext.request.contextPath}/laporan<%= previewQuery %>" method="post">
                            <input type="hidden" name="action" value="ubahStatus">
                            <input type="hidden" name="nomorTiket" value="<%= item.getNomorTiket() %>">
                            <input type="hidden" name="statusBaru" value="Selesai">
                            <button type="submit" class="btn btn-charcoal w-100">Tandai Selesai</button>
                        </form>
                    </div>
                    <%
                            }
                        } else {
                    %>
                    <div class="card-dorminity p-4">
                        <h5 class="fw-bold text-maroon mb-2">Sedang Diproses</h5>
                        <div class="text-gray-muted">Belum ada laporan yang sedang Anda tangani. Klik "Ambil Laporan Berikutnya" untuk memulai.</div>
                    </div>
                    <% } %>
                </div>
            </div>
            <% } %>
        </main>
    </div>

    <% if (isMahasiswa) { %>
    <script>
        function toggleJenis() {
            var gedung = document.getElementById("jenisSelect").value === "LAPORAN_GEDUNG";
            document.getElementById("blokKamar").classList.toggle("d-none", gedung);
            document.getElementById("blokGedung").classList.toggle("d-none", !gedung);
            document.getElementById("lokasiFasilitas").required = gedung;
        }
    </script>
    <% } %>
</body>
</html>
