package com.example.myapplicationfinal.ui;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myapplicationfinal.R;
import com.example.myapplicationfinal.bean.Product;
import java.util.ArrayList;
import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductHolder> {
    private Context mContext;
    private List<Product> list = new ArrayList<>();
    private OnProductClickListener listener; // 商品点击监听器

    // 点击回调接口
    public interface OnProductClickListener {
        void onProductClick(Product product); // 点击商品时回调
    }

    // 构造方法（传入上下文和点击监听器）
    public ProductAdapter(Context context, OnProductClickListener listener) {
        this.mContext = context;
        this.listener = listener;
    }

    // 数据提交方法
    public void submitList(List<Product> data) {
        list.clear();
        if (data != null) {
            list.addAll(data);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(mContext)
                .inflate(R.layout.item_product, parent, false);
        return new ProductHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductHolder holder, int position) {
        Product product = list.get(position);
        if (product == null) {
            return;
        }

        // 1. 商品图片（容错处理）
        try {
            holder.ivProduct.setImageResource(product.getImageResId());
        } catch (Exception e) {
            holder.ivProduct.setImageResource(R.drawable.ic_9); // 替换为已有图片
        }

        // 2. 商品标题
        holder.tvTitle.setText(product.getTitle() != null ? product.getTitle() : "未知商品");

        // 3. 拼团价（红色显示）
        holder.tvGroupPrice.setText(String.format("拼团价：%.2f元", product.getGroupPrice()));

        // 4. 原价（划掉显示）
        holder.tvOriginalPrice.setText(String.format("原价：%.2f元", product.getPrice()));
        holder.tvOriginalPrice.setPaintFlags(holder.tvOriginalPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);

        // 5. 拼团信息
        holder.tvGroupInfo.setText(String.format("满%d人成团", product.getNeedNum()));

        // 6. 销量
        holder.tvSales.setText(String.format("销量：%d", product.getSales()));

        // 7. 商品项点击事件
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onProductClick(product); // 回调点击事件
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    // ViewHolder（绑定所有控件）
    static class ProductHolder extends RecyclerView.ViewHolder {
        ImageView ivProduct;         // 商品图片
        TextView tvTitle;            // 商品标题
        TextView tvGroupPrice;       // 拼团价
        TextView tvOriginalPrice;    // 原价（划掉）
        TextView tvGroupInfo;        // 拼团人数
        TextView tvSales;            // 销量

        public ProductHolder(@NonNull View itemView) {
            super(itemView);
            // 绑定控件（与item_product.xml中的ID一一对应）
            ivProduct = itemView.findViewById(R.id.iv_product);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvGroupPrice = itemView.findViewById(R.id.tv_group_price);
            tvOriginalPrice = itemView.findViewById(R.id.tv_original_price);
            tvGroupInfo = itemView.findViewById(R.id.tv_group_info);
            tvSales = itemView.findViewById(R.id.tv_sales);
        }
    }
}