package model;

public class FilterColor {
    private final String name, hex;

    public FilterColor(String name, String hex) {
        this.name = name;
        this.hex = hex;
    }

    public String getName() {
        return name;
    }

    public String getHex() {
        return hex;
    }
}
