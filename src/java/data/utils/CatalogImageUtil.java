package data.utils;

import jakarta.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.Locale;
import java.util.UUID;
import javax.imageio.ImageIO;

/** Upload ảnh bộ môn/thương hiệu trong project ngoài web. */
public final class CatalogImageUtil {
    public static final long MAX_BYTES = 3L * 1024 * 1024;

    private CatalogImageUtil() {
    }

    public static Path directory(String kind) throws IOException {
        if (!"categories".equals(kind) && !"brands".equals(kind))
            throw new IOException("Loại thư mục ảnh không hợp lệ");
        String root = System.getProperty("hdsports.project.dir");
        if (root == null || root.isBlank())
            root = System.getenv("HDSPORTS_PROJECT_DIR");
        if (root == null || root.isBlank())
            throw new IOException("Chưa cấu hình HDSPORTS_PROJECT_DIR");
        Path base = Paths.get(root).toAbsolutePath().normalize();
        Path uploads = base.resolve("uploads");
        Path folder = uploads.resolve(kind);
        Files.createDirectories(folder);
        if (Files.isSymbolicLink(uploads) || Files.isSymbolicLink(folder))
            throw new IOException("Thư mục lưu ảnh không an toàn");
        return folder;
    }

    public static String save(Part part, String kind) throws IOException {
        if (part == null || part.getSize() == 0)
            return null;
        if (part.getSize() > MAX_BYTES)
            throw new IllegalArgumentException("Ảnh không được vượt quá 3 MB");
        String file = part.getSubmittedFileName();
        if (file == null)
            throw new IllegalArgumentException("Vui lòng chọn ảnh hợp lệ");
        String lower = file.toLowerCase(Locale.ROOT);
        String ext = lower.endsWith(".jpg") || lower.endsWith(".jpeg") ? "jpg"
                : lower.endsWith(".png") ? "png" : lower.endsWith(".webp") ? "webp" : null;
        if (ext == null)
            throw new IllegalArgumentException("Chỉ hỗ trợ JPG, JPEG, PNG, WebP");
        String mime = part.getContentType();
        if (mime == null || !(ext.equals("jpg") && "image/jpeg".equalsIgnoreCase(mime)
                || ext.equals("png") && "image/png".equalsIgnoreCase(mime)
                || ext.equals("webp") && "image/webp".equalsIgnoreCase(mime)))
            throw new IllegalArgumentException("Kiểu dữ liệu ảnh không hợp lệ");
        byte[] signature = new byte[12];
        try (InputStream in = part.getInputStream()) {
            if (in.readNBytes(signature, 0, 12) < 12)
                throw new IllegalArgumentException("File ảnh không hợp lệ");
        }
        boolean jpg = (signature[0] & 255) == 255 && (signature[1] & 255) == 216 && (signature[2] & 255) == 255;
        boolean png = (signature[0] & 255) == 137 && signature[1] == 80 && signature[2] == 78 && signature[3] == 71 &&
                signature[4] == 13 && signature[5] == 10 && signature[6] == 26 && signature[7] == 10;
        boolean webp = signature[0] == 'R' && signature[1] == 'I' && signature[2] == 'F' && signature[3] == 'F' &&
                signature[8] == 'W' && signature[9] == 'E' && signature[10] == 'B' && signature[11] == 'P';
        if (!(ext.equals("jpg") && jpg || ext.equals("png") && png || ext.equals("webp") && webp))
            throw new IllegalArgumentException("Nội dung ảnh không khớp định dạng");
        if (!"webp".equals(ext))
            try (InputStream in = part.getInputStream()) {
                if (ImageIO.read(in) == null)
                    throw new IllegalArgumentException("Không thể đọc ảnh");
            }
        // Keep legacy uploads and web/assets paths unchanged.
        if (CloudinaryImageStore.enabled())
            return CloudinaryImageStore.upload(part, kind, ext);
        Path dir = directory(kind);
        String prefix = "categories".equals(kind) ? "category-" : "brand-";
        String name = prefix + UUID.randomUUID().toString().replace("-", "") + "." + ext;
        Path target = dir.resolve(name);
        try (InputStream in = part.getInputStream()) {
            Files.copy(in, target);
        } catch (IOException | RuntimeException e) {
            Files.deleteIfExists(target);
            throw e;
        }
        return "uploads/" + kind + "/" + name;
    }

    public static void deleteIfOwned(String image) {
        if (image != null && image.matches("uploads/(categories/cloud-category|brands/cloud-brand)-[a-f0-9]{32}\\.(jpg|png|webp)")) {
            String kind = image.startsWith("uploads/categories/") ? "categories" : "brands";
            CloudinaryImageStore.deleteIfOwned(image, kind);
            return;
        }

        if (image == null || !image.matches("uploads/(categories/category|brands/brand)-[a-f0-9]{32}\\.(jpg|png|webp)"))
            return;
        String kind = image.startsWith("uploads/categories/") ? "categories" : "brands";
        try {
            Files.deleteIfExists(directory(kind).resolve(image.substring(image.lastIndexOf('/') + 1)));
        } catch (IOException ignored) {
            /* Không xóa ảnh cũ tham chiếu bởi bản ghi khác. */ }
    }
}