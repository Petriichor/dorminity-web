<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.dorminity.model.Izin" %>
<%@ page import="com.dorminity.model.IzinKeluarMalam" %>
<%@ page import="com.dorminity.model.IzinPulangKampung" %>
<%@ page import="java.util.List" %>
<%!
    private static String esc(String s) {
        if (s == null) return "-";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
%>
<%
    boolean isMahasiswa = Boolean.TRUE.equals(request.getAttribute("isMahasiswa"));
    boolean bisaMemproses = Boolean.TRUE.equals(request.getAttribute("bisaMemproses"));
    List<Izin> daftarIzin = (List<Izin>) request.getAttribute("daftarIzin");
    String hariIni = (String) request.getAttribute("hariIni");
    String successMessage = (String) request.getAttribute("successMessage");
    String errorMessage = (String) request.getAttribute("errorMessage");
    String previewRole = "mahasiswa".equals(request.getParameter("previewRole")) ? "mahasiswa" : "";

    int menunggu = 0, disetujui = 0, ditolak = 0;
    for (Izin i : daftarIzin) {
        if ("MENUNGGU".equals(i.getStatus())) menunggu++;
        else if ("DISETUJUI".equals(i.getStatus())) disetujui++;
        else ditolak++;
    }
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dorminity - Perizinan</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/style.css" rel="stylesheet">
</head>
<body>

    <jsp:include page="/WEB-INF/components/sidebar.jsp">
        <jsp:param name="activeMenu" value="perizinan" />
    </jsp:include>

    <div class="main-wrapper">
        <jsp:include page="/WEB-INF/components/header.jsp">
            <jsp:param name="pageTitle" value="Perizinan" />
            <jsp:param name="pageSubtitle" value="Izin Keluar Malam &amp; Pulang Kampung" />
        </jsp:include>

        <main class="p-4">
            <% if (successMessage != null) { %>
                <div class="alert alert-success border-0 mb-4"><i class="bi bi-check-circle-fill me-2"></i><%= esc(successMessage) %></div>
            <% } %>
            <% if (errorMessage != null) { %>
                <div class="alert alert-danger border-0 mb-4"><i class="bi bi-x-circle-fill me-2"></i><%= esc(errorMessage) %></div>
            <% } %>

            <div class="row g-3 mb-4">
                <div class="col-md-4">
                    <div class="card-dorminity p-4 h-100">
                        <div class="text-gray-muted small fw-semibold mb-1">Menunggu</div>
                        <div class="fs-3 fw-bold text-maroon"><%= menunggu %></div>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="card-dorminity p-4 h-100">
                        <div class="text-gray-muted small fw-semibold mb-1">Disetujui</div>
                        <div class="fs-3 fw-bold text-maroon"><%= disetujui %></div>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="card-dorminity p-4 h-100">
                        <div class="text-gray-muted small fw-semibold mb-1">Ditolak</div>
                        <div class="fs-3 fw-bold text-maroon"><%= ditolak %></div>
                    </div>
                </div>
            </div>

            <div class="row g-4">
                <% if (isMahasiswa) { %>
                <div class="col-xl-4">
                    <div class="card-dorminity p-4">
                        <h5 class="fw-bold text-maroon mb-3">Ajukan Izin</h5>
                        <form action="${pageContext.request.contextPath}/perizinan" method="post">
                            <input type="hidden" name="aksi" value="ajukan">
                            <input type="hidden" name="previewRole" value="<%= previewRole %>">
                            <div class="mb-3">
                                <label class="form-label fw-semibold small" for="jenisIzin">Jenis Izin</label>
                                <select name="jenisIzin" id="jenisIzin" class="form-select" onchange="toggleJam()">
                                    <option value="KELUAR_MALAM">Keluar Malam</option>
                                    <option value="PULANG_KAMPUNG">Pulang Kampung</option>
                                </select>
                            </div>
                            <div class="row g-2 mb-3">
                                <div class="col-6">
                                    <label class="form-label fw-semibold small" for="tanggalMulai">Tanggal Mulai</label>
                                    <input type="date" name="tanggalMulai" id="tanggalMulai" class="form-control" min="<%= hariIni %>" required>
                                </div>
                                <div class="col-6">
                                    <label class="form-label fw-semibold small" for="tanggalSelesai">Tanggal Selesai</label>
                                    <input type="date" name="tanggalSelesai" id="tanggalSelesai" class="form-control" min="<%= hariIni %>" required>
                                </div>
                            </div>
                            <div class="mb-3" id="jamGroup">
                                <label class="form-label fw-semibold small" for="jamKembali">Jam Kembali</label>
                                <input type="time" name="jamKembali" id="jamKembali" class="form-control" required>
                            </div>
                            <div class="mb-3">
                                <label class="form-label fw-semibold small" for="tujuan">Tujuan</label>
                                <input type="text" name="tujuan" id="tujuan" class="form-control" maxlength="150" required>
                            </div>
                            <div class="mb-4">
                                <label class="form-label fw-semibold small" for="alasan">Alasan</label>
                                <textarea name="alasan" id="alasan" class="form-control" rows="3" required></textarea>
                            </div>
                            <button type="submit" class="btn btn-maroon w-100">Kirim Pengajuan</button>
                        </form>
                    </div>
                </div>
                <% } %>

                <div class="<%= isMahasiswa ? "col-xl-8" : "col-12" %>">
                    <div class="card-dorminity p-4">
                        <h5 class="fw-bold text-maroon mb-3"><%= isMahasiswa ? "Riwayat Izin Saya" : "Daftar Pengajuan Izin" %></h5>
                        <div class="table-responsive">
                            <table class="table table-dorminity align-middle mb-0">
                                <thead>
                                    <tr>
                                        <% if (!isMahasiswa) { %><th>Mahasiswa</th><% } %>
                                        <th>Jenis</th>
                                        <th>Jadwal</th>
                                        <th>Tujuan &amp; Alasan</th>
                                        <th>Status</th>
                                        <% if (bisaMemproses) { %><th class="text-end">Aksi</th><% } %>
                                    </tr>
                                </thead>
                                <tbody>
                                <% if (daftarIzin.isEmpty()) { %>
                                    <tr><td colspan="6" class="text-center text-gray-muted py-4">Belum ada pengajuan izin.</td></tr>
                                <% } %>
                                <% for (Izin izin : daftarIzin) {
                                       boolean malam = izin instanceof IzinKeluarMalam;
                                       String tujuan = malam ? ((IzinKeluarMalam) izin).getLokasiTujuan()
                                                             : ((IzinPulangKampung) izin).getAlamatTujuan();
                                       String badge = "DISETUJUI".equals(izin.getStatus()) ? "bg-success-subtle text-success"
                                                    : "DITOLAK".equals(izin.getStatus()) ? "bg-danger-subtle text-danger"
                                                    : "bg-warning-subtle text-dark";
                                %>
                                    <tr>
                                        <% if (!isMahasiswa) { %>
                                        <td>
                                            <div class="fw-semibold"><%= esc(izin.getMahasiswa().getNama()) %></div>
                                            <div class="small text-gray-muted"><%= esc(izin.getMahasiswa().getNim()) %></div>
                                            <div class="small text-gray-muted"><%= esc(izin.getMahasiswa().getNomorKamar()) %></div>
                                        </td>
                                        <% } %>
                                        <td><%= malam ? "Keluar Malam" : "Pulang Kampung" %></td>
                                        <td>
                                            <%= izin.getTanggalKeluar() %>
                                            <% if (!izin.getTanggalKeluar().equals(izin.getTanggalKembali())) { %> s.d. <%= izin.getTanggalKembali() %><% } %>
                                            <% if (malam) { %><div class="small text-gray-muted">Kembali <%= esc(((IzinKeluarMalam) izin).getJamKembali()) %></div><% } %>
                                        </td>
                                        <td>
                                            <div class="fw-semibold"><%= esc(tujuan) %></div>
                                            <div class="small text-gray-muted"><%= esc(izin.getAlasan()) %></div>
                                        </td>
                                        <td><span class="badge rounded-pill px-3 py-2 <%= badge %>"><%= izin.getStatus() %></span></td>
                                        <% if (bisaMemproses) { %>
                                        <td class="text-end text-nowrap">
                                            <% if ("MENUNGGU".equals(izin.getStatus())) { %>
                                            <form action="${pageContext.request.contextPath}/perizinan" method="post" class="d-inline">
                                                <input type="hidden" name="idIzin" value="<%= izin.getIdIzin() %>">
                                                <button type="submit" name="aksi" value="setujui" class="btn btn-maroon btn-sm">Setujui</button>
                                                <button type="submit" name="aksi" value="tolak" class="btn btn-charcoal btn-sm"
                                                        onclick="return confirm('Tolak pengajuan ini?')">Tolak</button>
                                            </form>
                                            <% } else { %>-<% } %>
                                        </td>
                                        <% } %>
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

    <% if (isMahasiswa) { %>
    <script>
        function toggleJam() {
            const malam = document.getElementById("jenisIzin").value === "KELUAR_MALAM";
            document.getElementById("jamGroup").style.display = malam ? "block" : "none";
            document.getElementById("jamKembali").required = malam;
        }
        toggleJam();
    </script>
    <% } %>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
