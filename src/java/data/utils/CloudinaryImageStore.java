package data.utils;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Image storage for the Render deployment. Existing static and Docker-baked images
 * are still served by the original servlets; new cloud-* images are redirected
 * to Cloudinary using a deterministic, validated public ID.
 *
 * A relative uploads/... reference is retained in TiDB so existing JSPs and
 * order_items image snapshots need no schema or rendering changes.
 */
public final class CloudinaryImageStore {
    private static final Logger LOG = Logger.getLogger(CloudinaryImageStore.class.getName());
    private static final String ENABLED = "HDSPORTS_CLOUDINARY_ENABLED";
    private static final String CLOUD_NAME = "HDSPORTS_CLOUDINARY_CLOUD_NAME";
    private static final String API_KEY = "HDSPORTS_CLOUDINARY_API_KEY";
    private static final String API_SECRET = "HDSPORTS_CLOUDINARY_API_SECRET";

    private CloudinaryImageStore() { }

    public static boolean enabled() {
        return "true".equalsIgnoreCase(System.getenv(ENABLED));
    }

    private static String config(String name) throws IOException {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IOException("Thiếu cấu hình Cloudinary: " + name);
        }
        return value.trim();
    }

    private static String cloudName() throws IOException {
        String name = config(CLOUD_NAME);
        if (!name.matches("[a-zA-Z0-9_-]{1,80}")) {
            throw new IOException("Cloudinary cloud name không hợp lệ");
        }
        return name;
    }

    private static Cloudinary client() throws IOException {
        String key = config(API_KEY);
        String secret = config(API_SECRET);
        if (!key.matches("[0-9]{3,30}")) {
            throw new IOException("Cloudinary API Key không hợp lệ");
        }
        return new Cloudinary(ObjectUtils.asMap(
                "cloud_name", cloudName(), "api_key", key, "api_secret", secret,
                "secure", true));
    }

    private static String prefix(String kind) {
        return switch (kind) {
            case "products" -> "cloud-product-";
            case "categories" -> "cloud-category-";
            case "brands" -> "cloud-brand-";
            default -> throw new IllegalArgumentException("Loại ảnh không hợp lệ");
        };
    }

    private static boolean allowed(String kind, String name) {
        return name != null && name.matches(prefix(kind) + "[a-f0-9]{32}\\.(jpg|png|webp)");
    }

    /** Called only AFTER the existing extension, MIME, magic-byte and size checks. */
    public static String upload(Part part, String kind, String ext) throws IOException {
        if (!enabled()) throw new IOException("Cloudinary chưa bật");
        if (!ext.matches("jpg|png|webp")) throw new IOException("Định dạng ảnh không hợp lệ");
        String name = prefix(kind) + UUID.randomUUID().toString().replace("-", "") + "." + ext;
        String publicId = "hdsports/" + kind + "/" + name.substring(0, name.lastIndexOf('.'));
        try {
            byte[] bytes;
            try (var in = part.getInputStream()) {
                bytes = in.readAllBytes();
            }
            if (bytes.length == 0 || bytes.length > 3L * 1024 * 1024) {
                throw new IOException("Dung lượng ảnh Cloudinary không hợp lệ");
            }
            @SuppressWarnings("rawtypes")
            Map response = client().uploader().upload(bytes, ObjectUtils.asMap(
                    "public_id", publicId,
                    "overwrite", false,
                    "resource_type", "image"));
            if (!publicId.equals(response.get("public_id"))) {
                LOG.warning("Cloudinary public_id không khớp với yêu cầu");
                throw new IOException("Cloudinary trả về mã ảnh không hợp lệ");
            }
            String returnedFormat = String.valueOf(response.get("format")).toLowerCase(Locale.ROOT);
            if (!ext.equals(returnedFormat)) {
                LOG.warning("Cloudinary định dạng ảnh không khớp: " + returnedFormat);
                throw new IOException("Cloudinary trả về định dạng ảnh không phù hợp");
            }
            return "uploads/" + kind + "/" + name;
        } catch (IOException e) {
            throw e;
        } catch (Exception e) {
            LOG.log(Level.WARNING, "Cloudinary upload failed (credentials excluded)", e.getClass().getName());
            throw new IOException("Không thể upload ảnh lên Cloudinary, kiểm tra cấu hình/kết nối", e);
        }
    }

    /** Cloudinary image URL for a trusted, server-generated upload name only. */
    public static String deliveryUrl(String kind, String name) throws IOException {
        if (!allowed(kind, name)) throw new IOException("Tên ảnh không hợp lệ");
        return "https://res.cloudinary.com/" + cloudName() + "/image/upload/hdsports/" + kind + "/" + name;
    }

    /** Remove only a newly uploaded image when the subsequent database save fails. */
    public static void deleteIfOwned(String value, String kind) {
        String prefix = "uploads/" + kind + "/";
        if (value == null || !value.startsWith(prefix)) return;
        String name = value.substring(prefix.length());
        if (!allowed(kind, name)) return;
        String publicId = "hdsports/" + kind + "/" + name.substring(0, name.lastIndexOf('.'));
        try {
            client().uploader().destroy(publicId, ObjectUtils.emptyMap());
        } catch (Exception e) {
            // DB was not updated; log for orphan cleanup but never expose credentials.
            LOG.log(Level.WARNING, "Cloudinary orphan image cleanup failed: " + publicId, e.getClass().getName());
        }
    }
}
