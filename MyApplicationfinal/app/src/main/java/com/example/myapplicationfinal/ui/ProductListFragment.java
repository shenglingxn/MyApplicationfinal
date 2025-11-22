package com.example.myapplicationfinal.ui;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.example.myapplicationfinal.R;
import com.example.myapplicationfinal.bean.Product;
import com.example.myapplicationfinal.util.ProductManager;
import java.util.ArrayList;
import java.util.List;

public class ProductListFragment extends Fragment {
    private RecyclerView rv;
    private SwipeRefreshLayout swipeRefreshLayout;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private ProductAdapter adapter;
    private int categoryId = -1;
    private String categoryName = "";
    private ProductManager productManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_product_list, container, false);
        initView(root);
        initData();
        return root;
    }

    private void initView(View root) {
        rv = root.findViewById(R.id.rv);
        swipeRefreshLayout = root.findViewById(R.id.swipe_refresh_layout);
        progressBar = root.findViewById(R.id.progress_bar);
        tvEmpty = root.findViewById(R.id.tv_empty);

        // 网格布局，每行2个商品
        rv.setLayoutManager(new GridLayoutManager(getContext(), 2));

        // 初始化适配器并设置商品点击事件
        adapter = new ProductAdapter(requireContext(), product -> {
            // 点击商品后跳转到详情页（需创建ProductDetailActivity）
            Intent intent = new Intent(requireContext(), ProductDetailActivity.class);
            intent.putExtra("product_id", product.getId()); // 传递商品ID
            startActivity(intent);
        });
        rv.setAdapter(adapter);

        // 下拉刷新设置
        swipeRefreshLayout.setOnRefreshListener(this::loadData);
        swipeRefreshLayout.setColorSchemeResources(
                android.R.color.holo_blue_bright,
                android.R.color.holo_green_light,
                android.R.color.holo_orange_light,
                android.R.color.holo_red_light
        );
    }

    private void initData() {
        Bundle args = getArguments();
        if (args != null) {
            categoryId = args.getInt("categoryId", -1);
            categoryName = args.getString("categoryName", "");
            if (getActivity() != null && categoryName != null && !categoryName.isEmpty()) {
                getActivity().setTitle(categoryName);
            }
        }

        try {
            productManager = ProductManager.getInstance(requireContext());
        } catch (Exception e) {
            Log.e("ProductList", "初始化失败", e);
            Toast.makeText(requireContext(), "初始化失败，使用模拟数据", Toast.LENGTH_SHORT).show();
            productManager = null;
        }

        loadData();
    }

    private void loadData() {
        if (!swipeRefreshLayout.isRefreshing()) {
            showLoading();
        }

        try {
            if (productManager == null) {
                productManager = ProductManager.getInstance(requireContext());
            }

            List<Product> products;
            if (categoryId != -1) {
                products = productManager.getProductsByCategory(categoryId);
                Log.d("ProductList", "分类商品数量：" + products.size());
            } else {
                products = productManager.getAllProducts();
                Log.d("ProductList", "全部商品数量：" + products.size());
            }

            if (products.isEmpty()) {
                showEmptyState();
            } else {
                adapter.submitList(products);
                showContent();
            }
        } catch (Exception e) {
            Log.e("ProductList", "加载失败", e);
            Toast.makeText(requireContext(), "使用模拟数据", Toast.LENGTH_SHORT).show();
            loadMockData();
        }

        swipeRefreshLayout.setRefreshing(false);
    }

    private List<Product> filterProductsByCategory(List<Product> products, int categoryId) {
        List<Product> filteredProducts = new ArrayList<>();
        for (Product product : products) {
            if (product.getCategoryId() == categoryId) {
                filteredProducts.add(product);
            }
        }
        return filteredProducts;
    }

    private void loadMockData() {
        List<Product> mockProducts = new ArrayList<>();
        mockProducts.add(createMockProduct(1, "新鲜红富士苹果", 15.8, 12.8, 2, 1, "水果"));
        mockProducts.add(createMockProduct(2, "有机西兰花", 8.5, 6.9, 3, 2, "蔬菜"));
        mockProducts.add(createMockProduct(3, "精品五花肉", 45.0, 38.5, 5, 3, "肉类"));
        mockProducts.add(createMockProduct(4, "鲜活大闸蟹", 88.0, 68.0, 4, 4, "海鲜"));
        mockProducts.add(createMockProduct(5, "纯牛奶1L装", 12.0, 9.9, 2, 5, "乳制品"));
        mockProducts.add(createMockProduct(6, "卤味鸭脖", 25.0, 19.9, 3, 6, "熟食"));
        mockProducts.add(createMockProduct(7, "泰国金枕榴莲", 120.0, 99.0, 2, 1, "水果"));
        mockProducts.add(createMockProduct(8, "有机菠菜", 6.5, 4.9, 3, 2, "蔬菜"));

        if (categoryId != -1) {
            mockProducts = filterProductsByCategory(mockProducts, categoryId);
        }

        Log.d("ProductList", "模拟数据数量：" + mockProducts.size());
        if (mockProducts.isEmpty()) {
            showEmptyState();
        } else {
            adapter.submitList(mockProducts);
            showContent();
        }
    }

    private Product createMockProduct(int id, String title, double price, double groupPrice,
                                      int needNum, int categoryId, String categoryName) {
        Product product = new Product();
        product.setId(id);
        product.setTitle(title);
        product.setPrice(price);
        product.setGroupPrice(groupPrice);
        product.setNeedNum(needNum);
        product.setCategoryId(categoryId);
        product.setSales((int)(Math.random() * 100) + 10);
        product.setStatus("上架");
        product.setStartAt(System.currentTimeMillis());
        product.setEndAt(System.currentTimeMillis() + 7 * 24 * 60 * 60 * 1000);

        // 模拟图片资源
        int[] imageResIds = {R.drawable.ic_9, R.drawable.ic_10, R.drawable.ic_11, R.drawable.ic_12,
                R.drawable.ic_13, R.drawable.ic_14, R.drawable.ic_15, R.drawable.ic_16};
        product.setImageResId(imageResIds[id % imageResIds.length]);

        return product;
    }

    // 状态管理方法
    private void showLoading() {
        if (progressBar != null && rv != null && tvEmpty != null) {
            progressBar.setVisibility(View.VISIBLE);
            rv.setVisibility(View.GONE);
            tvEmpty.setVisibility(View.GONE);
        }
    }

    private void showContent() {
        if (progressBar != null && rv != null && tvEmpty != null) {
            progressBar.setVisibility(View.GONE);
            rv.setVisibility(View.VISIBLE);
            tvEmpty.setVisibility(View.GONE);
        }
    }

    private void showEmptyState() {
        if (progressBar != null && rv != null && tvEmpty != null) {
            progressBar.setVisibility(View.GONE);
            rv.setVisibility(View.GONE);
            tvEmpty.setVisibility(View.VISIBLE);
            tvEmpty.setText(categoryId != -1 ? "该分类下暂无商品" : "暂无商品数据");
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // 页面恢复时刷新数据
        loadData();
    }
}