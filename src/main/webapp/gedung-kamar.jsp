<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="isHelpDesk" value="${sessionScope.userRole eq 'HelpDesk' or (not empty sessionScope.userLogin and sessionScope.userLogin['class'].simpleName eq 'HelpDesk')}" />
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Gedung &amp; Kamar - DORMINITY</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <!-- Library ikon untuk sidebar & komponen template -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${ctx}/css/style.css">
    <!-- Scope khusus halaman ini; prefix gk- agar tidak menimpa class bawaan style.css -->
    <style>
        .gk-stat-card { border: none; border-radius: .75rem; box-shadow: 0 1px 3px rgba(0,0,0,.08); }
        .gk-card-title { font-size: .8rem; color: #6c757d; text-transform: uppercase; letter-spacing: .05em; }
        .gk-card-value { font-size: 1.75rem; font-weight: 700; }
        .gk-table th { white-space: nowrap; }
        .gk-penghuni-kosong { color: #adb5bd; font-style: italic; }
        /* Layout: sisakan ruang sidebar; sesuaikan 240px dengan lebar sidebar di style.css tim */
        .gk-main { margin-left: 240px; min-height: 100vh; background: #f5f6fa; transition: margin-left .25s ease; }
        @media (max-width: 991.98px) { .gk-main { margin-left: 0; } }
    </style>
</head>
<body>
    <jsp:include page="/WEB-INF/components/sidebar.jsp" />

    <main class="gk-main">
        <jsp:include page="/WEB-INF/components/header.jsp" />

        <div class="container-fluid py-4">

            <h1 class="h4 fw-bold mb-1">Gedung &amp; Kamar</h1>
            <p class="text-muted small mb-4">Daftar ketersediaan kamar &amp; alokasi penghuni kamar</p>

            <!-- Flash message (redirect-after-post) -->
            <c:if test="${not empty flashMessage}">
                <div class="alert alert-${flashType} alert-dismissible fade show" role="alert">
                    ${flashMessage}
                    <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Tutup"></button>
                </div>
            </c:if>

            <!-- Stat cards -->
            <div class="row g-3 mb-4">
                <div class="col-md-4">
                    <div class="card gk-stat-card">
                        <div class="card-body">
                            <div class="gk-card-title">Total Kamar</div>
                            <div class="gk-card-value">${totalKamar} Kamar</div>
                        </div>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="card gk-stat-card">
                        <div class="card-body">
                            <div class="gk-card-title">Kapasitas Terisi</div>
                            <div class="gk-card-value">${totalPenghuni} / ${totalKapasitas} Terisi</div>
                            <c:if test="${totalKapasitas > 0}">
                                <div class="progress mt-2" style="height: 6px;">
                                    <div class="progress-bar bg-danger" role="progressbar"
                                         style="width: ${totalPenghuni * 100 / totalKapasitas}%"
                                         aria-valuenow="${totalPenghuni}" aria-valuemin="0" aria-valuemax="${totalKapasitas}"></div>
                                </div>
                            </c:if>
                        </div>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="card gk-stat-card">
                        <div class="card-body">
                            <div class="gk-card-title">Kamar Terisi</div>
                            <div class="gk-card-value">${jumlahKamarPenuh} Kamar</div>
                        </div>
                    </div>
                </div>
            </div>

            <div class="row g-4">
                <!-- Tabel daftar kamar -->
                <div class="${isHelpDesk ? 'col-lg-8' : 'col-12'}">
                    <div class="card gk-stat-card">
                        <div class="card-body">
                            <h2 class="h6 fw-bold">Daftar Kamar Asrama</h2>
                            <p class="text-muted small">Status ketersediaan kamar Gedung Putra &amp; Putri</p>

                            <!-- Filter tab -->
                            <div class="d-flex gap-2 mb-3 flex-wrap">
                                <a href="${ctx}/gedung-kamar?gedung=Semua"
                                   class="btn btn-sm ${empty param.gedung || param.gedung eq 'Semua' ? 'btn-danger' : 'btn-outline-danger'}">Semua</a>
                                <c:forEach var="g" items="${listGedung}">
                                    <a href="${ctx}/gedung-kamar?gedung=${g}"
                                       class="btn btn-sm ${param.gedung eq g ? 'btn-danger' : 'btn-outline-danger'}">${g}</a>
                                </c:forEach>
                            </div>

                            <div class="table-responsive">
                                <table class="table table-hover align-middle gk-table">
                                    <thead>
                                        <tr>
                                            <th>KAMAR</th>
                                            <th>GEDUNG</th>
                                            <th>TERISI</th>
                                            <th>PENGHUNI</th>
                                            <th>STATUS</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach var="k" items="${listKamar}">
                                            <tr>
                                                <td class="fw-semibold">${k.nomorKamar}</td>
                                                <td>${k.namaGedung}</td>
                                                <td>${k.terisi} / ${k.kapasitas}</td>
                                                <td>
                                                    <c:choose>
                                                        <c:when test="${empty k.penghuni}">
                                                            <span class="gk-penghuni-kosong">Belum ada penghuni</span>
                                                        </c:when>
                                                        <c:otherwise>${k.penghuni}</c:otherwise>
                                                    </c:choose>
                                                </td>
                                                <td>
                                                    <c:choose>
                                                        <c:when test="${k.status eq 'Perbaikan'}">
                                                            <span class="badge text-bg-warning">Perbaikan</span>
                                                        </c:when>
                                                        <c:when test="${k.penuh}">
                                                            <span class="badge text-bg-danger">Penuh</span>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <span class="badge text-bg-success">Tersedia</span>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                        <c:if test="${empty listKamar}">
                                            <tr>
                                                <td colspan="5" class="text-center text-muted py-4">Belum ada data kamar.</td>
                                            </tr>
                                        </c:if>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Form alokasi kamar: hanya dirender untuk HelpDesk -->
                <c:if test="${isHelpDesk}">
                    <div class="col-lg-4">
                        <div class="card gk-stat-card">
                            <div class="card-body">
                                <div class="d-flex justify-content-between align-items-center mb-3">
                                    <h2 class="h6 fw-bold mb-0">Alokasi Kamar</h2>
                                    <span class="badge text-bg-dark">Khusus HelpDesk</span>
                                </div>
                                <p class="text-muted small">Penempatan mahasiswa ke kamar tersedia</p>

                                <form method="post" action="${ctx}/gedung-kamar" id="formAlokasi">
                                    <div class="mb-3">
                                        <label for="nim" class="form-label small fw-semibold">NIM Mahasiswa</label>
                                        <input type="text" class="form-control" id="nim" name="nim"
                                               placeholder="Contoh: 1810512098" required>
                                    </div>
                                    <div class="mb-3">
                                        <label for="nama" class="form-label small fw-semibold">Nama Lengkap Mahasiswa</label>
                                        <input type="text" class="form-control" id="nama" name="nama"
                                               placeholder="Masukkan nama lengkap">
                                    </div>
                                    <div class="mb-3">
                                        <label for="gedung" class="form-label small fw-semibold">Gedung</label>
                                        <select class="form-select" id="gedung" name="gedung" required>
                                            <option value="" selected disabled>Pilih gedung</option>
                                            <c:forEach var="g" items="${listGedung}">
                                                <option value="${g}">${g}</option>
                                            </c:forEach>
                                        </select>
                                    </div>
                                    <div class="mb-3">
                                        <label for="nomorKamar" class="form-label small fw-semibold">Nomor Kamar</label>
                                        <select class="form-select" id="nomorKamar" name="nomorKamar" required disabled>
                                            <option value="" selected disabled>Pilih gedung dulu</option>
                                        </select>
                                        <div class="form-text small">Kamar penuh / perbaikan otomatis disembunyikan.</div>
                                    </div>
                                    <div class="mb-3">
                                        <label for="tanggalCheckin" class="form-label small fw-semibold">Tanggal Check-in</label>
                                        <input type="date" class="form-control" id="tanggalCheckin"
                                               name="tanggalCheckin" required>
                                    </div>
                                    <div class="d-grid gap-2 d-md-flex">
                                        <button type="submit" class="btn btn-primary flex-fill">Alokasikan Kamar</button>
                                        <button type="reset" class="btn btn-outline-secondary">Reset</button>
                                    </div>
                                </form>
                            </div>
                        </div>
                    </div>
                </c:if>
            </div>
        </div>
    </main>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        // Data kamar dari server untuk opsi dropdown nomor kamar
        const daftarKamar = [
            <c:forEach var="k" items="${not empty listKamarSemua ? listKamarSemua : listKamar}" varStatus="s">
            {
                nomor: "<c:out value="${k.nomorKamar}"/>",
                gedung: "<c:out value="${k.namaGedung}"/>",
                tersedia: ${k.status ne 'Perbaikan' and not k.penuh}
            }<c:if test="${not s.last}">,</c:if>
            </c:forEach>
        ];

        const selectGedung = document.getElementById("gedung");
        const selectKamar = document.getElementById("nomorKamar");
        const inputTanggal = document.getElementById("tanggalCheckin");

        if (inputTanggal && !inputTanggal.value) {
            inputTanggal.value = new Date().toISOString().slice(0, 10);
        }

        function isiNomorKamar() {
            if (!selectGedung || !selectKamar) return;
            const gedung = selectGedung.value;
            selectKamar.innerHTML = '<option value="" selected disabled>Pilih nomor kamar</option>';
            let ada = false;
            daftarKamar
                .filter(k => k.gedung === gedung && k.tersedia)
                .forEach(k => {
                    const opt = document.createElement("option");
                    opt.value = k.nomor;
                    opt.textContent = k.nomor;
                    selectKamar.appendChild(opt);
                    ada = true;
                });
            selectKamar.disabled = !ada;
            if (!ada) {
                selectKamar.innerHTML = '<option value="" selected disabled>Tidak ada kamar tersedia</option>';
            }
        }

        if (selectGedung) {
            selectGedung.addEventListener("change", isiNomorKamar);
        }
    </script>
</body>
</html>
