package com.example.myapplicationfinal;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.myapplicationfinal.util.SharedPrefManager;

public class MemberManagementActivity extends AppCompatActivity {

    private SharedPrefManager sharedPrefManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_member_management);

        // 初始化标题栏
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("团员管理");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // 显示返回按钮
        }

        sharedPrefManager = SharedPrefManager.getInstance(this);

        // 验证是否为团长（防止非团长通过Intent直接进入）
        if (!sharedPrefManager.isLeader()) {
            finish(); // 非团长直接关闭页面
            return;
        }

        // 后续可添加团员列表加载逻辑
    }

    // 处理返回按钮点击事件
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}