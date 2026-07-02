package com.quizplatform.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.Set;

/**
 * SessionTimeoutFilter — detects expired sessions and redirects to login
 * with a friendly "session expired" message instead of a blank page.
 */
@WebFilter("/*")
public class SessionTimeoutFilter implements Filter {

    private static final Set<String> SKIP_PATHS = Set.of(
        "/login", "/register", "/", "/index.jsp"
    );

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {

        HttpServletRequest  req  = (HttpServletRequest)  request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String path = req.getServletPath();

        if (SKIP_PATHS.contains(path) || path.startsWith("/assets/")) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);

        // Session existed before but is now invalidated (timeout)
        if (session == null && req.getRequestedSessionId() != null
                && !req.isRequestedSessionIdValid()) {

            HttpSession newSession = req.getSession(true);
            newSession.setAttribute("sessionExpired", true);
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        chain.doFilter(request, response);
    }
}
