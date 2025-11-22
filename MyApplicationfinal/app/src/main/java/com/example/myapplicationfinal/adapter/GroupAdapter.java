package com.example.myapplicationfinal.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myapplicationfinal.R;
import com.example.myapplicationfinal.bean.Group;
import com.example.myapplicationfinal.util.GroupBuyUtils;
import java.util.List;

public class GroupAdapter extends RecyclerView.Adapter<GroupAdapter.GroupViewHolder> {

    private List<Group> groupList;
    private OnGroupClickListener listener;

    // 构造方法
    public GroupAdapter(List<Group> groupList, OnGroupClickListener listener) {
        this.groupList = groupList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public GroupViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // 加载item布局（需创建对应的item_group.xml）
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_group, parent, false);
        return new GroupViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GroupViewHolder holder, int position) {
        Group group = groupList.get(position);
        if (group == null) return;

        // 设置团单信息（根据实际布局控件调整）
        holder.tvGroupName.setText(group.getProductName()); // 需确保Group类有getProductName()方法
        holder.tvStatus.setText(GroupBuyUtils.getGroupStatusText(group));
        holder.tvProgress.setText(String.format("已拼%d/%d人",
                group.getCurrentNum(), group.getNeedNum()));

        // 点击事件
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onGroupClick(group);
            }
        });
    }

    @Override
    public int getItemCount() {
        return groupList == null ? 0 : groupList.size();
    }

    // ViewHolder
    public static class GroupViewHolder extends RecyclerView.ViewHolder {
        TextView tvGroupName, tvStatus, tvProgress;

        public GroupViewHolder(@NonNull View itemView) {
            super(itemView);
            // 绑定布局控件（根据item_group.xml中的id调整）
            tvGroupName = itemView.findViewById(R.id.tv_group_name);
            tvStatus = itemView.findViewById(R.id.tv_group_status);
            tvProgress = itemView.findViewById(R.id.tv_group_progress);
        }
    }

    // 点击事件接口
    public interface OnGroupClickListener {
        void onGroupClick(Group group);
    }
}