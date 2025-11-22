package com.example.myapplicationfinal.util;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.myapplicationfinal.bean.CartItem;
import com.example.myapplicationfinal.bean.Product;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class CartManager {
    private static volatile CartManager instance;
    private final SharedPreferences sharedPreferences;
    private final Gson gson;
    private final ProductManager productManager;

    private static final String PREF_NAME = "cart_pref";
    private static final String KEY_CART_ITEMS = "cart_items";
    private static final String KEY_LAST_ITEM_ID = "last_item_id";

    private CartManager(Context context) {
        this.sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        this.gson = new Gson();
        this.productManager = ProductManager.getInstance(context);
    }

    public static CartManager getInstance(Context context) {
        if (instance == null) {
            synchronized (CartManager.class) {
                if (instance == null) {
                    instance = new CartManager(context.getApplicationContext());
                }
            }
        }
        return instance;
    }

    // 添加商品到购物车
    public boolean addToCart(int productId, int quantity) {
        try {
            if (quantity <= 0) return false;
            Product product = productManager.getProductById(productId);
            if (product == null || product.getStock() < quantity) return false;

            List<CartItem> cartItems = getAllCartItems();
            boolean isExist = false;
            for (CartItem item : cartItems) {
                if (item.getProductId() == productId) {
                    int newQuantity = item.getQuantity() + quantity;
                    item.setQuantity(Math.min(newQuantity, product.getStock()));
                    isExist = true;
                    break;
                }
            }
            if (!isExist) {
                CartItem newItem = new CartItem(productId, quantity);
                newItem.setId(generateItemId());
                cartItems.add(newItem);
            }
            saveCartItems(cartItems);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 更新商品数量
    public boolean updateQuantity(int itemId, int newQuantity) {
        try {
            if (newQuantity <= 0) return false;
            List<CartItem> cartItems = getAllCartItems();
            for (CartItem item : cartItems) {
                if (item.getId() == itemId) {
                    Product product = productManager.getProductById(item.getProductId());
                    if (product != null && newQuantity <= product.getStock()) {
                        item.setQuantity(newQuantity);
                        saveCartItems(cartItems);
                        return true;
                    }
                }
            }
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 更新选中状态
    public void updateSelectedStatus(int itemId, boolean isSelected) {
        List<CartItem> cartItems = getAllCartItems();
        for (CartItem item : cartItems) {
            if (item.getId() == itemId) {
                item.setSelected(isSelected);
                saveCartItems(cartItems);
                break;
            }
        }
    }

    // 全选/取消全选
    public void selectAll(boolean selectAll) {
        List<CartItem> cartItems = getAllCartItems();
        for (CartItem item : cartItems) {
            item.setSelected(selectAll);
        }
        saveCartItems(cartItems);
    }

    // 移除购物车项
    public boolean removeCartItem(int itemId) {
        List<CartItem> cartItems = getAllCartItems();
        boolean removed = false;
        Iterator<CartItem> iterator = cartItems.iterator();
        while (iterator.hasNext()) {
            CartItem item = iterator.next();
            if (item.getId() == itemId) {
                iterator.remove();
                removed = true;
                break;
            }
        }
        if (removed) saveCartItems(cartItems);
        return removed;
    }

    // 清空选中项
    public void clearSelectedItems() {
        List<CartItem> cartItems = getAllCartItems();
        Iterator<CartItem> iterator = cartItems.iterator();
        while (iterator.hasNext()) {
            if (iterator.next().isSelected()) {
                iterator.remove();
            }
        }
        saveCartItems(cartItems);
    }

    // 获取所有购物车项
    public List<CartItem> getAllCartItems() {
        try {
            String json = sharedPreferences.getString(KEY_CART_ITEMS, "[]");
            Type type = new TypeToken<List<CartItem>>() {}.getType();
            List<CartItem> items = gson.fromJson(json, type);
            return items != null ? items : new ArrayList<>();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // 获取选中项
    public List<CartItem> getSelectedItems() {
        List<CartItem> selected = new ArrayList<>();
        for (CartItem item : getAllCartItems()) {
            if (item.isSelected()) selected.add(item);
        }
        return selected;
    }

    // 计算选中项总价
    public double calculateTotalPrice() {
        double total = 0;
        for (CartItem item : getSelectedItems()) {
            Product product = productManager.getProductById(item.getProductId());
            if (product != null) total += product.getGroupPrice() * item.getQuantity();
        }
        return total;
    }

    // 获取选中项总数
    public int getSelectedCount() {
        int count = 0;
        for (CartItem item : getSelectedItems()) count += item.getQuantity();
        return count;
    }

    // 生成购物车项ID
    private int generateItemId() {
        int lastId = sharedPreferences.getInt(KEY_LAST_ITEM_ID, 2000);
        int newId = lastId + 1;
        sharedPreferences.edit().putInt(KEY_LAST_ITEM_ID, newId).apply();
        return newId;
    }

    // 保存购物车数据
    private void saveCartItems(List<CartItem> items) {
        try {
            String json = gson.toJson(items);
            sharedPreferences.edit().putString(KEY_CART_ITEMS, json).apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}