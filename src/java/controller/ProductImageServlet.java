package controller;

import data.utils.ProductImageUtil;
import data.utils.CloudinaryImageStore;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.file.*;

/**
 * Chỉ phục vụ các file ảnh upload có tên do server tạo, chống path traversal.
 */
@WebServlet("/uploads/products/*")
public class ProductImageServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        String name = req.getPathInfo();
        if (name != null && name.matches("/cloud-product-[a-f0-9]{32}\\.(jpg|png|webp)")) {
            res.sendRedirect(CloudinaryImageStore.deliveryUrl("products", name.substring(1)));
            return;
        }
        if (name == null || !name.matches("/product-[a-f0-9]{32}\\.(jpg|png|webp)")) {
            res.sendError(404);
            return;
        }
        Path path = ProductImageUtil.directory().resolve(name.substring(1)).normalize();
        if (!path.startsWith(ProductImageUtil.directory()) || !Files.isRegularFile(path)
                || Files.isSymbolicLink(path)) {
            res.sendError(404);
            return;
        }
        String type = name.endsWith(".png") ? "image/png" : name.endsWith(".webp") ? "image/webp" : "image/jpeg";
        res.setContentType(type);
        res.setHeader("X-Content-Type-Options", "nosniff");
        res.setHeader("Cache-Control", "public, max-age=3600");
        res.setContentLengthLong(Files.size(path));
        try (var in = Files.newInputStream(path); var out = res.getOutputStream()) {
            in.transferTo(out);
        }
    }
}
