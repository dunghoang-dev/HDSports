package controller;

import data.utils.CatalogImageUtil;
import data.utils.CloudinaryImageStore;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.file.*;

/** Phục vụ ảnh đã upload cho cả Admin và khách, không đọc đường dẫn tùy ý. */
@WebServlet(urlPatterns = { "/uploads/categories/*", "/uploads/brands/*" })
public class CatalogImageServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String path = req.getPathInfo();
        String servlet = req.getServletPath();
        String kind = "/uploads/categories".equals(servlet) ? "categories"
                : "/uploads/brands".equals(servlet) ? "brands" : null;
        String prefix = "categories".equals(kind) ? "category-" : "brand-";
        if (kind != null && path != null && path.matches("/cloud-" +
                ("categories".equals(kind) ? "category-" : "brand-") + "[a-f0-9]{32}\\.(jpg|png|webp)")) {
            res.sendRedirect(CloudinaryImageStore.deliveryUrl(kind, path.substring(1)));
            return;
        }
        if (kind == null || path == null || !path.matches("/" + prefix + "[a-f0-9]{32}\\.(jpg|png|webp)")) {
            res.sendError(404);
            return;
        }
        Path folder = CatalogImageUtil.directory(kind);
        Path file = folder.resolve(path.substring(1)).normalize();
        if (!file.startsWith(folder) || !Files.isRegularFile(file) || Files.isSymbolicLink(file)) {
            res.sendError(404);
            return;
        }
        res.setContentType(file.toString().endsWith(".png") ? "image/png"
                : file.toString().endsWith(".webp") ? "image/webp" : "image/jpeg");
        res.setHeader("X-Content-Type-Options", "nosniff");
        res.setHeader("Cache-Control", "public, max-age=3600");
        res.setContentLengthLong(Files.size(file));
        try (var in = Files.newInputStream(file)) {
            in.transferTo(res.getOutputStream());
        }
    }
}