package com.example.myapplicationfinal.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myapplicationfinal.R;
import com.example.myapplicationfinal.bean.Order;
import com.example.myapplicationfinal.bean.Product;
import com.example.myapplicationfinal.util.OrderManager;
import com.example.myapplicationfinal.util.ProductManager;
import com.example.myapplicationfinal.util.SharedPrefManager;
import java.util.ArrayList;
import java.util.List;

public class OrderListFragment extends Fragment {

    private RecyclerView recyclerView;
    private TextView tvEmpty;
    private ProgressBar progressBar;
    private List<Order> orderList = new ArrayList<>();
    private SharedPrefManager sharedPrefManager;
    private OrderManager orderManager;
    private ProductManager productManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_order_list, container, false);
        initView(view);
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshData();
    }

    private void initView(View view) {
        recyclerView = view.findViewById(R.id.recyclerView);
        tvEmpty = view.findViewById(R.id.tv_empty);
        progressBar = view.findViewById(R.id.progressBar);

        // 获取工具类实例
        sharedPrefManager = SharedPrefManager.getInstance(requireContext());

        // 初始化OrderManager和ProductManager
        SharedPreferences orderPrefs = requireContext().getSharedPreferences("order_pref", Context.MODE_PRIVATE);
        orderManager = OrderManager.getInstance(orderPrefs);

        // 修复：使用Context初始化ProductManager
        productManager = ProductManager.getInstance(requireContext());

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // 初始状态
        showLoading();
    }

    public void refreshData() {
        if (sharedPrefManager.isLoggedIn()) {
            // 用户已登录，从OrderManager加载真实订单数据
            loadOrders(sharedPrefManager.getUserId());
        } else {
            // 用户未登录，显示空状态
            showEmptyState("请先登录查看订单");
        }
    }

    private void loadOrders(int userId) {
        showLoading();

        // 使用OrderManager获取真实订单数据
        List<Order> userOrders = orderManager.getOrdersByUser(userId);
        orderList.clear();
        orderList.addAll(userOrders);

        if (orderList.isEmpty()) {
            showEmptyState("暂无订单");
        } else {
            showOrderList();
            setupRecyclerView();
        }
    }

    private void showLoading() {
        if (progressBar != null && recyclerView != null && tvEmpty != null) {
            progressBar.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
            tvEmpty.setVisibility(View.GONE);
        }
    }

    private void showEmptyState(String message) {
        if (progressBar != null && recyclerView != null && tvEmpty != null) {
            progressBar.setVisibility(View.GONE);
            recyclerView.setVisibility(View.GONE);
            tvEmpty.setVisibility(View.VISIBLE);
            tvEmpty.setText(message);
        }
    }

    private void showOrderList() {
        if (progressBar != null && recyclerView != null && tvEmpty != null) {
            progressBar.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            tvEmpty.setVisibility(View.GONE);
        }
    }

    private void setupRecyclerView() {
        if (recyclerView != null) {
            recyclerView.setAdapter(new RecyclerView.Adapter<OrderViewHolder>() {
                @NonNull
                @Override
                public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                    View view = LayoutInflater.from(parent.getContext())
                            .inflate(R.layout.item_order, parent, false);
                    return new OrderViewHolder(view);
                }

                @Override
                public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
                    Order order = orderList.get(position);
                    holder.bind(order);

                    // 点击订单项的事件
                    holder.itemView.setOnClickListener(v -> {
                        safeToast("订单详情功能开发中");
                    });
                }

                @Override
                public int getItemCount() {
                    return orderList.size();
                }
            });
        }
    }

    /**
     * 安全的Toast显示方法，避免Context为null时崩溃
     */
    private void safeToast(String message) {
        if (isAdded() && getContext() != null) {
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        }
    }

    class OrderViewHolder extends RecyclerView.ViewHolder {
        private TextView tvOrderId, tvStatus, tvPrice, tvCreateTime, tvProductInfo, tvQuantity;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            // 初始化视图组件
            tvOrderId = itemView.findViewById(R.id.tv_order_id);
            tvStatus = itemView.findViewById(R.id.tv_status);
            tvPrice = itemView.findViewById(R.id.tv_price);
            tvCreateTime = itemView.findViewById(R.id.tv_create_time);
            tvProductInfo = itemView.findViewById(R.id.tv_product_info);
            tvQuantity = itemView.findViewById(R.id.tv_quantity); // 如果有数量显示的话
        }

        public void bind(Order order) {
            // 绑定订单数据到视图
            tvOrderId.setText("订单号：" + order.getId());
            tvStatus.setText(getStatusText(order.getStatus()));
            tvPrice.setText(String.format("￥%.2f", order.getTotalPrice()));

            // 设置创建时间
            if (order.getCreateTime() != null) {
                tvCreateTime.setText("下单时间：" + order.getCreateTime());
            } else {
                tvCreateTime.setText("下单时间：未知");
            }

            // 设置商品信息 - 从ProductManager获取真实商品名称
            String productInfo = getProductInfo(order.getProductId());
            tvProductInfo.setText(productInfo);

            // 设置数量（如果有数量显示）
            if (tvQuantity != null) {
                tvQuantity.setText("数量：" + order.getQuantity());
            }

            // 根据状态设置不同的状态文本颜色
            setStatusColor(order.getStatus());
        }

        private String getStatusText(String status) {
            switch (status) {
                case "pending": return "待支付";
                case "paid": return "已支付";
                case "shipped": return "已发货";
                case "completed": return "已完成";
                case "cancelled": return "已取消";
                case "待支付": return "待支付";
                case "已支付": return "已支付";
                case "已发货": return "已发货";
                case "已完成": return "已完成";
                case "已取消": return "已取消";
                default: return status;
            }
        }

        private String getProductInfo(int productId) {
            // 从ProductManager获取真实商品信息
            Product product = productManager.getProductById(productId);
            if (product != null) {
                return product.getTitle() + " × " + productId;
            } else {
                return "商品ID: " + productId;
            }
        }

        private void setStatusColor(String status) {
            int colorRes;
            switch (status) {
                case "pending":
                case "待支付":
                    colorRes = R.color.order_status_pending;
                    break;
                case "paid":
                case "已支付":
                    colorRes = R.color.order_status_paid;
                    break;
                case "shipped":
                case "已发货":
                    colorRes = R.color.order_status_shipped;
                    break;
                case "completed":
                case "已完成":
                    colorRes = R.color.order_status_completed;
                    break;
                case "cancelled":
                case "已取消":
                    colorRes = R.color.order_status_cancelled;
                    break;
                default:
                    colorRes = R.color.order_status_default;
            }
            tvStatus.setTextColor(itemView.getContext().getResources().getColor(colorRes));
        }
    }
}
