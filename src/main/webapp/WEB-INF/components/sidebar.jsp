<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    String activeMenu = request.getParameter("activeMenu");
    if (activeMenu == null) activeMenu = "";
    String ctx = request.getContextPath();
%>
<aside class="sidebar">
    <a href="<%= ctx %>/dashboard" class="sidebar-brand">DORMINITY</a>
    <nav class="nav flex-column">
        <a class="nav-link <%= "dashboard".equals(activeMenu) ? "active" : "" %>" href="<%= ctx %>/dashboard">
            <i class="bi bi-speedometer2"></i> Dashboard
        </a>
        <a class="nav-link <%= "kamar".equals(activeMenu) ? "active" : "" %>" href="<%= ctx %>/gedung-kamar">
            <i class="bi bi-building"></i> Gedung &amp; Kamar
        </a>
        <a class="nav-link <%= "perizinan".equals(activeMenu) ? "active" : "" %>" href="<%= ctx %>/perizinan">
            <i class="bi bi-file-earmark-check"></i> Perizinan
        </a>
        <a class="nav-link <%= "laporan".equals(activeMenu) ? "active" : "" %>" href="<%= ctx %>/laporan">
            <i class="bi bi-tools"></i> Laporan Kerusakan
        </a>
        <a class="nav-link <%= "kedisiplinan".equals(activeMenu) ? "active" : "" %>" href="<%= ctx %>/kedisiplinan">
            <i class="bi bi-shield-exclamation"></i> Kedisiplinan
        </a>
    </nav>
</aside>