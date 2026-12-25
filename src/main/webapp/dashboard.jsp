<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.dorminity.model.User" %>
<%!
    private static String h(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
%>
<%
    String ctx = request.getContextPath();
    User userLogin = (User) session.getAttribute("userLogin");
    String nama = (userLogin != null) ? userLogin.getNama() : "";
    @SuppressWarnings("unchecked")
    List<String[]> kartu = (List<String[]>) request.getAttribute("kartu");
    String errorDb = (String) request.getAttribute("errorDb");
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Dashboard - Dorminity</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link href="<%= ctx %>/css/style.css" rel="stylesheet">
</head>
<body>
<jsp:include page="/WEB-INF/components/sidebar.jsp">
    <jsp:param name="activeMenu" value="dashboard"/>
</jsp:include>

<%-- Samakan pembungkus konten ini dengan kedisiplinan.jsp bila class-nya berbeda --%>
<div class="main-content">
    <jsp:include page="/WEB-INF/components/header.jsp">
        <jsp:param name="pageTitle" value="Dashboard"/>
        <jsp:param name="pageSubtitle" value="Ringkasan aktivitas asrama"/>
    </jsp:include>

    <div class="p-4">
        <h2 class="h5 mb-4">Selamat datang, <%= h(nama) %></h2>

        <% if (errorDb != null) { %>
        <div class="alert alert-warning" role="alert"><%= h(errorDb) %></div>
        <% } %>

        <div class="row g-3">
            <% if (kartu != null) {
                   for (String[] k : kartu) { %>
            <div class="col-12 col-sm-6 col-xl-3">
                <div class="card shadow-sm border-0 h-100">
                    <div class="card-body d-flex align-items-center">
                        <i class="bi <%= h(k[2]) %> fs-2 me-3"></i>
                        <div>
                            <div class="text-muted small"><%= h(k[0]) %></div>
                            <div class="fs-4 fw-semibold"><%= h(k[1]) %></div>
                        </div>
                    </div>
                </div>
            </div>
            <%     }
               } %>
        </div>
    </div>
</div>
</body>
</html>
