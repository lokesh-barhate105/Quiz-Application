package com.quizplatform.util;

import com.quizplatform.model.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * SessionUtil — central place to read and write session attributes.
 * Keeps session key names consistent across all servlets.
 */
public class SessionUtil {

    // Session attribute keys
    public static final String USER_ID    = "userId";
    public static final String USER_NAME  = "userName";
    public static final String USER_ROLE  = "userRole";
    public static final String USER_EMAIL = "userEmail";

    private SessionUtil() {}

    /** Stores user info in session after successful login. */
    public static void login(HttpServletRequest req, User user) {
        HttpSession session = req.getSession(true);
        session.setAttribute(USER_ID,    user.getId());
        session.setAttribute(USER_NAME,  user.getName());
        session.setAttribute(USER_ROLE,  user.getRole().name());
        session.setAttribute(USER_EMAIL, user.getEmail());
    }

    /** Invalidates the session (logout). */
    public static void logout(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session != null) session.invalidate();
    }

    /** Returns the logged-in user's ID, or -1 if not logged in. */
    public static int getUserId(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) return -1;
        Object id = session.getAttribute(USER_ID);
        return (id instanceof Integer) ? (Integer) id : -1;
    }

    /** Returns the logged-in user's role string, or null. */
    public static String getUserRole(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) return null;
        return (String) session.getAttribute(USER_ROLE);
    }

    /** Returns the logged-in user's name, or null. */
    public static String getUserName(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) return null;
        return (String) session.getAttribute(USER_NAME);
    }

    /** True if a user is currently logged in. */
    public static boolean isLoggedIn(HttpServletRequest req) {
        return getUserId(req) > 0;
    }

    /** True if the logged-in user has the given role. */
    public static boolean hasRole(HttpServletRequest req, String role) {
        return role.equals(getUserRole(req));
    }

    /** True if admin or teacher. */
    public static boolean isStaff(HttpServletRequest req) {
        String role = getUserRole(req);
        return "admin".equals(role) || "teacher".equals(role);
    }
}
