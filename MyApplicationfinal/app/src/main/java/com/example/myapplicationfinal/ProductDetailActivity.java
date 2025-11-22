package com.example.myapplicationfinal;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.myapplicationfinal.bean.Group;
import com.example.myapplicationfinal.bean.Order;
import com.example.myapplicationfinal.bean.Product;
import com.example.myapplicationfinal.net.Api;
import com.example.myapplicationfinal.net.RetrofitClient;
import com.example.myapplicationfinal.util.CartManager; // <-- 确保导入 CartManager
import com.example.myapplicationfinal.util.OrderManager;
import com.example.myapplicationfinal.util.ProductManager;
import com.example.myapplicationfinal.util.SharedPrefManager;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductDetailActivity extends AppCompatActivity {
    private int productId;
    private Product product;
    private int quantity = 1;
    private int maxQuantity = 99;

    private TextView tvTitle, tvGroupPrice, tvOriginalPrice, tvNum, tvTime, tvQuantity, tvStock;
    private Button btnDecrease, btnIncrease, btnCreate, btnJoin, btnOrder;
    private CountDownTimer timer;

    private SharedPrefManager sharedPrefManager;
    private ProductManager productManager;
    private OrderManager orderManager;
    private CartManager cartManager; // <-- 1. 声明 CartManager

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        // 初始化工具类
        sharedPrefManager = SharedPrefManager.getInstance(this);
        // 2. 修正 ProductManager 的初始化方式
        productManager = ProductManager.getInstance(this);
        orderManager = OrderManager.getInstance(getSharedPreferences("order_pref", MODE_PRIVATE));
        // 3. 初始化 CartManager
        cartManager = CartManager.getInstance(this);

        productId = getIntent().getIntExtra("productId", 0);
        initView();
        loadProduct();
    }

    private void initView() {
        // 初始化视图组件
        tvTitle = findViewById(R.id.tv_title);
        tvGroupPrice = findViewById(R.id.tv_group_price);
        tvOriginalPrice = findViewById(R.id.tv_original_price);
        tvNum = findViewById(R.id.tv_num);
        tvTime = findViewById(R.id.tv_time);
        tvQuantity = findViewById(R.id.tv_quantity);
        tvStock = findViewById(R.id.tv_stock);

        btnDecrease = findViewById(R.id.btn_decrease);
        btnIncrease = findViewById(R.id.btn_increase);
        btnCreate = findViewById(R.id.btn_create_group);
        btnJoin = findViewById(R.id.btn_join_group);
        btnOrder = findViewById(R.id.btn_order);

        // 设置数量选择器事件
        btnDecrease.setOnClickListener(v -> decreaseQuantity());
        btnIncrease.setOnClickListener(v -> increaseQuantity());

        // 设置按钮点击事件
        btnCreate.setOnClickListener(v -> createGroup());
        btnJoin.setOnClickListener(v -> joinGroup());
        btnOrder.setOnClickListener(v -> createDirectOrder());

        // 添加加入购物车按钮（在现有按钮下方）
        Button btnAddToCart = findViewById(R.id.btn_add_to_cart);
        btnAddToCart.setOnClickListener(v -> addToCart());
    }

    // 加入购物车逻辑
    private void addToCart() {
        int userId = getUserId();
        if (userId == -1) {
            showLoginPrompt();
            return;
        }

        if (!checkStock(quantity)) {
            return;
        }

        // 现在 cartManager 已经正确初始化，可以正常调用了
        boolean success = cartManager.addToCart(productId, quantity);
        if (success) {
            Toast.makeText(this, "已加入购物车", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "加入购物车失败", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadProduct() {
        // 从 ProductManager 获取商品详情
        Product localProduct = productManager.getProductById(productId);
        if (localProduct != null) {
            product = localProduct;
            fillView();
        } else {
            // 如果本地没有，从网络加载
            RetrofitClient.getInstance()
                    .create(Api.class)
                    .getProduct(productId)
                    .enqueue(new Callback<Product>() {
                        @Override
                        public void onResponse(Call<Product> call, Response<Product> response) {
                            if (response.isSuccessful() && response.body() != null) {
                                product = response.body();
                                fillView();
                            }
                        }

                        @Override
                        public void onFailure(Call<Product> call, Throwable t) {
                            Toast.makeText(ProductDetailActivity.this,
                                    "加载商品失败", Toast.LENGTH_SHORT).show();
                            finish();
                        }
                    });
        }
    }

    private void fillView() {
        if (product == null) return;

        tvTitle.setText(product.getTitle());
        tvGroupPrice.setText(String.format("￥%.2f", product.getGroupPrice()));

        // 显示原价（如果有）
        if (product.getPrice() > product.getGroupPrice()) {
            tvOriginalPrice.setText(String.format("原价￥%.2f", product.getPrice()));
            tvOriginalPrice.setVisibility(View.VISIBLE);
        } else {
            tvOriginalPrice.setVisibility(View.GONE);
        }

        tvNum.setText(String.format("%d人团", product.getNeedNum()));

        // 设置库存显示
        maxQuantity = Math.min(product.getStock(), 99);
        tvStock.setText(String.format("库存：%d", product.getStock()));
        tvQuantity.setText(String.valueOf(quantity)); // 初始化数量显示

        // 如果库存为0，禁用所有按钮
        if (product.getStock() <= 0) {
            btnDecrease.setEnabled(false);
            btnIncrease.setEnabled(false);
            btnCreate.setEnabled(false);
            btnJoin.setEnabled(false);
            btnOrder.setEnabled(false);
            findViewById(R.id.btn_add_to_cart).setEnabled(false); // 禁用加入购物车
            Toast.makeText(this, "商品已售罄", Toast.LENGTH_SHORT).show();
        }

        startCountDown();
    }

    // ... [其余方法保持不变] ...

    private void startCountDown() {
        if (product == null) return;

        long left = product.getEndAt() - System.currentTimeMillis();
        if (left <= 0) left = 0;
        if (timer != null) timer.cancel();
        timer = new CountDownTimer(left, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long h = millisUntilFinished / 3600_000;
                long m = (millisUntilFinished % 3600_000) / 60_000;
                long s = (millisUntilFinished % 60_000) / 1000;
                tvTime.setText(String.format("剩余 %02d:%02d:%02d", h, m, s));
            }

            @Override
            public void onFinish() {
                tvTime.setText("已结束");
                // 团购结束后禁用按钮
                btnCreate.setEnabled(false);
                btnJoin.setEnabled(false);
                btnOrder.setEnabled(false);
                findViewById(R.id.btn_add_to_cart).setEnabled(false); // 禁用加入购物车
            }
        }.start();
    }

    private void decreaseQuantity() {
        if (quantity > 1) {
            quantity--;
            updateQuantityDisplay();
        }
    }

    private void increaseQuantity() {
        if (quantity < maxQuantity) {
            quantity++;
            updateQuantityDisplay();
        } else {
            Toast.makeText(this, "已达到最大购买数量", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateQuantityDisplay() {
        tvQuantity.setText(String.valueOf(quantity));
    }

    private void createGroup() {
        int userId = getUserId();
        if (userId == -1) {
            showLoginPrompt();
            return;
        }

        // 检查库存
        if (!checkStock(quantity)) {
            return;
        }

        RetrofitClient.getInstance()
                .create(Api.class)
                .createGroup(productId, userId)
                .enqueue(new Callback<Group>() {
                    @Override
                    public void onResponse(Call<Group> call, Response<Group> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            Group group = response.body();
                            Toast.makeText(ProductDetailActivity.this,
                                    "开团成功，快去邀请好友吧", Toast.LENGTH_SHORT).show();
                            // 开团成功后创建订单
                            createOrder(group.getId(), true);
                        } else {
                            Toast.makeText(ProductDetailActivity.this,
                                    "开团失败", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Group> call, Throwable t) {
                        Toast.makeText(ProductDetailActivity.this,
                                "网络错误，请重试", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void joinGroup() {
        int userId = getUserId();
        if (userId == -1) {
            showLoginPrompt();
            return;
        }

        // 检查库存
        if (!checkStock(quantity)) {
            return;
        }

        RetrofitClient.getInstance()
                .create(Api.class)
                .listGroup(productId)
                .enqueue(new Callback<List<Group>>() {
                    @Override
                    public void onResponse(Call<List<Group>> call, Response<List<Group>> response) {
                        List<Group> list = response.body();
                        if (list != null && !list.isEmpty()) {
                            // 选择第一个可加入的团
                            createOrder(list.get(0).getId(), false);
                        } else {
                            Toast.makeText(ProductDetailActivity.this,
                                    "暂无可加入的团，请先开团", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Group>> call, Throwable t) {
                        Toast.makeText(ProductDetailActivity.this,
                                "网络错误，请重试", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void createDirectOrder() {
        int userId = getUserId();
        if (userId == -1) {
            showLoginPrompt();
            return;
        }

        // 检查库存
        if (!checkStock(quantity)) {
            return;
        }

        // 创建直接下单的订单（不关联团购组）
        createOrder(0, false); // groupId为0表示直接下单
    }

    private void createOrder(int groupId, boolean isCreator) {
        int userId = getUserId();
        if (userId == -1) {
            showLoginPrompt();
            return;
        }

        // 计算总价
        double totalPrice = product.getGroupPrice() * quantity;

        // 使用 OrderManager 创建订单
        orderManager.createOrder(productId, groupId, userId, quantity, totalPrice);

        // 减少库存
        productManager.decreaseStock(productId, quantity);

        String message;
        if (groupId == 0) {
            message = "下单成功！";
        } else if (isCreator) {
            message = "开团并下单成功！";
        } else {
            message = "参团成功！";
        }

        Toast.makeText(ProductDetailActivity.this, message, Toast.LENGTH_SHORT).show();
        finish();
    }

    private boolean checkStock(int requestedQuantity) {
        if (product.getStock() < requestedQuantity) {
            Toast.makeText(this, "库存不足，当前库存：" + product.getStock(), Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private int getUserId() {
        return sharedPrefManager.getUserId();
    }

    private void showLoginPrompt() {
        Toast.makeText(this, "请先登录", Toast.LENGTH_SHORT).show();
        // 可选：跳转到登录页面
        // Intent intent = new Intent(this, LoginActivity.class);
        // startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) {
            timer.cancel();
        }
    }
}