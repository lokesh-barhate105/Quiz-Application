package com.quizplatform.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.Set;

/**
 * AuthFilter — runs on every request.
 * If the user is not logged in and tries to access a protected URL,
 * they get redirected to the login page.
 *
 * Public URLs (no login needed) are whitelisted below.
 */
@WebFilter("/*")
public class AuthFilter implements Filter {

    // URLs that don't require authentication
    private static final Set<String> PUBLIC_PATHS = Set.of(
        "/login",
        "/register",
        "/index.jsp",
        "/"
    );

    // Static resource prefixes — always allowed
    private static final Set<String> PUBLIC_PREFIXES = Set.of(
        "/assets/",
        "/favicon.ico"
    );

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {

        HttpServletRequest  req  = (HttpServletRequest)  request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String path = req.getServletPath();

        // Always allow static resources and public pages
        if (isPublic(path)) {
            chain.doFilter(request, response);
            return;
        }

        // Check session for logged-in user
        HttpSession session = req.getSession(false);
        boolean loggedIn = (session != null && session.getAttribute("userId") != null);

        if (!loggedIn) {
            // Save the originally requested URL so we can redirect after login
            String requestedUrl = req.getRequestURI();
            if (req.getQueryString() != null) {
                requestedUrl += "?" + req.getQueryString();
            }
            session = req.getSession(true);
            session.setAttribute("redirectAfterLogin", requestedUrl);

            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        chain.doFilter(request, response);
    }

    private boolean isPublic(String path) {
        if (PUBLIC_PATHS.contains(path)) return true;
        for (String prefix : PUBLIC_PREFIXES) {
            if (path.startsWith(prefix)) return true;
        }
        return false;
    }
}
