package com.dorminity.servlet;

import com.dorminity.dao.AuthDAO;
import com.dorminity.exception.LoginGagalException;
import com.dorminity.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final String VIEW_LOGIN = "/WEB-INF/views/login.jsp";
    private final AuthDAO authDAO = new AuthDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("userLogin") != null) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }
        request.getRequestDispatcher(VIEW_LOGIN).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String nomorInduk = request.getParameter("nomorInduk");
        String password = request.getParameter("password");
        nomorInduk = (nomorInduk == null) ? "" : nomorInduk.trim();

        if (nomorInduk.isEmpty() || password == null || password.isEmpty()) {
            tampilkanError(request, response, nomorInduk, "Nomor induk dan password wajib diisi");
            return;
        }

        try {
            User user = authDAO.login(nomorInduk, password);
            user.setSedangLogin(true);

            HttpSession session = request.getSession();
            request.changeSessionId(); // cegah session fixation
            session.setAttribute("userLogin", user);
            response.sendRedirect(request.getContextPath() + "/dashboard");
        } catch (LoginGagalException e) {
            tampilkanError(request, response, nomorInduk, e.getMessage());
        } catch (SQLException e) {
            getServletContext().log("Login gagal karena database", e);
            tampilkanError(request, response, nomorInduk,
                    "Tidak dapat terhubung ke database. Coba lagi nanti.");
        }
    }

    private void tampilkanError(HttpServletRequest request, HttpServletResponse response,
                                String nomorInduk, String pesan) throws ServletException, IOException {
        request.setAttribute("error", pesan);
        request.setAttribute("nomorInduk", nomorInduk);
        request.getRequestDispatcher(VIEW_LOGIN).forward(request, response);
    }
}
