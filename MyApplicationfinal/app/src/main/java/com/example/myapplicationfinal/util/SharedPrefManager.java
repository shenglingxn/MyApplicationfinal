package com.example.myapplicationfinal.util;

import android.content.Context;
import android.content.SharedPreferences;

public class SharedPrefManager {
    // SharedPreferences 名称
    private static final String PREF_NAME = "MyAppPref";

    // 当前登录用户的会话字段
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_USER_ROLE = "user_role"; // 新增：当前登录用户的角色

    // 用户详情字段
    private static final String KEY_USER_AVATAR = "user_avatar";
    private static final String KEY_NICKNAME = "nickname";

    // 单例实例
    private static SharedPrefManager instance;
    private final SharedPreferences sharedPreferences;


    // 私有构造方法（单例模式）
    private SharedPrefManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }


    // 获取单例实例
    public static synchronized SharedPrefManager getInstance(Context context) {
        if (instance == null) {
            instance = new SharedPrefManager(context.getApplicationContext()); // 使用Application Context避免内存泄漏
        }
        return instance;
    }


    // 保存当前登录用户的基础信息（含角色）
    public void saveUser(int userId, String username, String role) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt(KEY_USER_ID, userId);
        editor.putString(KEY_USERNAME, username);
        editor.putString(KEY_USER_ROLE, role); // 保存角色
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.apply();
    }


    // 保存用户详情（头像、昵称）
    public void saveUserDetail(String avatar, String nickname) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_USER_AVATAR, avatar);
        editor.putString(KEY_NICKNAME, nickname);
        editor.apply();
    }


    // 注册用户（支持指定角色，默认团员）
    public void registerUser(String username, String password, String role) {
        // 1. 检查用户名是否已存在
        if (isUserExists(username)) {
            throw new RuntimeException("用户已存在");
        }

        // 2. 生成唯一用户ID
        int userId = generateUserId();

        // 3. 保存用户信息（用户名、密码、ID、角色）
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("user_" + username + "_password", password);
        editor.putInt("user_" + username + "_id", userId);
        editor.putString("user_" + username + "_role", role); // 存储用户角色
        editor.apply();
    }

    // 注册重载方法（默认团员角色）
    public void registerUser(String username, String password) {
        registerUser(username, password, "member");
    }


    // 用户登录（验证密码并保存会话）
    public boolean loginUser(String username, String password) {
        // 1. 检查用户是否存在
        if (!isUserExists(username)) {
            return false;
        }

        // 2. 验证密码
        String savedPassword = sharedPreferences.getString("user_" + username + "_password", "");
        if (!savedPassword.equals(password)) {
            return false;
        }

        // 3. 获取用户ID和角色
        int userId = sharedPreferences.getInt("user_" + username + "_id", -1);
        String role = sharedPreferences.getString("user_" + username + "_role", "member");

        // 4. 保存当前登录会话
        saveUser(userId, username, role);
        saveUserDetail("", username); // 默认昵称=用户名
        return true;
    }


    // 检查用户名是否已存在
    public boolean isUserExists(String username) {
        return sharedPreferences.contains("user_" + username + "_password");
    }


    // 生成唯一用户ID
    private int generateUserId() {
        int lastId = sharedPreferences.getInt("last_user_id", 0);
        int newId = lastId + 1;
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt("last_user_id", newId);
        editor.apply();
        return newId;
    }


    // ========== 获取用户信息的方法 ==========
    public int getUserId() {
        return sharedPreferences.getInt(KEY_USER_ID, -1); // -1表示未登录
    }

    public String getUsername() {
        return sharedPreferences.getString(KEY_USERNAME, "");
    }

    public String getUserRole() {
        return sharedPreferences.getString(KEY_USER_ROLE, "member"); // 默认团员
    }

    public String getUserAvatar() {
        return sharedPreferences.getString(KEY_USER_AVATAR, "");
    }

    public String getNickname() {
        return sharedPreferences.getString(KEY_NICKNAME, "");
    }

    public boolean isLoggedIn() {
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    // 判断是否是团长
    public boolean isLeader() {
        if (!isLoggedIn()) {
            return false;
        }
        String role = sharedPreferences.getString("user_" + getUsername() + "_role", "member");
        return "leader".equals(role);
    }

    // 判断是否是团员
    public boolean isMember() {
        return "member".equals(getUserRole());
    }


    // 用户登出（清除会话）
    public void logout() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.remove(KEY_USER_ID);
        editor.remove(KEY_USERNAME);
        editor.remove(KEY_USER_ROLE);
        editor.remove(KEY_USER_AVATAR);
        editor.remove(KEY_NICKNAME);
        editor.putBoolean(KEY_IS_LOGGED_IN, false);
        editor.apply();
    }

    // 在 SharedPrefManager.java 中添加以下方法
    public boolean isUsernameAvailable(String username) {
        // 用户名可用 = 用户不存在
        return !isUserExists(username);
    }

    //更新用户角色（用于团员升级为团长）
    public void updateUserRole(String username, String newRole) {
        if (!isUserExists(username)) {
            throw new RuntimeException("用户不存在");
        }
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("user_" + username + "_role", newRole);
        editor.apply();
    }
}