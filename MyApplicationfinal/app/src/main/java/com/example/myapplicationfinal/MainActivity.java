package com.example.myapplicationfinal;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Toast;
import com.example.myapplicationfinal.ui.CategoryFragment;
import com.example.myapplicationfinal.ui.MeFragment;
import com.example.myapplicationfinal.ui.OrderListFragment;
import com.example.myapplicationfinal.util.CommunityManager;
import com.example.myapplicationfinal.util.SharedPrefManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView navView;
    private Fragment currentFragment;
    private SharedPrefManager sharedPrefManager;
    private CommunityManager communityManager;

    // Fragment标签常量
    private static final String TAG_HOME = "home";
    private static final String TAG_ORDER = "order";
    private static final String TAG_ME = "me";

    // 双击退出相关
    private boolean doubleBackToExitPressedOnce = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 初始化工具类
        sharedPrefManager = SharedPrefManager.getInstance(this);
        communityManager = CommunityManager.getInstance(this);

        initView();
        setupNavigation();
        checkCommunityBinding();

        // 处理从其他Activity传递过来的参数
        handleIntentExtras();
    }

    private void initView() {
        navView = findViewById(R.id.nav); // 确保你的布局文件中BottomNavigationView的id是 'nav'
    }

    /**
     * 配置底部导航逻辑
     */
    private void setupNavigation() {
        navView.setOnItemSelectedListener(item -> {
            Fragment targetFragment = null;
            String tag = null;

            int id = item.getItemId();
            if (id == R.id.nav_home) {
                targetFragment = getSupportFragmentManager().findFragmentByTag(TAG_HOME);
                if (targetFragment == null) {
                    targetFragment = new CategoryFragment();
                }
                tag = TAG_HOME;
                setActionBarTitle("社区生鲜团购");
            } else if (id == R.id.nav_cart) {
                // 处理购物车点击事件
                // 直接跳转到CartActivity，而不是切换Fragment
                startActivity(new Intent(MainActivity.this, CartActivity.class));
                return true;
            } else if (id == R.id.nav_order) {
                targetFragment = getSupportFragmentManager().findFragmentByTag(TAG_ORDER);
                if (targetFragment == null) {
                    targetFragment = new OrderListFragment();
                }
                tag = TAG_ORDER;
                setActionBarTitle("我的订单");
            } else if (id == R.id.nav_me) {
                targetFragment = getSupportFragmentManager().findFragmentByTag(TAG_ME);
                if (targetFragment == null) {
                    targetFragment = new MeFragment();
                }
                tag = TAG_ME;
                setActionBarTitle("个人中心");
            }

            // 如果目标是Fragment，则进行切换
            if (targetFragment != null && targetFragment != currentFragment) {
                switchFragment(targetFragment, tag);
            }
            return true;
        });

        // 设置默认选中项
        navView.setSelectedItemId(R.id.nav_home);
    }

    /**
     * 切换Fragment的通用方法
     */
    private void switchFragment(Fragment fragment, String tag) {
        if (fragment == null) return;

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.container, fragment, tag)
                .commit();

        currentFragment = fragment;
    }

    /**
     * 设置ActionBar标题
     */
    private void setActionBarTitle(String title) {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(title);
        }
    }

    /**
     * 处理返回键，实现双击退出
     */
    @Override
    public void onBackPressed() {
        if (navView.getSelectedItemId() == R.id.nav_home) {
            if (doubleBackToExitPressedOnce) {
                super.onBackPressed();
                return;
            }

            this.doubleBackToExitPressedOnce = true;
            Toast.makeText(this, "再按一次退出应用", Toast.LENGTH_SHORT).show();

            new Handler().postDelayed(() -> doubleBackToExitPressedOnce = false, 2000);
        } else {
            navView.setSelectedItemId(R.id.nav_home);
        }
    }

    /**
     * 检查社区绑定状态
     */
    private void checkCommunityBinding() {
        if (!communityManager.hasBoundCommunity() && sharedPrefManager.isLoggedIn()) {
            // 用户已登录但未绑定社区，可以在这里提示用户绑定
        }
    }

    /**
     * 处理Intent传递的额外参数
     */
    private void handleIntentExtras() {
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("fragment")) {
            String fragmentName = intent.getStringExtra("fragment");
            if ("order".equals(fragmentName)) {
                navView.setSelectedItemId(R.id.nav_order);
            } else if ("me".equals(fragmentName)) {
                navView.setSelectedItemId(R.id.nav_me);
            }
        }
    }

    // 提供获取SharedPrefManager的方法，供Fragment使用
    public SharedPrefManager getSharedPrefManager() {
        return sharedPrefManager;
    }

    // 提供获取CommunityManager的方法，供Fragment使用
    public CommunityManager getCommunityManager() {
        return communityManager;
    }

    /**
     * 刷新订单列表
     */
    public void refreshOrderList() {
        OrderListFragment orderFragment = (OrderListFragment)
                getSupportFragmentManager().findFragmentByTag(TAG_ORDER);
        if (orderFragment != null) {
            orderFragment.refreshData();
        }
    }

    /**
     * 刷新个人中心页面
     */
    public void refreshMeFragment() {
        MeFragment meFragment = (MeFragment)
                getSupportFragmentManager().findFragmentByTag(TAG_ME);
        if (meFragment != null) {
            // MeFragment在onResume中会自动刷新
        }
    }

    /**
     * 跳转到指定Fragment
     */
    public void navigateToFragment(String fragmentTag) {
        switch (fragmentTag) {
            case "home":
                navView.setSelectedItemId(R.id.nav_home);
                break;
            case "order":
                navView.setSelectedItemId(R.id.nav_order);
                break;
            case "me":
                navView.setSelectedItemId(R.id.nav_me);
                break;
            case "cart":
                navView.setSelectedItemId(R.id.nav_cart);
                break;
        }
    }
}