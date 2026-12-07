package data.utils;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.Locale;
import java.util.UUID;
import javax.imageio.ImageIO;

/** Quản lý ảnh upload ngoài thư mục web, nhưng nằm trong project. */
public final class ProductImageUtil {
    public static final long MAX_BYTES = 3L * 1024 * 1024;

    private ProductImageUtil() {
    }

    public static Path directory() throws IOException {
        // Cấu hình qua -Dhdsports.project.dir=... hoặc HDSPORTS_PROJECT_DIR.
        String root = System.getProperty("hdsports.project.dir");
        if (root == null || root.isBlank())
            root = System.getenv("HDSPORTS_PROJECT_DIR");
        if (root == null || root.isBlank())
            throw new IOException("Chưa đặt HDSPORTS_PROJECT_DIR trỏ tới thư mục gốc HDSports");
        Path dir = Paths.get(root).toAbsolutePath().normalize().resolve("uploads").resolve("products");
        Files.createDirectories(dir);
        if (Files.isSymbolicLink(dir))
            throw new IOException("Thư mục uploads không hợp lệ");
        return dir;
    }

    public static String save(Part part) throws IOException, ServletException {
        if (part == null || part.getSize() == 0)
            return null;
        if (part.getSize() > MAX_BYTES)
            throw new IllegalArgumentException("Ảnh tối đa 3 MB");
        String original = part.getSubmittedFileName();
        if (original == null || original.isBlank())
            throw new IllegalArgumentException("Tên ảnh không hợp lệ");
        String lower = original.toLowerCase(Locale.ROOT);
        String ext = lower.endsWith(".jpeg") ? "jpg"
                : lower.endsWith(".jpg") ? "jpg"
                        : lower.endsWith(".png") ? "png" : lower.endsWith(".webp") ? "webp" : null;
        if (ext == null)
            throw new IllegalArgumentException("Chỉ nhận JPG, JPEG, PNG và WebP");
        String mime = part.getContentType();
        if (mime == null || !(ext.equals("jpg") && mime.equalsIgnoreCase("image/jpeg")
                || ext.equals("png") && mime.equalsIgnoreCase("image/png")
                || ext.equals("webp") && mime.equalsIgnoreCase("image/webp")))
            throw new IllegalArgumentException("Loại nội dung ảnh không phù hợp");
        // Kiểm tra magic bytes; không tin chỉ tên file hoặc Content-Type.
        byte[] signature = new byte[12];
        try (InputStream in = part.getInputStream()) {
            if (in.readNBytes(signature, 0, 12) < 12)
                throw new IllegalArgumentException("Ảnh không hợp lệ");
        }
        boolean jpg = (signature[0] & 255) == 0xff && (signature[1] & 255) == 0xd8 && (signature[2] & 255) == 0xff;
        boolean png = (signature[0] & 255) == 137 && signature[1] == 80 && signature[2] == 78 && signature[3] == 71
                && signature[4] == 13 && signature[5] == 10 && signature[6] == 26 && signature[7] == 10;
        boolean webp = signature[0] == 'R' && signature[1] == 'I' && signature[2] == 'F' && signature[3] == 'F'
                && signature[8] == 'W' && signature[9] == 'E' && signature[10] == 'B' && signature[11] == 'P';
        if (!(ext.equals("jpg") && jpg || ext.equals("png") && png || ext.equals("webp") && webp))
            throw new IllegalArgumentException("Nội dung ảnh không khớp định dạng");
        // Java ImageIO mặc định không đọc được WebP; WebP được xác minh RIFF/WEBP.
        if (!ext.equals("webp")) {
            try (InputStream in = part.getInputStream()) {
                if (ImageIO.read(in) == null)
                    throw new IllegalArgumentException("Không đọc được ảnh");
            }
        }
        // Preserve old local/Docker images; only new images go to Cloudinary when enabled.
        if (CloudinaryImageStore.enabled())
            return CloudinaryImageStore.upload(part, "products", ext);
        Path dir = directory();
        String name = "product-" + UUID.randomUUID().toString().replace("-", "") + "." + ext;
        Path target = dir.resolve(name);
        try (InputStream in = part.getInputStream()) {
            Files.copy(in, target);
        } catch (IOException | RuntimeException e) {
            Files.deleteIfExists(target);
            throw e;
        }
        return "uploads/products/" + name;
    }

    public static void deleteIfOwned(String image) {
        if (image != null && image.matches("uploads/products/cloud-product-[a-f0-9]{32}\\.(jpg|png|webp)")) {
            CloudinaryImageStore.deleteIfOwned(image, "products");
            return;
        }

        if (image == null || !image.matches("uploads/products/product-[a-f0-9]{32}\\.(jpg|png|webp)"))
            return;
        try {
            Files.deleteIfExists(directory().resolve(image.substring("uploads/products/".length())));
        } catch (IOException ignored) {
            /* Không ảnh hưởng giao dịch DB */ }
    }
}
