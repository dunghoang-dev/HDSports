package model;

/** Dữ liệu Order; không chứa logic SQL. */
public class Order {
    private long id;
    private long idUser;
    private long subtotal;
    private long discount;
    private long total;
    private String orderCode;
    private String receiverName;
    private String receiverPhone;
    private String province;
    private String district;
    private String ward;
    private String address;
    private String note;
    private String paymentMethod;
    private String paymentStatus;
    private String couponCode;
    private String status;
    private java.time.LocalDateTime createdAt;
    private java.util.List<OrderItem> items;
    
    public Order() {}

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getIdUser() {
        return idUser;
    }

    public void setIdUser(long idUser) {
        this.idUser = idUser;
    }

    public long getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(long subtotal) {
        this.subtotal = subtotal;
    }

    public long getDiscount() {
        return discount;
    }

    public void setDiscount(long discount) {
        this.discount = discount;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public String getOrderCode() {
        return orderCode;
    }

    public void setOrderCode(String orderCode) {
        this.orderCode = orderCode;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }

    public String getReceiverPhone() {
        return receiverPhone;
    }

    public void setReceiverPhone(String receiverPhone) {
        this.receiverPhone = receiverPhone;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getWard() {
        return ward;
    }

    public void setWard(String ward) {
        this.ward = ward;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String s) { paymentStatus=s; }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getCouponCode() {
        return couponCode;
    }

    public void setCouponCode(String couponCode) {
        this.couponCode = couponCode;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public java.time.LocalDateTime getCreatedAt() { 
        return createdAt; 
    }
    
    public void setCreatedAt(java.time.LocalDateTime value) { 
        this.createdAt = value; 
    }
    
    public java.util.List<OrderItem> getItems() { 
        return items; 
    }
    
    public void setItems(java.util.List<OrderItem> value) { 
        this.items = value; 
    }
}
