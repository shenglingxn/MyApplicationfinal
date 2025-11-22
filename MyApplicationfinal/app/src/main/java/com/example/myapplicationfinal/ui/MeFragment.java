package com.example.myapplicationfinal.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.bumptech.glide.Glide;
import com.example.myapplicationfinal.AddProductActivity;
import com.example.myapplicationfinal.LeaderGroupsActivity;
import com.example.myapplicationfinal.MemberManagementActivity;
import com.example.myapplicationfinal.R;
import com.example.myapplicationfinal.util.SharedPrefManager;
import com.example.myapplicationfinal.MainActivity;
import android.app.AlertDialog;

public class MeFragment extends Fragment {

    private SharedPrefManager sharedPrefManager;

    // 视图组件
    private LinearLayout layoutLoggedIn, layoutLoggedOut, layoutLeaderFunctions;
    private ImageView ivAvatar;
    private TextView tvUsername, tvNickname, tvCommunity;
    private EditText etUsername, etPassword;
    private Button btnLogin, btnRegister, btnLogout, btnAddProduct;
    private View mView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // 将视图赋值给成员变量
        mView = inflater.inflate(R.layout.fragment_me, container, false);
        initView(mView); // 传入成员变量
        initData();
        return mView;
    }

    private void initView(View view) {
        // 初始化视图组件
        layoutLoggedIn = view.findViewById(R.id.layout_logged_in);
        layoutLoggedOut = view.findViewById(R.id.layout_logged_out);
        layoutLeaderFunctions = view.findViewById(R.id.layout_leader_functions); // 团长功能区
        ivAvatar = view.findViewById(R.id.iv_avatar);
        tvUsername = view.findViewById(R.id.tv_username);
        tvNickname = view.findViewById(R.id.tv_nickname);
        tvCommunity = view.findViewById(R.id.tv_community);
        etUsername = view.findViewById(R.id.et_username);
        etPassword = view.findViewById(R.id.et_password);
        btnLogin = view.findViewById(R.id.btn_login);
        btnRegister = view.findViewById(R.id.btn_register);
        btnLogout = view.findViewById(R.id.btn_logout);
        btnAddProduct = view.findViewById(R.id.btn_add_product); // 上传商品按钮
        Button btnApplyLeader = view.findViewById(R.id.btn_apply_leader);
        btnApplyLeader.setOnClickListener(v -> applyToBeLeader());

        // 上传商品按钮点击事件（仅团长可用）
        btnAddProduct.setOnClickListener(v -> {
            if (sharedPrefManager.isLoggedIn()) {
                if (sharedPrefManager.isLeader()) {
                    Intent intent = new Intent(getActivity(), AddProductActivity.class);
                    startActivity(intent);
                } else {
                    Toast.makeText(getContext(), "仅团长可上传商品", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(getContext(), "请先登录", Toast.LENGTH_SHORT).show();
            }
        });

        // 我的团单
        view.findViewById(R.id.btn_my_groups).setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), LeaderGroupsActivity.class);
            startActivity(intent);
        });

        // 团员管理
        view.findViewById(R.id.btn_member_management).setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), MemberManagementActivity.class);
            startActivity(intent);
        });

        // 基础按钮点击事件
        btnLogin.setOnClickListener(v -> login());
        btnRegister.setOnClickListener(v -> register());
        btnLogout.setOnClickListener(v -> logout());

        // 头像点击事件
        ivAvatar.setOnClickListener(v -> {
            if (sharedPrefManager.isLoggedIn()) {
                Toast.makeText(getContext(), "修改头像功能开发中", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void initData() {
        sharedPrefManager = SharedPrefManager.getInstance(requireContext());
        updateUI();
    }

    private void updateUI() {
        if (sharedPrefManager.isLoggedIn()) {
            // 已登录：显示用户信息 + 按角色显示功能
            showLoggedInState();
            loadUserInfo();
            // 控制团长专属功能显示
            if (sharedPrefManager.isLeader()) {
                layoutLeaderFunctions.setVisibility(View.VISIBLE);
                btnAddProduct.setVisibility(View.VISIBLE);
            } else {
                layoutLeaderFunctions.setVisibility(View.GONE);
                btnAddProduct.setVisibility(View.GONE);
            }
        } else {
            // 未登录：显示登录表单
            showLoggedOutState();
            layoutLeaderFunctions.setVisibility(View.GONE);
            btnAddProduct.setVisibility(View.GONE);
        }
        Button btnApplyLeader = mView.findViewById(R.id.btn_apply_leader);
        if (sharedPrefManager.isLoggedIn() && !sharedPrefManager.isLeader()) {
            btnApplyLeader.setVisibility(View.VISIBLE); // 团员显示申请按钮
        } else {
            btnApplyLeader.setVisibility(View.GONE); // 非团员/已为团长则隐藏
        }
    }

    private void showLoggedInState() {
        layoutLoggedIn.setVisibility(View.VISIBLE);
        layoutLoggedOut.setVisibility(View.GONE);
    }

    private void showLoggedOutState() {
        layoutLoggedIn.setVisibility(View.GONE);
        layoutLoggedOut.setVisibility(View.VISIBLE);
        etUsername.setText("");
        etPassword.setText("");
    }

    private void loadUserInfo() {
        String username = sharedPrefManager.getUsername();
        String role = sharedPrefManager.isLeader() ? "团长" : "团员"; // 显示角色

        tvUsername.setText("用户名: " + username);
        tvNickname.setText("角色: " + role); // 展示用户角色

        // 加载头像
        if (sharedPrefManager.getUserAvatar() != null && !sharedPrefManager.getUserAvatar().isEmpty()) {
            Glide.with(this)
                    .load(sharedPrefManager.getUserAvatar())
                    .placeholder(R.drawable.ic_default_avatar)
                    .into(ivAvatar);
        } else {
            ivAvatar.setImageResource(R.drawable.ic_default_avatar);
        }
    }

    private void register() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // 输入验证
        if (username.isEmpty()) {
            etUsername.setError("请输入用户名");
            return;
        }
        if (password.isEmpty()) {
            etPassword.setError("请输入密码");
            return;
        }
        if (password.length() < 6) {
            etPassword.setError("密码至少6位");
            return;
        }
        if (!sharedPrefManager.isUsernameAvailable(username)) {
            Toast.makeText(getContext(), "用户名已存在", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            // 注册为团员（团长需单独流程）
            sharedPrefManager.registerUser(username, password);
            Toast.makeText(getContext(), "注册成功，请登录", Toast.LENGTH_SHORT).show();
            etPassword.setText("");
        } catch (Exception e) {
            Toast.makeText(getContext(), "注册失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void login() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // 输入验证
        if (username.isEmpty()) {
            etUsername.setError("请输入用户名");
            return;
        }
        if (password.isEmpty()) {
            etPassword.setError("请输入密码");
            return;
        }

        // 登录状态控制
        btnLogin.setText("登录中...");
        btnLogin.setEnabled(false);

        // 执行登录
        if (sharedPrefManager.loginUser(username, password)) {
            updateUI();
            Toast.makeText(getContext(), "登录成功", Toast.LENGTH_SHORT).show();
            // 通知MainActivity刷新订单
            if (getActivity() != null) {
                ((MainActivity) getActivity()).refreshOrderList();
            }
        } else {
            Toast.makeText(getContext(), "用户名或密码错误", Toast.LENGTH_SHORT).show();
        }

        btnLogin.setText("登录");
        btnLogin.setEnabled(true);
    }

    private void logout() {
        sharedPrefManager.logout();
        updateUI();
        Toast.makeText(getContext(), "已退出登录", Toast.LENGTH_SHORT).show();
        // 通知MainActivity刷新订单
        if (getActivity() != null) {
            ((MainActivity) getActivity()).refreshOrderList();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        updateUI(); // 页面恢复时刷新状态
    }

    // 添加申请逻辑方法
    private void applyToBeLeader() {
        if (!sharedPrefManager.isLoggedIn()) {
            Toast.makeText(getContext(), "请先登录", Toast.LENGTH_SHORT).show();
            return;
        }
        if (sharedPrefManager.isLeader()) {
            Toast.makeText(getContext(), "您已是团长", Toast.LENGTH_SHORT).show();
            return;
        }
        // 这里可以添加申请条件校验（例如：实名认证、历史订单数量等）
        // 简化处理：直接提示申请成功（实际项目中可能需要后台审核）
        new AlertDialog.Builder(getContext())
                .setTitle("申请成为团长")
                .setMessage("确认申请成为团长吗？申请通过后可创建团单和管理团员。")
                .setPositiveButton("确认", (dialog, which) -> {
                    // 调用 SharedPrefManager 更新角色
                    String username = sharedPrefManager.getUsername();
                    sharedPrefManager.updateUserRole(username, "leader");
                    Toast.makeText(getContext(), "申请成功，已成为团长", Toast.LENGTH_SHORT).show();
                    updateUI(); // 刷新页面显示团长功能区
                })
                .setNegativeButton("取消", null)
                .show();
    }



}