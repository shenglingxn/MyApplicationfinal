package com.example.myapplicationfinal.bean;

public class MemberOrder {
    private String userName; // 团员姓名
    private String phone;    // 电话
    private int quantity;    // 数量
    private String status;   // 状态

    // 构造方法（之前代码中使用的）
    public MemberOrder(String userName, String phone, int quantity, String status) {
        this.userName = userName;
        this.phone = phone;
        this.quantity = quantity;
        this.status = status;
    }

    // 补充缺失的 getUserName() 方法
    public String getUserName() {
        return userName;
    }

    // 补充其他字段的 getter 方法（确保与适配器中调用一致）
    public String getPhone() {
        return phone;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getStatus() {
        return status;
    }
}