package com.example.myapplicationfinal;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myapplicationfinal.adapter.GroupAdapter;
import com.example.myapplicationfinal.bean.Group;
import com.example.myapplicationfinal.util.SharedPrefManager;
import java.util.ArrayList;
import java.util.List;

public class LeaderGroupsActivity extends AppCompatActivity {

    private RecyclerView rvGroups;
    private GroupAdapter groupAdapter;
    private List<Group> groupList = new ArrayList<>();
    private SharedPrefManager sharedPrefManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leader_groups);

        // 初始化视图和数据
        initView();
        initData();
    }

    private void initView() {
        // 设置标题
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("我的团单");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // 显示返回键
        }

        rvGroups = findViewById(R.id.rv_groups);
        rvGroups.setLayoutManager(new LinearLayoutManager(this));
        groupAdapter = new GroupAdapter(groupList, new GroupAdapter.OnGroupClickListener() {
            @Override
            public void onGroupClick(Group group) {
                // 点击团单，跳转到团单详情页
                Intent intent = new Intent(LeaderGroupsActivity.this, GroupDetailActivity.class);
                intent.putExtra("GROUP_ID", group.getId());
                intent.putExtra("GROUP_NAME", group.getProductName());
                intent.putExtra("GROUP_STATUS", group.getStatus());
                startActivity(intent);
            }
        });
        rvGroups.setAdapter(groupAdapter);
    }

    private void initData() {
        sharedPrefManager = SharedPrefManager.getInstance(this);

        // 模拟团长创建的团单数据（实际项目中需从服务器获取）
        groupList.add(new Group(1, "新鲜草莓拼团", "待成团", 29.9, 50, 23, 3600));
        groupList.add(new Group(2, "山东寿光蔬菜组合", "已成团", 49.9, 100, 86, 0));
        groupList.add(new Group(3, "进口车厘子500g", "配送中", 89.9, 30, 30, 0));
        groupList.add(new Group(4, "本地现摘圣女果", "待成团", 19.9, 80, 15, 7200));

        groupAdapter.notifyDataSetChanged();
    }

    // 返回键点击事件
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}