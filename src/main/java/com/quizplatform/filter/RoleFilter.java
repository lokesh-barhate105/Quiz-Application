package com.quizplatform.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.Map;
import java.util.Set;

/**
 * RoleFilter — enforces role-based access control.
 *
 * URL prefix → allowed roles mapping:
 *   /admin/*   → admin only
 *   /teacher/* → teacher + admin
 *   /quiz/*    → student + teacher + admin (any logged-in user)
 *
 * Unauthorized access → 403 error page.
 */
@WebFilter("/*")
public class RoleFilter implements Filter {

    // Map of URL prefix → set of roles allowed
    private static final Map<String, Set<String>> ROLE_MAP = Map.of(
        "/admin",   Set.of("admin"),
        "/teacher", Set.of("teacher", "admin")
    );

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {

        HttpServletRequest  req  = (HttpServletRequest)  request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String path = req.getServletPath();

        // Find if this path is role-restricted
        String requiredPrefix = null;
        for (String prefix : ROLE_MAP.keySet()) {
            if (path.startsWith(prefix)) {
                requiredPrefix = prefix;
                break;
            }
        }

        // Not a restricted path — pass through
        if (requiredPrefix == null) {
            chain.doFilter(request, response);
            return;
        }

        // Get role from session (AuthFilter already ensured user is logged in)
        HttpSession session = req.getSession(false);
        String role = (session != null) ? (String) session.getAttribute("userRole") : null;

        Set<String> allowed = ROLE_MAP.get(requiredPrefix);
        if (role != null && allowed.contains(role)) {
            chain.doFilter(request, response);
        } else {
            // Forbidden — redirect to access denied page
            resp.sendError(HttpServletResponse.SC_FORBIDDEN,
                           "You don't have permission to access this page.");
        }
    }
}
