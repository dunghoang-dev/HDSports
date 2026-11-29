package model;

/** Mỗi dòng giỏ hàng là một biến thể (size + màu) riêng. */
public class CartItem implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
    private long variantId, productId, price;
    private String name, image, size, color;
    private int quantity, stock;
    
    public CartItem() {}
    
    public CartItem(long variantId, long productId, String name, String image, String size, String color, long price, int quantity, int stock) {
        this.variantId=variantId; 
        this.productId=productId; 
        this.name=name; 
        this.image=image;
        this.size=size; 
        this.color=color; 
        this.price=price; 
        this.quantity=quantity; 
        this.stock=stock;
    }
    public long getVariantId(){
        return variantId;
    }
    
    public long getProductId(){
        return productId;
    }
    
    public String getName(){
        return name;
    }
    
    public String getImage(){
        return image;
    }
    
    public String getSize(){
        return size;
    }
    
    public String getColor(){
        return color;
    }
    
    public long getPrice(){
        return price;
    }
    
    public int getQuantity(){
        return quantity;
    }
    
    public int getStock(){
        return stock;
    }
    
    public long getLineTotal(){
        return Math.multiplyExact(price,quantity);
    }
    
    public void setQuantity(int quantity){
        this.quantity=quantity;
    }
    
    public void setStock(int stock){
        this.stock=stock;
    }
}
