package model;

/** Dữ liệu ProductType; không chứa logic SQL. */
public class ProductType {
    private long id;
    private long idCategory;
    private String name;
    
    public ProductType() {} 
    
    public long getId() { 
        return id; 
    }
    
    public void setId(long value) {
        this.id = value; 
    }
    
    public long getIdCategory() { 
        return idCategory; 
    }
    
    public void setIdCategory(long value) { 
        this.idCategory = value; 
    }
    
    public String getName() { 
        return name; 
    }
    
    public void setName(String value) { 
        this.name = value; 
    }
}
