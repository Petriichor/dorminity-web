<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.dorminity.model.User" %>
<%@ page import="com.dorminity.model.Mahasiswa" %>
<%@ page import="com.dorminity.model.SeniorResident" %>
<%@ page import="com.dorminity.model.HelpDesk" %>
<%
    String pageTitle = request.getParameter("pageTitle");
    String pageSubtitle = request.getParameter("pageSubtitle");
    if (pageTitle == null) pageTitle = "Dorminity";
    if (pageSubtitle == null) pageSubtitle = "";

    User userLogin = (User) session.getAttribute("userLogin");
    String roleLabel = "Guest";
    if (userLogin == null) {
        if ("mahasiswa".equalsIgnoreCase(request.getParameter("previewRole"))) {
            roleLabel = "Mahasiswa (Preview)";
        } else {
            roleLabel = "Senior Resident (Preview)";
        }    
    } else if (userLogin instanceof Mahasiswa) {
        Mahasiswa mhs = (Mahasiswa) userLogin;
        String kamar = (mhs.getNomorKamar() != null && !mhs.getNomorKamar().isEmpty()) 
                       ? " - Kamar " + mhs.getNomorKamar() : "";
        roleLabel = "Mahasiswa" + kamar;
    } else if (userLogin instanceof SeniorResident) {
        SeniorResident sr = (SeniorResident) userLogin;
        String blok = (sr.getBlokTanggungJawab() != null && !sr.getBlokTanggungJawab().isEmpty()) 
                      ? " - " + sr.getBlokTanggungJawab() : "";
        roleLabel = "Senior Resident" + blok;
    } else if (userLogin instanceof HelpDesk) {
        roleLabel = "HelpDesk";
    }
%>
<header class="top-header">
    <div>
        <h1 class="page-title"><%= pageTitle %></h1>
        <p class="page-subtitle"><%= pageSubtitle %></p>
    </div>
    <div class="d-flex align-items-center gap-3">
        <span class="role-badge"><%= roleLabel %></span>
        <a href="<%= request.getContextPath() %>/logout" class="btn btn-sm btn-outline-danger rounded-pill px-3">
            Logout
        </a>
    </div>
</header>