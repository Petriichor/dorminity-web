<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%!
    private static String h(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
%>
<%
    String ctx = request.getContextPath();
    String error = (String) request.getAttribute("error");
    String nomorInduk = (String) request.getAttribute("nomorInduk");
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Login - Dorminity</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <link href="<%= ctx %>/css/style.css" rel="stylesheet">
</head>
<body class="bg-light">
<div class="container min-vh-100 d-flex align-items-center justify-content-center">
    <div class="card shadow-sm border-0 w-100" style="max-width: 420px;">
        <div class="card-body p-4 p-md-5">
            <div class="text-center mb-4">
                <h1 class="h3 fw-bold mb-1">DORMINITY</h1>
                <p class="text-muted mb-0">Sistem Informasi Manajemen Asrama</p>
            </div>

            <% if (error != null) { %>
            <div class="alert alert-danger d-flex align-items-center" role="alert">
                <i class="bi bi-exclamation-triangle-fill me-2"></i>
                <div><%= h(error) %></div>
            </div>
            <% } %>

            <form method="post" action="<%= ctx %>/login" autocomplete="off">
                <div class="mb-3">
                    <label for="nomorInduk" class="form-label">Nomor Induk</label>
                    <input type="text" class="form-control" id="nomorInduk" name="nomorInduk"
                           value="<%= h(nomorInduk) %>" required autofocus>
                </div>
                <div class="mb-4">
                    <label for="password" class="form-label">Password</label>
                    <input type="password" class="form-control" id="password" name="password" required>
                </div>
                <button type="submit" class="btn btn-danger w-100">Masuk</button>
            </form>
        </div>
    </div>
</div>
</body>
</html>
