package com.example.myapplicationfinal.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myapplicationfinal.R;
import com.example.myapplicationfinal.bean.Category;
import com.example.myapplicationfinal.net.Api;
import com.example.myapplicationfinal.net.RetrofitClient;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CategoryFragment extends Fragment {

    private RecyclerView recyclerView;
    private List<Category> categoryList = new ArrayList<>();
    private String packageName;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_category, container, false);
        if (view == null) {
            return super.onCreateView(inflater, container, savedInstanceState);
        }

        if (getContext() != null) {
            packageName = getContext().getPackageName();
        }

        initView(view);
        loadCategories();
        return view;
    }

    private void initView(View view) {
        // 关键修改：将 R.id.recyclerView 替换为布局中实际的 RecyclerView ID（比如 rv_category）
        recyclerView = view.findViewById(R.id.rv_category);
        if (recyclerView == null) {
            showError("分类列表控件未找到");
            return;
        }
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 3));
    }

    private void loadCategories() {
        loadMockCategories();
    }

    private void loadMockCategories() {
        categoryList.clear();
        categoryList.add(new Category(1, "水果", "ic_category_fruit"));
        categoryList.add(new Category(2, "蔬菜", "ic_category_vegetable"));
        categoryList.add(new Category(3, "肉类", "ic_category_meat"));
        categoryList.add(new Category(4, "海鲜", "ic_category_seafood"));
        categoryList.add(new Category(5, "乳制品", "ic_category_dairy"));
        categoryList.add(new Category(6, "熟食", "ic_category_delicatessen"));
        categoryList.add(new Category(7, "粮油调味", "ic_category_grain"));
        categoryList.add(new Category(8, "休闲零食", "ic_category_snack"));

        setupRecyclerView();
    }

    private void setupRecyclerView() {
        if (!isAdded() || recyclerView == null || categoryList.isEmpty()) {
            return;
        }

        recyclerView.setAdapter(new RecyclerView.Adapter<CategoryViewHolder>() {
            @NonNull
            @Override
            public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                View view = LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.item_category, parent, false);
                return new CategoryViewHolder(view);
            }

            @Override
            public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
                if (position < 0 || position >= categoryList.size()) return;

                Category category = categoryList.get(position);
                holder.bind(category);

                holder.itemView.setOnClickListener(v -> {
                    if (!isAdded()) return;

                    ProductListFragment productListFragment = new ProductListFragment();
                    Bundle args = new Bundle();
                    args.putInt("categoryId", category.getId());
                    args.putString("categoryName", category.getName());
                    productListFragment.setArguments(args);

                    if (requireActivity().findViewById(R.id.container) != null) {
                        requireActivity().getSupportFragmentManager()
                                .beginTransaction()
                                .replace(R.id.container, productListFragment)
                                .addToBackStack("category_to_products")
                                .commit();
                    } else {
                        showError("页面容器不存在");
                    }
                });
            }

            @Override
            public int getItemCount() {
                return categoryList.size();
            }
        });
    }

    static class CategoryViewHolder extends RecyclerView.ViewHolder {
        private ImageView icon;
        private TextView name;
        private final View itemView;

        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            this.itemView = itemView;
            icon = itemView.findViewById(R.id.iv_icon);
            name = itemView.findViewById(R.id.tv_name);

            if (icon == null) icon = new ImageView(itemView.getContext());
            if (name == null) name = new TextView(itemView.getContext());
        }

        public void bind(Category category) {
            name.setText(category.getName() != null ? category.getName() : "未知分类");

            String iconName = category.getIcon();
            if (iconName == null || iconName.isEmpty()) {
                icon.setImageResource(R.drawable.ic_product_error);
                return;
            }

            int iconResId = getIconResourceId(iconName);
            icon.setImageResource(iconResId != 0 ? iconResId : R.drawable.ic_product_error);
        }

        private int getIconResourceId(String iconName) {
            try {
                return itemView.getContext().getResources()
                        .getIdentifier(iconName, "drawable", itemView.getContext().getPackageName());
            } catch (Exception e) {
                return 0;
            }
        }
    }

    private void showError(String message) {
        if (isAdded() && getContext() != null) {
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        recyclerView = null;
    }
}