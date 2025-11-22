package com.example.myapplicationfinal.ui;

import android.content.Intent;
import android.graphics.Paint;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.myapplicationfinal.R;
import com.example.myapplicationfinal.bean.Product;
import com.example.myapplicationfinal.util.ProductManager;
import com.example.myapplicationfinal.util.CartManager;

public class ProductDetailActivity extends AppCompatActivity {
    // 控件
    private ImageView ivProduct;
    private TextView tvTitle;
    private TextView tvGroupPrice;
    private TextView tvOriginalPrice;
    private TextView tvNum;
    private TextView tvTime;
    private TextView tvQuantity;
    private TextView tvStock;
    private Button btnDecrease;
    private Button btnIncrease;
    private Button btnCreateGroup;
    private Button btnJoinGroup;
    private Button btnOrder;
    private Button btnAddToCart;

    // 数据
    private Product currentProduct;
    private int currentQuantity = 1; // 初始购买数量
    private CountDownTimer countDownTimer; // 倒计时器

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        // 初始化控件
        initViews();

        // 获取商品ID并加载详情
        int productId = getIntent().getIntExtra("product_id", -1);
        if (productId == -1) {
            Toast.makeText(this, "商品不存在", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 加载商品详情
        loadProductDetail(productId);

        // 设置数量增减监听
        setupQuantityListener();

        // 设置按钮点击事件
        setupButtonListeners();
    }

    // 初始化所有控件
    private void initViews() {
        ivProduct = findViewById(R.id.iv_product);
        tvTitle = findViewById(R.id.tv_title);
        tvGroupPrice = findViewById(R.id.tv_group_price);
        tvOriginalPrice = findViewById(R.id.tv_original_price);
        tvNum = findViewById(R.id.tv_num);
        tvTime = findViewById(R.id.tv_time);
        tvQuantity = findViewById(R.id.tv_quantity);
        tvStock = findViewById(R.id.tv_stock);
        btnDecrease = findViewById(R.id.btn_decrease);
        btnIncrease = findViewById(R.id.btn_increase);
        btnCreateGroup = findViewById(R.id.btn_create_group);
        btnJoinGroup = findViewById(R.id.btn_join_group);
        btnOrder = findViewById(R.id.btn_order);
        btnAddToCart = findViewById(R.id.btn_add_to_cart);
    }

    // 加载商品详情
    private void loadProductDetail(int productId) {
        ProductManager manager = ProductManager.getInstance(this);
        currentProduct = manager.getProductById(productId);

        if (currentProduct == null) {
            Toast.makeText(this, "商品已下架或不存在", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 绑定商品数据到控件
        bindProductData();

        // 启动倒计时（剩余时间）
        startCountDown();
    }

    // 绑定商品数据
    private void bindProductData() {
        // 商品标题
        tvTitle.setText(currentProduct.getTitle() != null ? currentProduct.getTitle() : "未知商品");

        // 拼团价
        tvGroupPrice.setText(String.format("拼团价：¥%.2f", currentProduct.getGroupPrice()));

        // 原价（添加删除线）
        tvOriginalPrice.setText(String.format("原价：¥%.2f", currentProduct.getPrice()));
        tvOriginalPrice.setPaintFlags(tvOriginalPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);

        // 拼团人数
        tvNum.setText(String.format("满%d人成团", currentProduct.getNeedNum()));

        // 库存
        tvStock.setText(String.format("库存：%d", currentProduct.getStock()));

        // 商品图片
        try {
            ivProduct.setImageResource(currentProduct.getImageResId());
        } catch (Exception e) {
            ivProduct.setImageResource(R.drawable.ic_9); // 容错处理
        }
    }

    // 启动倒计时（显示剩余时间）
    private void startCountDown() {
        long endTime = currentProduct.getEndAt();
        long currentTime = System.currentTimeMillis();
        long remainingTime = endTime - currentTime;

        if (remainingTime <= 0) {
            tvTime.setText("活动已结束");
            return;
        }

        // 倒计时器：每秒更新一次
        countDownTimer = new CountDownTimer(remainingTime, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                // 转换毫秒为 时:分:秒
                long hours = millisUntilFinished / (1000 * 60 * 60);
                long minutes = (millisUntilFinished % (1000 * 60 * 60)) / (1000 * 60);
                long seconds = (millisUntilFinished % (1000 * 60)) / 1000;
                tvTime.setText(String.format("剩余时间：%02d:%02d:%02d", hours, minutes, seconds));
            }

            @Override
            public void onFinish() {
                tvTime.setText("活动已结束");
                // 活动结束后禁用按钮
                disableActionButtons();
            }
        }.start();
    }

    // 设置数量增减按钮监听
    private void setupQuantityListener() {
        // 减少数量
        btnDecrease.setOnClickListener(v -> {
            if (currentQuantity > 1) {
                currentQuantity--;
                tvQuantity.setText(String.valueOf(currentQuantity));
                // 数量为1时禁用减号
                btnDecrease.setEnabled(currentQuantity > 1);
            }
        });

        // 增加数量
        btnIncrease.setOnClickListener(v -> {
            int stock = currentProduct.getStock();
            if (currentQuantity < stock) {
                currentQuantity++;
                tvQuantity.setText(String.valueOf(currentQuantity));
                // 数量小于库存时启用减号
                btnDecrease.setEnabled(true);
            } else {
                Toast.makeText(this, "已达最大库存", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // 设置操作按钮点击事件
    private void setupButtonListeners() {
        // 一键开团
        btnCreateGroup.setOnClickListener(v -> {
            if (checkProductAvailable()) {
                Toast.makeText(this, "开团成功！等待其他人加入", Toast.LENGTH_SHORT).show();
                // 实际项目中应跳转到拼团详情页
            }
        });

        // 加入拼团
        btnJoinGroup.setOnClickListener(v -> {
            if (checkProductAvailable()) {
                Toast.makeText(this, "已加入拼团", Toast.LENGTH_SHORT).show();
                // 实际项目中应跳转到拼团详情页
            }
        });

        // 立即下单
        btnOrder.setOnClickListener(v -> {
            if (checkProductAvailable()) {
                Toast.makeText(this, "跳转到订单确认页（数量：" + currentQuantity + "）", Toast.LENGTH_SHORT).show();
                // 实际项目中应跳转到订单确认页
            }
        });

        // 添加到购物车（修复参数错误）
        btnAddToCart.setOnClickListener(v -> {
            if (checkProductAvailable()) {
                // 关键修复：传入商品ID（int类型）而非Product对象
                boolean success = CartManager.getInstance(this)
                        .addToCart(currentProduct.getId(), currentQuantity);
                if (success) {
                    Toast.makeText(this, "已加入购物车（数量：" + currentQuantity + "）", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "加入购物车失败", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    // 检查商品是否可操作
    private boolean checkProductAvailable() {
        if (currentProduct == null) {
            Toast.makeText(this, "商品不存在", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!currentProduct.isAvailable()) {
            Toast.makeText(this, "商品已下架或活动已结束", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (currentQuantity > currentProduct.getStock()) {
            Toast.makeText(this, "库存不足", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    // 禁用操作按钮（活动结束时）
    private void disableActionButtons() {
        btnCreateGroup.setEnabled(false);
        btnJoinGroup.setEnabled(false);
        btnOrder.setEnabled(false);
        btnAddToCart.setEnabled(false);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 销毁时取消倒计时，避免内存泄漏
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}