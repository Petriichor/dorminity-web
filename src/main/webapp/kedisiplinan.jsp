<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.dorminity.model.Mahasiswa" %>
<%@ page import="com.dorminity.model.RiwayatPelanggaran" %>
<%@ page import="com.dorminity.model.CatatanDisiplin" %>
<%@ page import="com.dorminity.model.PelanggaranRingan" %>
<%@ page import="java.util.List" %>
<%!
    private String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
%>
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
    String notifOrtuMessage = (String) request.getAttribute("notifOrtuMessage");
    String errorMessage = (String) request.getAttribute("errorMessage");

    int totalPoin = (riwayat != null) ? riwayat.getTotalPoin() : 0;
    String statusSanksi;
    String badgeClass;

    if (riwayat == null) {
        statusSanksi = searchedNim.isEmpty() ? "Belum Dipilih" : "Data Tidak Tersedia";
        badgeClass = "bg-secondary-subtle text-secondary border border-secondary-subtle";
    } else if (totalPoin > 50) {
        statusSanksi = riwayat.getStatusSanksi();
        badgeClass = "bg-danger text-white";
    } else if (totalPoin > 0) {
        statusSanksi = riwayat.getStatusSanksi();
        badgeClass = "bg-warning-subtle text-dark border border-warning";
    } else {
        statusSanksi = riwayat.getStatusSanksi();
        badgeClass = "bg-success-subtle text-success border border-success-subtle";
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
            <!-- Alert Feedback / Exception / Notifikasi Ortu -->
            <% if (warningMessage != null) { %>
                <div class="alert border-0 text-white d-flex align-items-center gap-2 mb-3" style="background-color: #FE0000; border-radius: 10px;">
                    <i class="bi bi-exclamation-triangle-fill fs-5"></i>
                    <div><strong>Batas Poin Terlampaui!</strong> <%= esc(warningMessage) %></div>
                </div>
            <% } else if (riwayat != null && totalPoin > 50) { %>
                <div class="alert border-0 text-white d-flex align-items-center gap-2 mb-3" style="background-color: #FE0000; border-radius: 10px;">
                    <i class="bi bi-exclamation-triangle-fill fs-5"></i>
                    <div>
                        <strong>Batas Poin Terlampaui!</strong>
                        <% if (isMahasiswa) { %>
                            Total poin Anda (<%= totalPoin %>) telah melampaui batas maksimal (50). Silakan hubungi Senior Resident atau HelpDesk untuk evaluasi lebih lanjut.
                        <% } else { %>
                            Total poin mahasiswa (<%= totalPoin %>) telah melampaui batas maksimal (50). Perlu evaluasi sanksi berat atau pemulangan.
                        <% } %>
                    </div>
                </div>
            <% } %>
            <% if (notifOrtuMessage != null) { %>
                <div class="alert d-flex align-items-center gap-2 mb-3" style="background-color: #FEF2F2; color: #991B1B; border: 1px solid #FECACA; border-radius: 10px;">
                    <i class="bi bi-bell-fill fs-5"></i>
                    <div><strong>Notifikasi Orang Tua Terkirim:</strong> <%= esc(notifOrtuMessage) %></div>
                </div>
            <% } %>
            <% if (successMessage != null) { %>
                <div class="alert alert-success border-0 d-flex align-items-center gap-2 mb-3" style="border-radius: 10px;">
                    <i class="bi bi-check-circle-fill fs-5"></i>
                    <div><%= esc(successMessage) %></div>
                </div>
            <% } %>
            <% if (errorMessage != null) { %>
                <div class="alert alert-danger border-0 d-flex align-items-center gap-2 mb-3" style="border-radius: 10px;">
                    <i class="bi bi-x-circle-fill fs-5"></i>
                    <div><%= esc(errorMessage) %></div>
                </div>
            <% } %>

            <!-- 3 Kartu KPI Atas -->
            <div class="row g-3 mb-4">
                <div class="col-md-4">
                    <div class="card-dorminity p-4 h-100">
                        <div class="text-gray-muted small fw-semibold mb-1">NIM Mahasiswa</div>
                        <% if (searchedNim.isEmpty()) { %>
                            <div class="fs-3 fw-bold text-gray-muted">&mdash;</div>
                            <div class="text-gray-muted small mt-1">Belum ada mahasiswa dipilih</div>
                        <% } else { %>
                            <div class="fs-3 fw-bold text-maroon"><%= esc(searchedNim) %></div>
                            <% if (targetMhs != null) { %>
                                <div class="text-gray-muted small mt-1">
                                    <%= esc(targetMhs.getNama()) %>
                                    <%= (targetMhs.getNomorKamar() != null) ? " &bull; Kamar " + esc(targetMhs.getNomorKamar()) : "" %>
                                </div>
                            <% } else { %>
                                <div class="text-gray-muted small mt-1">NIM tidak ditemukan</div>
                            <% } %>
                        <% } %>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="card-dorminity p-4 h-100">
                        <div class="text-gray-muted small fw-semibold mb-1">Total Poin Pelanggaran</div>
                        <% if (riwayat != null) { %>
                            <div class="fs-3 fw-bold text-maroon"><%= totalPoin %> Poin</div>
                        <% } else { %>
                            <div class="fs-3 fw-bold text-gray-muted">&mdash;</div>
                        <% } %>
                        <div class="text-gray-muted small mt-1">Batas Maksimal: 50 Poin</div>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="card-dorminity p-4 h-100">
                        <div class="text-gray-muted small fw-semibold mb-2">Status Sanksi</div>
                        <span class="badge rounded-pill px-3 py-2 fw-semibold <%= badgeClass %>">
                            <%= esc(statusSanksi) %>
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
                                       value="<%= esc(searchedNim) %>" placeholder="Contoh: 103052400102" required>
                            </div>

                            <div class="mb-3">
                                <label class="form-label fw-semibold small">Jenis Pelanggaran</label>
                                <select name="kodeAturan" id="kodeAturanSelect" class="form-select" required>
                                    <option value="">-- Pilih pelanggaran --</option>

                                    <optgroup label="Pelanggaran Ringan (Pilih Sanksi Sosial)">
                                        <% if (daftarAturan != null) {
                                            for (String[] a : daftarAturan) {
                                                if ("RINGAN".equalsIgnoreCase(a[2])) { %>
                                                    <option value="<%= esc(a[0]) %>"
                                                            data-kategori="RINGAN"
                                                            data-poin="<%= esc(a[3]) %>"
                                                            data-sanksi="<%= esc(a[4]) %>">
                                                        [<%= esc(a[0]) %> | +<%= esc(a[3]) %>] <%= esc(a[1]) %>
                                                    </option>
                                        <%      }
                                            }
                                        } %>
                                    </optgroup>

                                    <optgroup label="Pelanggaran Berat (Otomatis Notifikasi Orang Tua)">
                                        <% if (daftarAturan != null) {
                                            for (String[] a : daftarAturan) {
                                                if ("BERAT".equalsIgnoreCase(a[2])) { %>
                                                    <option value="<%= esc(a[0]) %>"
                                                            data-kategori="BERAT"
                                                            data-poin="<%= esc(a[3]) %>"
                                                            data-sanksi="">
                                                        [<%= esc(a[0]) %> | +<%= esc(a[3]) %>] <%= esc(a[1]) %>
                                                    </option>
                                        <%      }
                                            }
                                        } %>
                                    </optgroup>

                                    <optgroup label="Lainnya">
                                        <option value="LAINNYA" data-kategori="LAINNYA">Lainnya (Isi Manual)</option>
                                    </optgroup>
                                </select>
                                <div id="aturanInfo" class="form-text mt-1" style="display: none;"></div>
                            </div>

                            <!-- Input Tambahan Khusus Pilihan "Lainnya" -->
                            <div id="manualGroup" class="p-3 mb-3 rounded-3 border bg-light" style="display: none;">
                                <div class="small fw-bold text-maroon mb-2">Detail Pelanggaran Lainnya</div>
                                <div class="mb-2">
                                    <label class="form-label fw-semibold small mb-1">Nama Pelanggaran</label>
                                    <input type="text" name="namaManual" id="namaManualInput" class="form-control form-control-sm"
                                           placeholder="Contoh: Membuat kegaduhan lewat jam malam">
                                </div>
                                <div class="row g-2">
                                    <div class="col-7">
                                        <label class="form-label fw-semibold small mb-1">Kategori Wajib</label>
                                        <select name="kategoriManual" id="kategoriManualSelect" class="form-select form-select-sm">
                                            <option value="">-- Pilih --</option>
                                            <option value="RINGAN">Ringan (Sanksi Sosial)</option>
                                            <option value="BERAT">Berat (Notif Ortu)</option>
                                        </select>
                                    </div>
                                    <div class="col-5">
                                        <label class="form-label fw-semibold small mb-1">Poin</label>
                                        <input type="number" name="poinManual" id="poinManualInput"
                                               class="form-control form-control-sm" min="1" max="100" placeholder="10 / 25">
                                    </div>
                                </div>
                            </div>

                            <div class="mb-3">
                                <label class="form-label fw-semibold small">Tanggal Kejadian</label>
                                <input type="date" name="tanggalKejadian" class="form-control" required>
                            </div>

                            <!-- Tampil Khusus Pelanggaran RINGAN -->
                            <div id="sanksiSosialGroup" class="mb-4" style="display: none;">
                                <label class="form-label fw-semibold small">Pilih Sanksi Sosial</label>
                                <select name="sanksiSosialPilihan" id="sanksiSosialSelect" class="form-select mb-2">
                                    <option value="Membersihkan area koridor lantai">Membersihkan area koridor lantai</option>
                                    <option value="Menyapu dan mengepel ruang bersama">Menyapu dan mengepel ruang bersama</option>
                                    <option value="Membersihkan area taman sekitar gedung">Membersihkan area taman sekitar gedung</option>
                                    <option value="Membantu penertiban fasilitas asrama">Membantu penertiban fasilitas asrama</option>
                                    <option value="CUSTOM">Lainnya (ketik sanksi manual)</option>
                                </select>
                                <div id="sanksiManualWrapper" style="display: none;">
                                    <input type="text" name="sanksiSosialManual" id="sanksiSosialManualInput"
                                           class="form-control form-control-sm" placeholder="Tulis sanksi sosial...">
                                </div>
                                <div class="form-text">Tidak mengirim notifikasi kepada orang tua.</div>
                            </div>

                            <!-- Tampil Khusus Pelanggaran BERAT (pakai d-none agar tidak ditimpa d-flex !important) -->
                            <div id="notifOrtuBox" class="p-3 mb-4 rounded-3 d-flex d-none align-items-start gap-2"
                                 style="background-color: #FEF2F2; border: 1px solid #FECACA; color: #991B1B;">
                                <i class="bi bi-bell-fill mt-1"></i>
                                <div class="small">
                                    <strong>Notifikasi Otomatis ke Orang Tua:</strong>
                                    Pelanggaran kategori berat otomatis menandai wajib lapor dan mengirimkan notifikasi kepada orang tua mahasiswa
                                </div>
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
                                       placeholder="Cari NIM..." value="<%= esc(searchedNim) %>" style="width: 180px;">
                                <button type="submit" class="btn btn-charcoal btn-sm px-3">Cek</button>
                            </form>
                            <% } %>
                        </div>

                        <div class="table-responsive">
                            <table class="table table-dorminity align-middle mb-0">
                                <thead>
                                    <tr>
                                        <th class="text-nowrap">Tanggal</th>
                                        <th>Pelanggaran</th>
                                        <th>Kategori &amp; Sanksi</th>
                                        <th class="text-end text-nowrap">Poin</th>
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
                                        <td class="text-maroon fw-medium text-nowrap"><%= esc(item.getTanggal()) %></td>
                                        <td class="text-maroon"><%= esc(item.getNamaPelanggaran()) %></td>
                                        <td>
                                            <span class="badge rounded-pill px-3 py-1 fw-semibold" style="<%= pillStyle %>">
                                                <%= esc(item.getDetailInfo()) %>
                                            </span>
                                        </td>
                                        <td class="text-end fw-bold text-maroon text-nowrap">+<%= item.getPoin() %></td>
                                    </tr>
                                    <%
                                            }
                                        } else if (searchedNim.isEmpty()) {
                                    %>
                                    <tr>
                                        <td colspan="4" class="text-center text-gray-muted py-4">
                                            Silakan masukkan NIM pada kolom pencarian untuk melihat riwayat pelanggaran.
                                        </td>
                                    </tr>
                                    <%  } else if (targetMhs == null) { %>
                                    <tr>
                                        <td colspan="4" class="text-center text-gray-muted py-4">
                                            Data mahasiswa dengan NIM tersebut tidak ditemukan.
                                        </td>
                                    </tr>
                                    <%  } else { %>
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
        (function () {
            function byId(id) {
                return document.getElementById(id);
            }

            function showEl(el) {
                if (!el) return;
                el.classList.remove("d-none");
                el.style.display = "";
            }

            function hideEl(el) {
                if (!el) return;
                el.classList.add("d-none");
            }

            function updateSanksiManualVisibility() {
                var sanksiGroup = byId("sanksiSosialGroup");
                var sanksiSelect = byId("sanksiSosialSelect");
                var sanksiManualWrapper = byId("sanksiManualWrapper");
                var sanksiManualInput = byId("sanksiSosialManualInput");
                if (!sanksiGroup || !sanksiSelect || !sanksiManualWrapper) return;

                var isRinganVisible = !sanksiGroup.classList.contains("d-none");
                var isCustom = isRinganVisible && (sanksiSelect.value === "CUSTOM");
                if (isCustom) {
                    showEl(sanksiManualWrapper);
                } else {
                    hideEl(sanksiManualWrapper);
                }
                if (sanksiManualInput) {
                    sanksiManualInput.required = isCustom;
                }
            }

            function applyDefaultSanksi(defaultText) {
                var sanksiSelect = byId("sanksiSosialSelect");
                var sanksiManualInput = byId("sanksiSosialManualInput");
                if (!sanksiSelect || !defaultText) return;

                var found = false;
                for (var i = 0; i < sanksiSelect.options.length; i++) {
                    if (sanksiSelect.options[i].value.trim().toLowerCase() === defaultText.trim().toLowerCase()) {
                        sanksiSelect.selectedIndex = i;
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    sanksiSelect.value = "CUSTOM";
                    if (sanksiManualInput) sanksiManualInput.value = defaultText;
                }
                updateSanksiManualVisibility();
            }

            function updateFormState(fromKodeChange) {
                var kodeSelect = byId("kodeAturanSelect");
                if (!kodeSelect) return;

                var aturanInfo = byId("aturanInfo");
                var manualGroup = byId("manualGroup");
                var namaManualInput = byId("namaManualInput");
                var kategoriManualSelect = byId("kategoriManualSelect");
                var poinManualInput = byId("poinManualInput");
                var sanksiGroup = byId("sanksiSosialGroup");
                var sanksiSelect = byId("sanksiSosialSelect");
                var notifOrtuBox = byId("notifOrtuBox");

                var selectedOpt = kodeSelect.options[kodeSelect.selectedIndex];
                var kodeVal = (kodeSelect.value || "").trim().toUpperCase();
                var isManual = (kodeVal === "LAINNYA");

                if (isManual) {
                    showEl(manualGroup);
                } else {
                    hideEl(manualGroup);
                }
                if (namaManualInput) namaManualInput.required = isManual;
                if (kategoriManualSelect) kategoriManualSelect.required = isManual;
                if (poinManualInput) poinManualInput.required = isManual;

                var activeKategori = "";

                if (!kodeVal) {
                    hideEl(aturanInfo);
                } else if (isManual) {
                    hideEl(aturanInfo);
                    activeKategori = kategoriManualSelect ? (kategoriManualSelect.value || "").toUpperCase() : "";
                    if (!fromKodeChange && activeKategori && poinManualInput && poinManualInput.dataset.edited !== "true") {
                        poinManualInput.value = (activeKategori === "BERAT") ? "25" : "10";
                    }
                } else {
                    activeKategori = selectedOpt ? (selectedOpt.getAttribute("data-kategori") || "").toUpperCase() : "";
                    var poin = selectedOpt ? (selectedOpt.getAttribute("data-poin") || "") : "";
                    var sanksiDef = selectedOpt ? (selectedOpt.getAttribute("data-sanksi") || "") : "";

                    if (aturanInfo) {
                        showEl(aturanInfo);
                        aturanInfo.className = (activeKategori === "BERAT")
                            ? "form-text fw-semibold text-danger mt-1"
                            : "form-text fw-semibold text-warning-emphasis mt-1";
                        aturanInfo.textContent = "Katalog " + kodeSelect.value + " | Kategori: " + activeKategori + " (+" + poin + " Poin)";
                    }

                    if (fromKodeChange && activeKategori === "RINGAN" && sanksiDef) {
                        applyDefaultSanksi(sanksiDef);
                    }
                }

                if (activeKategori === "RINGAN") {
                    showEl(sanksiGroup);
                    if (sanksiSelect) sanksiSelect.required = true;
                    hideEl(notifOrtuBox);
                } else if (activeKategori === "BERAT") {
                    hideEl(sanksiGroup);
                    if (sanksiSelect) sanksiSelect.required = false;
                    showEl(notifOrtuBox);
                } else {
                    hideEl(sanksiGroup);
                    if (sanksiSelect) sanksiSelect.required = false;
                    hideEl(notifOrtuBox);
                }

                updateSanksiManualVisibility();
            }

            window.updateFormState = updateFormState;
            window.updateSanksiManualVisibility = updateSanksiManualVisibility;

            function initForm() {
                var kodeSelect = byId("kodeAturanSelect");
                var kategoriManualSelect = byId("kategoriManualSelect");
                var poinManualInput = byId("poinManualInput");
                var sanksiSelect = byId("sanksiSosialSelect");

                if (!kodeSelect) return;

                kodeSelect.addEventListener("change", function () {
                    if (poinManualInput) poinManualInput.dataset.edited = "false";
                    updateFormState(true);
                });
                if (kategoriManualSelect) {
                    kategoriManualSelect.addEventListener("change", function () {
                        updateFormState(false);
                    });
                }
                if (poinManualInput) {
                    poinManualInput.addEventListener("input", function () {
                        poinManualInput.dataset.edited = "true";
                    });
                }
                if (sanksiSelect) {
                    sanksiSelect.addEventListener("change", updateSanksiManualVisibility);
                }

                updateFormState(true);
            }

            if (document.readyState === "loading") {
                document.addEventListener("DOMContentLoaded", initForm);
            } else {
                initForm();
            }
        })();
    </script>