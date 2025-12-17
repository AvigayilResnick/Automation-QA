//package utils;
//
///**
// * מייצג שורה אחת בעגלת הקניות.
// */
//public class CartItem {
//    private String name;
//    private double unitPrice;
//    private int quantity;
//    private double lineTotal;
//
//    public CartItem(String name, double unitPrice, int quantity, double lineTotal) {
//        this.name = name;
//        this.unitPrice = unitPrice;
//        this.quantity = quantity;
//        this.lineTotal = lineTotal;
//    }
//
//    public String getName() {
//        return name;
//    }
//
//    public double getUnitPrice() {
//        return unitPrice;
//    }
//
//    public int getQuantity() {
//        return quantity;
//    }
//
//    public double getLineTotal() {
//        return lineTotal;
//    }
//}

package utils;

public class CartItem {

    private final String name;
    private final double unitPrice;
    private final int quantity;

    public CartItem(String name, double unitPrice, int quantity) {
        this.name = name;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public String getName() {
        return name;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }
}