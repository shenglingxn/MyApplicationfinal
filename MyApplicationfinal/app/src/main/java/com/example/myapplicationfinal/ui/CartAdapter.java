package com.example.myapplicationfinal.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplicationfinal.R;
import com.example.myapplicationfinal.bean.CartItem;
import com.example.myapplicationfinal.bean.Product;
import com.example.myapplicationfinal.util.CartManager;
import com.example.myapplicationfinal.util.ProductManager;

import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartHolder> {
    private final Context context;
    private List<CartItem> cartItems;
    private final CartManager cartManager;
    private final OnCartChangedListener listener;
    private final ProductManager productManager;

    // 构造器：匹配CartActivity中传入的参数
    public CartAdapter(Context context, List<CartItem> cartItems,
                       CartManager cartManager, OnCartChangedListener listener) {
        this.context = context;
        this.cartItems = cartItems;
        this.cartManager = cartManager;
        this.listener = listener;
        this.productManager = ProductManager.getInstance(context);
    }

    @NonNull
    @Override
    public CartHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_cart, parent, false);
        return new CartHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartHolder holder, int position) {
        CartItem item = cartItems.get(position);
        Product product = productManager.getProductById(item.getProductId());
        if (product == null) return;

        // 绑定数据
        holder.cbSelect.setChecked(item.isSelected());
        holder.tvTitle.setText(product.getTitle());
        holder.tvPrice.setText(String.format("¥%.2f", product.getGroupPrice()));
        holder.tvQuantity.setText(String.valueOf(item.getQuantity()));

        // 加载商品图片
        try {
            holder.ivProduct.setImageResource(product.getImageResId());
        } catch (Exception e) {
            holder.ivProduct.setImageResource(R.drawable.ic_9); // 默认图
        }

        // 选中状态变化
        holder.cbSelect.setOnCheckedChangeListener((buttonView, isChecked) -> {
            cartManager.updateSelectedStatus(item.getId(), isChecked);
            listener.onChanged(); // 通知Activity更新UI
        });

        // 减少数量
        holder.btnDecrease.setOnClickListener(v -> {
            int newQty = item.getQuantity() - 1;
            if (newQty < 1) return;
            if (cartManager.updateQuantity(item.getId(), newQty)) {
                item.setQuantity(newQty);
                holder.tvQuantity.setText(String.valueOf(newQty));
                listener.onChanged();
            }
        });

        // 增加数量
        holder.btnIncrease.setOnClickListener(v -> {
            int newQty = item.getQuantity() + 1;
            if (product.getStock() < newQty) {
                Toast.makeText(context, "库存不足", Toast.LENGTH_SHORT).show();
                return;
            }
            if (cartManager.updateQuantity(item.getId(), newQty)) {
                item.setQuantity(newQty);
                holder.tvQuantity.setText(String.valueOf(newQty));
                listener.onChanged();
            }
        });

        // 删除商品
        holder.btnDelete.setOnClickListener(v -> {
            if (cartManager.removeCartItem(item.getId())) {
                cartItems.remove(position);
                notifyItemRemoved(position);
                notifyItemRangeChanged(position, cartItems.size());
                listener.onChanged();
            }
        });
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    static class CartHolder extends RecyclerView.ViewHolder {
        CheckBox cbSelect;
        ImageView ivProduct;
        TextView tvTitle, tvPrice, tvQuantity, btnDecrease, btnIncrease, btnDelete;

        public CartHolder(View itemView) {
            super(itemView);
            cbSelect = itemView.findViewById(R.id.cb_cart_select);
            ivProduct = itemView.findViewById(R.id.iv_cart_product);
            tvTitle = itemView.findViewById(R.id.tv_cart_title);
            tvPrice = itemView.findViewById(R.id.tv_cart_price);
            tvQuantity = itemView.findViewById(R.id.tv_cart_quantity);
            btnDecrease = itemView.findViewById(R.id.btn_cart_decrease);
            btnIncrease = itemView.findViewById(R.id.btn_cart_increase);
            btnDelete = itemView.findViewById(R.id.btn_cart_delete);
        }
    }
}