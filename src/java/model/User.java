package model;

/** Dữ liệu User; không chứa logic SQL. */
public class User {
    private long id;
    private String name;
    private String email;
    private String phone;
    private String password;
    private String role;
    private boolean active;
    private java.time.LocalDateTime createdAt;
    private long orderCount; // SỬA A5: số đơn phục vụ danh sách Admin, không thêm cột DB.

    public User() {
    }

    public long getOrderCount() {
        return orderCount;
    }

    public void setOrderCount(long value) {
        orderCount = value;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public java.time.LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(java.time.LocalDateTime value) {
        this.createdAt = value;
    }

}
