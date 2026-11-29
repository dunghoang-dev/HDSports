package model;

/** Dữ liệu Coupon; không chứa logic SQL. */
public class Coupon {
    private long id;
    private String code;
    private int discountPercent;
    private Long maxDiscount;
    private long minOrder;
    private java.time.LocalDateTime expiresAt;
    private boolean active;

    public Coupon() {
    }

    public long getId() {
        return id;
    }

    public void setId(long value) {
        this.id = value;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String value) {
        this.code = value;
    }

    public int getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(int value) {
        this.discountPercent = value;
    }

    public Long getMaxDiscount() {
        return maxDiscount;
    }

    public void setMaxDiscount(Long value) {
        this.maxDiscount = value;
    }

    public long getMinOrder() {
        return minOrder;
    }

    public void setMinOrder(long value) {
        this.minOrder = value;
    }

    public java.time.LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(java.time.LocalDateTime value) {
        this.expiresAt = value;
    }

    // SỬA A5: trạng thái hiển thị chỉ tính từ dữ liệu hiện có, không thêm cột DB.
    public String getAdminStatus() {
        if (!active)
            return "off";
        return expiresAt != null && expiresAt.isAfter(java.time.LocalDateTime.now()) ? "active" : "expired";
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean value) {
        this.active = value;
    }
}
