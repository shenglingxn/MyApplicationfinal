package com.example.myapplicationfinal;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myapplicationfinal.adapter.MemberOrderAdapter;
import com.example.myapplicationfinal.bean.MemberOrder;
import java.util.ArrayList;
import java.util.List;

public class GroupDetailActivity extends AppCompatActivity {

    private TextView tvGroupName, tvGroupStatus, tvGroupPrice, tvTotalMember;
    private RecyclerView rvMemberOrders;
    private MemberOrderAdapter orderAdapter;
    private List<MemberOrder> memberOrderList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_group_detail);

        // 初始化视图
        initView();
        // 接收团单数据并展示
        receiveGroupData();
        // 加载团员订单数据
        loadMemberOrders();
    }

    private void initView() {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("团单详情");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        tvGroupName = findViewById(R.id.tv_group_name);
        tvGroupStatus = findViewById(R.id.tv_group_status);
        tvGroupPrice = findViewById(R.id.tv_group_price);
        tvTotalMember = findViewById(R.id.tv_total_member);
        rvMemberOrders = findViewById(R.id.rv_member_orders);

        rvMemberOrders.setLayoutManager(new LinearLayoutManager(this));
        // 在GroupDetailActivity的initView()方法中
        orderAdapter = new MemberOrderAdapter(this, memberOrderList); // 传入上下文和数据列表
        rvMemberOrders.setAdapter(orderAdapter);
    }

    private void receiveGroupData() {
        // 接收从LeaderGroupsActivity传递的团单数据
        int groupId = getIntent().getIntExtra("GROUP_ID", 0);
        String groupName = getIntent().getStringExtra("GROUP_NAME");
        String groupStatus = getIntent().getStringExtra("GROUP_STATUS");

        // 展示团单基础信息
        tvGroupName.setText("团单名称：" + groupName);
        tvGroupStatus.setText("团单状态：" + groupStatus);

        // 根据团单ID匹配价格（实际项目中从服务器获取）
        double groupPrice = groupId == 1 ? 29.9 : (groupId == 2 ? 49.9 : (groupId == 3 ? 89.9 : 19.9));
        tvGroupPrice.setText("拼团价格：¥" + groupPrice);
    }

    private void loadMemberOrders() {
        // 模拟团员订单数据（实际项目中需从服务器获取该团单下的所有订单）
        memberOrderList.add(new MemberOrder("张三", "13800138000", 2, "待成团"));
        memberOrderList.add(new MemberOrder("李四", "13900139000", 1, "待成团"));
        memberOrderList.add(new MemberOrder("王五", "13700137000", 3, "待成团"));
        memberOrderList.add(new MemberOrder("赵六", "13600136000", 1, "待成团"));
        memberOrderList.add(new MemberOrder("孙七", "13500135000", 2, "待成团"));

        // 更新团员数量
        tvTotalMember.setText("团员总数：" + memberOrderList.size() + "人");
        orderAdapter.notifyDataSetChanged();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}