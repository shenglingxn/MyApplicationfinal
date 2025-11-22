package com.example.myapplicationfinal.bean;

import java.io.Serializable;

/**
 * 购物车项模型
 */
public class CartItem implements Serializable {
    private int id; // 购物车项ID
    private int productId; // 商品ID
    private int quantity; // 数量
    private boolean isSelected; // 是否选中

    // 构造方法
    public CartItem(int productId, int quantity) {
        this.productId = productId;
        this.quantity = quantity;
        this.isSelected = true; // 默认选中
    }

    // Getter和Setter
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public boolean isSelected() { return isSelected; }
    public void setSelected(boolean selected) { isSelected = selected; }
}