package com.example.myapplicationfinal;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplicationfinal.bean.CartItem;
import com.example.myapplicationfinal.bean.Product;
import com.example.myapplicationfinal.ui.CartAdapter;
import com.example.myapplicationfinal.ui.OnCartChangedListener;
import com.example.myapplicationfinal.util.CartManager;
import com.example.myapplicationfinal.util.OrderManager;
import com.example.myapplicationfinal.util.ProductManager;
import com.example.myapplicationfinal.util.SharedPrefManager;

import java.util.List;

// 实现自定义的回调接口
public class CartActivity extends AppCompatActivity implements OnCartChangedListener {
    private RecyclerView rvCart;
    private TextView tvEmpty, tvTotalPrice;
    private CheckBox cbSelectAll;
    private Button btnCheckout;
    private CartManager cartManager;
    private CartAdapter adapter;
    private SharedPrefManager sharedPrefManager;
    private ProductManager productManager;
    private OrderManager orderManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        // 初始化工具类
        sharedPrefManager = SharedPrefManager.getInstance(this);
        cartManager = CartManager.getInstance(this);
        productManager = ProductManager.getInstance(this);

        // 初始化OrderManager
        SharedPreferences orderPrefs = getSharedPreferences("order_pref", Context.MODE_PRIVATE);
        orderManager = OrderManager.getInstance(orderPrefs);

        // 初始化视图
        initViews();
        loadCartItems();
    }

    private void initViews() {
        rvCart = findViewById(R.id.rv_cart);
        tvEmpty = findViewById(R.id.tv_empty);
        tvTotalPrice = findViewById(R.id.tv_total_price);
        cbSelectAll = findViewById(R.id.cb_select_all);
        btnCheckout = findViewById(R.id.btn_checkout);

        rvCart.setLayoutManager(new LinearLayoutManager(this));

        // 全选按钮
        cbSelectAll.setOnCheckedChangeListener((buttonView, isChecked) -> {
            cartManager.selectAll(isChecked);
            updateCartUI();
            // 通知适配器刷新选中状态
            if (adapter != null) adapter.notifyDataSetChanged();
        });

        // 结算按钮
        btnCheckout.setOnClickListener(v -> checkout());
    }

    private void loadCartItems() {
        List<CartItem> cartItems = cartManager.getAllCartItems();
        if (cartItems.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            rvCart.setVisibility(View.GONE);
            cbSelectAll.setVisibility(View.GONE);
            btnCheckout.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rvCart.setVisibility(View.VISIBLE);
            cbSelectAll.setVisibility(View.VISIBLE);
            btnCheckout.setVisibility(View.VISIBLE);

            // 修复：使用匹配的构造器参数（上下文、数据、管理器、回调）
            adapter = new CartAdapter(this, cartItems, cartManager, this);
            rvCart.setAdapter(adapter);
        }
        updateCartUI();
    }

    /**
     * 更新购物车UI（总价、全选状态）
     */
    private void updateCartUI() {
        // 更新总价
        double total = cartManager.calculateTotalPrice();
        tvTotalPrice.setText(String.format("合计: ¥%.2f", total));

        // 更新全选状态
        List<CartItem> allItems = cartManager.getAllCartItems();
        List<CartItem> selectedItems = cartManager.getSelectedItems();
        cbSelectAll.setChecked(allItems.size() > 0 && allItems.size() == selectedItems.size());

        // 禁用/启用结算按钮
        btnCheckout.setEnabled(!selectedItems.isEmpty());
    }

    /**
     * 结算选中的商品
     */
    private void checkout() {
        List<CartItem> selectedItems = cartManager.getSelectedItems();
        if (selectedItems.isEmpty()) {
            Toast.makeText(this, "请选择要结算的商品", Toast.LENGTH_SHORT).show();
            return;
        }

        // 检查登录状态
        int userId = sharedPrefManager.getUserId();
        if (userId == -1) {
            Toast.makeText(this, "请先登录", Toast.LENGTH_SHORT).show();
            return;
        }

        // 检查库存和创建订单
        boolean allSuccess = true;
        StringBuilder errorMessage = new StringBuilder();

        for (CartItem item : selectedItems) {
            Product product = productManager.getProductById(item.getProductId());
            if (product == null) {
                allSuccess = false;
                errorMessage.append("商品不存在\n");
                break;
            }

            // 检查库存
            if (product.getStock() < item.getQuantity()) {
                allSuccess = false;
                errorMessage.append(String.format("商品【%s】库存不足，当前库存：%d\n",
                        product.getTitle(), product.getStock()));
                continue;
            }

            // 计算单个商品的总价
            double itemTotalPrice = product.getGroupPrice() * item.getQuantity();

            // 创建订单（groupId为0表示直接购买）
            boolean orderCreated = orderManager.createOrder(
                    item.getProductId(),
                    0, // 非拼团订单
                    userId,
                    item.getQuantity(),
                    itemTotalPrice
            );

            if (orderCreated) {
                // 减少库存
                productManager.decreaseStock(item.getProductId(), item.getQuantity());
            } else {
                allSuccess = false;
                errorMessage.append(String.format("商品【%s】下单失败\n", product.getTitle()));
            }
        }

        if (allSuccess) {
            // 清空已结算商品
            cartManager.clearSelectedItems();
            Toast.makeText(this, "下单成功！订单已创建", Toast.LENGTH_SHORT).show();
            // 刷新购物车
            loadCartItems();
        } else {
            String error = errorMessage.toString();
            Toast.makeText(this, error.isEmpty() ? "下单失败，请重试" : error, Toast.LENGTH_LONG).show();
        }
    }

    // 实现接口方法：购物车数据变化时调用
    @Override
    public void onChanged() {
        updateCartUI();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCartItems(); // 重新加载数据
    }
}