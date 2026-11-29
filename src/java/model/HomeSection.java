package model;

import java.util.*;

public class HomeSection {
    private final Category category;
    private final List<Product> products;

    public HomeSection(Category c, List<Product> p) {
        category = c;
        products = p;
    }

    public Category getCategory() {
        return category;
    }

    public List<Product> getProducts() {
        return products;
    }
}
