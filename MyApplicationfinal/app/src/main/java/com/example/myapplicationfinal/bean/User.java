package com.example.myapplicationfinal.bean;

import java.io.Serializable;

/**
 * 用户实体类：包含角色标识（团员/团长）
 */
public class User implements Serializable {
    // 用户ID
    private int id;
    // 用户名
    private String username;
    // 密码（实际项目中建议存储加密后的密码）
    private String password;
    // 角色："member"（团员） / "leader"（团长）
    private String role;
    // 所属社区ID（关联社区生鲜团购的小区/校园）
    private int communityId;
    // 手机号（可选，用于收货通知等）
    private String phone;


    // 空构造方法（Gson/Retrofit解析需要）
    public User() {
    }

    // 带参构造方法（注册/登录时使用）
    public User(int id, String username, String password, String role, int communityId, String phone) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
        this.communityId = communityId;
        this.phone = phone;
    }


    // Getter & Setter 方法
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public int getCommunityId() {
        return communityId;
    }

    public void setCommunityId(int communityId) {
        this.communityId = communityId;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }


    // 角色判断方法（简化业务逻辑中的条件判断）
    /**
     * 是否是团长
     */
    public boolean isLeader() {
        return "leader".equals(this.role);
    }

    /**
     * 是否是团员
     */
    public boolean isMember() {
        return "member".equals(this.role);
    }


    // 重写toString（调试时方便查看用户信息）
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", role='" + role + '\'' +
                ", communityId=" + communityId +
                ", phone='" + phone + '\'' +
                '}';
    }
}