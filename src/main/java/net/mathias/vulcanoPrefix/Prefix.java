package net.mathias.vulcanoPrefix;

public class Prefix {

    private final String id;
    private final String name;
    private final String prefix;
    private final double price;
    private final String permission;

    public Prefix(String id, String name, String prefix, double price, String permission) {
        this.id = id;
        this.name = name;
        this.prefix = prefix;
        this.price = price;
        this.permission = permission;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPrefix() {
        return prefix;
    }

    public double getPrice() {
        return price;
    }

    public String getPermission() {
        return permission;
    }
}
