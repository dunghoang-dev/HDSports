package model;

import java.util.*;

/** Giỏ hàng lưu session; khóa duy nhất là variantId. */
public class Cart implements java.io.Serializable {
    private static final long serialVersionUID = 1L;

    private final Map<Long, CartItem> items = new LinkedHashMap<>();

    public synchronized Collection<CartItem> getItems() {
        return Collections.unmodifiableList(new ArrayList<>(items.values()));
    }

    public synchronized int getTotalQuantity() {
        return items.values().stream().mapToInt(CartItem::getQuantity).sum();
    }

    public synchronized long getSubtotal() {
        return items.values().stream().mapToLong(CartItem::getLineTotal).sum();
    }

    public synchronized boolean isEmpty() {
        return items.isEmpty();
    }

    public synchronized void add(CartItem item) {
        if (item == null || item.getStock() < 1 || item.getQuantity() < 1)
            throw new IllegalArgumentException("Sản phẩm hết hàng hoặc số lượng sai");

        CartItem existing = items.get(item.getVariantId());

        int qty = item.getQuantity() + (existing == null ? 0 : existing.getQuantity());

        if (qty > Math.min(99, item.getStock()))
            throw new IllegalArgumentException("Vượt quá tồn kho");

        if (existing == null)
            items.put(item.getVariantId(), item);
        else
            existing.setQuantity(qty);
    }

    public synchronized void update(long variantId, int qty, int currentStock) {
        CartItem item = items.get(variantId);

        if (item == null)
            throw new IllegalArgumentException("Không tìm thấy sản phẩm");

        if (qty < 1 || qty > Math.min(99, currentStock))
            throw new IllegalArgumentException("Số lượng không hợp lệ");

        item.setStock(currentStock);
        item.setQuantity(qty);
    }

    public synchronized void delete(long variantId) {
        items.remove(variantId);
    }

    public synchronized void clear() {
        items.clear();
    }

    /**
     * Đổi biến thể: kiểm tra cùng sản phẩm và gộp dòng đã có, không vượt tồn kho.
     */
    public synchronized void changeVariant(long oldVariantId, CartItem replacement) {
        CartItem old = items.get(oldVariantId);
        if (old == null)
            throw new IllegalArgumentException("Sản phẩm không còn trong giỏ");
        if (replacement == null || replacement.getProductId() != old.getProductId())
            throw new IllegalArgumentException("Không thể chuyển sang biến thể của sản phẩm khác");
        if (replacement.getStock() < 1)
            throw new IllegalArgumentException("Biến thể đã hết hàng");
        if (oldVariantId == replacement.getVariantId())
            return;
        CartItem existing = items.get(replacement.getVariantId());
        int amount = old.getQuantity() + (existing == null ? 0 : existing.getQuantity());
        if (amount > Math.min(99, replacement.getStock()))
            throw new IllegalArgumentException("Không đủ tồn kho để đổi màu/size (tối đa "
                    + Math.min(99, replacement.getStock()) + ")");
        // Chỉ thay đổi sau khi tất cả điều kiện hợp lệ, tránh mất sản phẩm.
        items.remove(oldVariantId);
        if (existing == null) {
            replacement.setQuantity(amount);
            items.put(replacement.getVariantId(), replacement);
        } else {
            // Làm mới thông tin và tồn kho của biến thể đích.
            items.remove(replacement.getVariantId());
            replacement.setQuantity(amount);
            items.put(replacement.getVariantId(), replacement);
        }
    }

}
