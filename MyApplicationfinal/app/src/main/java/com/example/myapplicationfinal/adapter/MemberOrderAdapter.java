package com.example.myapplicationfinal.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myapplicationfinal.R;
import com.example.myapplicationfinal.bean.MemberOrder;
import java.util.List;

public class MemberOrderAdapter extends RecyclerView.Adapter<MemberOrderAdapter.ViewHolder> {

    private List<MemberOrder> mMemberOrderList; // 数据源
    private Context mContext;

    // 补充接收List参数的构造器
    public MemberOrderAdapter(List<MemberOrder> memberOrderList) {
        this.mMemberOrderList = memberOrderList;
    }

    // 或者同时接收Context和List（如果需要上下文）
    public MemberOrderAdapter(Context context, List<MemberOrder> memberOrderList) {
        this.mContext = context;
        this.mMemberOrderList = memberOrderList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // 如果需要上下文，从parent获取
        if (mContext == null) {
            mContext = parent.getContext();
        }
        View view = LayoutInflater.from(mContext)
                .inflate(R.layout.item_member_order, parent, false); // 假设布局为item_member_order.xml
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MemberOrder order = mMemberOrderList.get(position);
        // 绑定数据到视图（根据实际布局控件ID修改）
        holder.tvName.setText(order.getUserName());
        holder.tvPhone.setText(order.getPhone());
        holder.tvQuantity.setText("数量：" + order.getQuantity());
        holder.tvStatus.setText(order.getStatus());
    }

    @Override
    public int getItemCount() {
        return mMemberOrderList == null ? 0 : mMemberOrderList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvPhone, tvQuantity, tvStatus;

        ViewHolder(View itemView) {
            super(itemView);
            // 初始化控件（根据实际布局文件中的ID修改）
            tvName = itemView.findViewById(R.id.tv_member_name);
            tvPhone = itemView.findViewById(R.id.tv_member_phone);
            tvQuantity = itemView.findViewById(R.id.tv_member_quantity);
            tvStatus = itemView.findViewById(R.id.tv_member_status);
        }
    }
}