package com.example.myapplicationfinal.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myapplicationfinal.R;
import com.example.myapplicationfinal.bean.CartItem;
import com.example.myapplicationfinal.util.CartManager;
import java.util.List;

// 实现接口（此时接口已在单独文件中定义）
public class CartActivity extends AppCompatActivity implements OnCartChangedListener {
    private RecyclerView rvCart;
    private TextView tvEmpty, tvTotalPrice;
    private CheckBox cbSelectAll;
    private Button btnCheckout;
    private CartManager cartManager;
    private CartAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        // 初始化购物车管理器
        cartManager = CartManager.getInstance(this);
        // 初始化视图
        initViews();
        // 加载购物车数据
        loadCartItems();
    }

    private void initViews() {
        rvCart = findViewById(R.id.rv_cart);
        tvEmpty = findViewById(R.id.tv_empty);
        tvTotalPrice = findViewById(R.id.tv_total_price);
        cbSelectAll = findViewById(R.id.cb_select_all);
        btnCheckout = findViewById(R.id.btn_checkout);

        rvCart.setLayoutManager(new LinearLayoutManager(this));

        // 全选按钮监听
        cbSelectAll.setOnCheckedChangeListener((buttonView, isChecked) -> {
            cartManager.selectAll(isChecked);
            updateCartUI();
            if (adapter != null) {
                adapter.notifyDataSetChanged();
            }
        });

        // 结算按钮监听
        btnCheckout.setOnClickListener(v -> {
            List<CartItem> selectedItems = cartManager.getSelectedItems();
            if (selectedItems.isEmpty()) {
                Toast.makeText(this, "请选择商品", Toast.LENGTH_SHORT).show();
                return;
            }
            Toast.makeText(this, "共" + selectedItems.size() + "件商品，结算成功", Toast.LENGTH_SHORT).show();
        });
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

            adapter = new CartAdapter(
                    this,
                    cartItems,
                    cartManager,
                    this // 传入当前Activity作为监听器
            );
            rvCart.setAdapter(adapter);
        }
        updateCartUI();
    }

    private void updateCartUI() {
        double totalPrice = cartManager.calculateTotalPrice();
        tvTotalPrice.setText(String.format("合计: ¥%.2f", totalPrice));

        List<CartItem> allItems = cartManager.getAllCartItems();
        List<CartItem> selectedItems = cartManager.getSelectedItems();
        boolean isAllSelected = allItems.size() > 0 && allItems.size() == selectedItems.size();
        if (cbSelectAll.isChecked() != isAllSelected) {
            cbSelectAll.setChecked(isAllSelected);
        }

        btnCheckout.setEnabled(!selectedItems.isEmpty());
    }

    // 实现接口的回调方法
    @Override
    public void onChanged() {
        runOnUiThread(this::updateCartUI); // 主线程更新UI
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCartItems(); // 重新加载数据
    }
}