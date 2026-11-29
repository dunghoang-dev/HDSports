package model;

/** Dữ liệu Product; không chứa logic SQL. */
public class Product {
    private long id;
    private long idCategory;
    private long idType;
    private long idBrand;
    private String name;
    private String image;
    private String description;
    private String gender;
    private String status;
    private String brandName;
    private String categoryName;
    private String typeName;
    private long totalStock;
    private long price;
    private Long oldPrice;
    private boolean active;
    private java.time.LocalDateTime createdAt;
    private java.util.List<ProductVariant> variants;

    public Product() {
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String value) {
        categoryName = value;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String value) {
        typeName = value;
    }

    public long getTotalStock() {
        return totalStock;
    }

    public void setTotalStock(long value) {
        totalStock = value;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getIdCategory() {
        return idCategory;
    }

    public void setIdCategory(long idCategory) {
        this.idCategory = idCategory;
    }

    public long getIdType() {
        return idType;
    }

    public void setIdType(long idType) {
        this.idType = idType;
    }

    public long getIdBrand() {
        return idBrand;
    }

    public void setIdBrand(long idBrand) {
        this.idBrand = idBrand;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getBrandName() {
        return brandName;
    }

    public void setBrandName(String brandName) {
        this.brandName = brandName;
    }

    public long getPrice() {
        return price;
    }

    public void setPrice(long price) {
        this.price = price;
    }

    public Long getOldPrice() {
        return oldPrice;
    }

    public void setOldPrice(Long oldPrice) {
        this.oldPrice = oldPrice;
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

    public java.util.List<ProductVariant> getVariants() {
        return variants;
    }

    public void setVariants(java.util.List<ProductVariant> value) {
        this.variants = value;
    }

}
