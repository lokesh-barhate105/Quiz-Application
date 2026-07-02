package com.quizplatform.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

/**
 * ThemeServlet — persists dark/light mode preference to the session.
 * Called via fetch() from app.js when the user toggles the theme button.
 * The header.jsp reads sessionScope.theme to set data-bs-theme on <html>.
 */
@WebServlet("/api/theme")
public class ThemeServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String mode = req.getParameter("mode");
        if ("dark".equals(mode) || "light".equals(mode)) {
            req.getSession(true).setAttribute("theme", mode);
        }
        resp.setStatus(HttpServletResponse.SC_NO_CONTENT); // 204 — no body needed
    }
}
