package data.utils;

import jakarta.servlet.http.*;

public final class FlashUtil {
    private FlashUtil() {
    }

    public static void put(HttpServletRequest req, String type, String message) {
        HttpSession session = req.getSession();
        session.setAttribute("flashType", type);
        session.setAttribute("flashMessage", message);
    }

    public static void consume(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s == null)
            return;
        Object message = s.getAttribute("flashMessage"), type = s.getAttribute("flashType");
        if (message != null) {
            req.setAttribute("flashMessage", message);
            req.setAttribute("flashType", type);
        }
        s.removeAttribute("flashMessage");
        s.removeAttribute("flashType");
    }
}
