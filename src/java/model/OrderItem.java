package model;

/** Dữ liệu OrderItem; không chứa logic SQL. */
public class OrderItem {
    private long id;
    private long idOrder;
    private Long idProduct;
    private Long idVariant;
    private String productName;
    private String image;
    private String size;
    private String color;
    private long price;
    private int quantity;
    
    public OrderItem() {}
    
    public long getId() { 
        return id; 
    }
    
    public void setId(long value) { 
        this.id = value; 
    }
    
    public long getIdOrder() { 
        return idOrder; 
    }
    
    public void setIdOrder(long value) { 
        this.idOrder = value; 
    }
    
    public Long getIdProduct() { 
        return idProduct; 
    }
    
    public void setIdProduct(Long value) { 
        this.idProduct = value; 
    }
    
    public Long getIdVariant() { 
        return idVariant; 
    }
    public void setIdVariant(Long value) { 
        this.idVariant = value; 
    }
    
    public String getProductName() { 
        return productName; 
    }
    
    public void setProductName(String value) { 
        this.productName = value; 
    }
    
    public String getImage() { 
        return image; 
    }
    
    public void setImage(String value) { 
        this.image = value; 
    }
    
    public String getSize() { 
        return size; 
    }
    
    public void setSize(String value) { 
        this.size = value; 
    }
    
    public String getColor() { 
        return color; 
    }
    
    public void setColor(String value) { 
        this.color = value; 
    }
    
    public long getPrice() { 
        return price; 
    }
    
    public void setPrice(long value) { 
        this.price = value; 
    }
    
    public int getQuantity() { 
        return quantity; 
    }
    
    public void setQuantity(int value) { 
        this.quantity = value; 
    }
}
