
package com.shopkart.dto;

public class CartItemResponse {

    private int cartItemId;
    private int productId;
    private String productName;
    private String brand;
    private double price;
    private int quantity;

    public CartItemResponse(int cartItemId, int productId,
            String productName, String brand,
            double price, int quantity) {

        this.cartItemId = cartItemId;
        this.productId = productId;
        this.productName = productName;
        this.brand = brand;
        this.price = price;
        this.quantity = quantity;
    }

    public int getCartItemId() {
        return cartItemId;
    }

    public int getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public String getBrand() {
        return brand;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }
}
