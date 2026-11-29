package model;

import java.util.*;

/** Đối tượng lọc đã được chuẩn hóa tại Servlet. */
public class CatalogFilter {
    private Long categoryId, typeId, brandId;
    private String gender = "", query = "", sort = "default";
    private int page = 1;
    private List<String> sizes = new ArrayList<>(), colors = new ArrayList<>();
    private List<Integer> prices = new ArrayList<>();

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long x) {
        categoryId = x;
    }

    public Long getTypeId() {
        return typeId;
    }

    public void setTypeId(Long x) {
        typeId = x;
    }

    public Long getBrandId() {
        return brandId;
    }

    public void setBrandId(Long x) {
        brandId = x;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String x) {
        gender = x;
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String x) {
        query = x;
    }

    public String getSort() {
        return sort;
    }

    public void setSort(String x) {
        sort = x;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int x) {
        page = x;
    }

    public List<String> getSizes() {
        return sizes;
    }

    public void setSizes(List<String> x) {
        sizes = x;
    }

    public List<String> getColors() {
        return colors;
    }

    public void setColors(List<String> x) {
        colors = x;
    }

    public List<Integer> getPrices() {
        return prices;
    }

    public void setPrices(List<Integer> x) {
        prices = x;
    }
}
