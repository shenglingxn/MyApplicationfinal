package com.example.myapplicationfinal.bean;

import java.util.List;

public class Group {
    private int id;
    private int productId;
    private int creatorId;
    private int currentNum;
    private int needNum;
    private String status; // 状态：进行中、已完成、已过期
    private long createTime;
    private long endTime;
    private List<Integer> participantIds; // 参与者ID列表
    private String productName; // 团单名称（需在构造方法中初始化）



    public Group(int id, String productName, String status, double price,
                 int needNum, int currentNum, long remainingTime) {
        this.id = id;
        this.productName = productName;
        this.status = status;
        this.needNum = needNum;
        this.currentNum = currentNum;
        // 其他参数可根据实际需求映射到现有字段
        // 例如：remainingTime 可转换为 endTime（结束时间 = 当前时间 + 剩余毫秒数）
        this.endTime = System.currentTimeMillis() + remainingTime * 1000; // 假设传入的是秒，转换为毫秒
    }

//    public Group(int id, int productId, int creatorId, int needNum) {
//        this.id = id;
//        this.productId = productId;
//        this.creatorId = creatorId;
//        this.needNum = needNum;
//        this.currentNum = 1; // 创建时至少有创建者本人
//        this.status = "进行中";
//        this.createTime = System.currentTimeMillis();
//        this.endTime = createTime + 24 * 60 * 60 * 1000; // 默认24小时
//    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }


    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }

    public int getCreatorId() { return creatorId; }
    public void setCreatorId(int creatorId) { this.creatorId = creatorId; }

    public int getCurrentNum() { return currentNum; }
    public void setCurrentNum(int currentNum) { this.currentNum = currentNum; }

    public int getNeedNum() { return needNum; }
    public void setNeedNum(int needNum) { this.needNum = needNum; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getCreateTime() { return createTime; }
    public void setCreateTime(long createTime) { this.createTime = createTime; }

    public long getEndTime() { return endTime; }
    public void setEndTime(long endTime) { this.endTime = endTime; }

    public List<Integer> getParticipantIds() { return participantIds; }
    public void setParticipantIds(List<Integer> participantIds) { this.participantIds = participantIds; }

    // 业务方法
    public boolean isFull() {
        return currentNum >= needNum;
    }

    public boolean isExpired() {
        return System.currentTimeMillis() > endTime;
    }

    public boolean canJoin() {
        return "进行中".equals(status) && !isFull() && !isExpired();
    }

    public void addParticipant(int userId) {
        if (participantIds != null && !participantIds.contains(userId)) {
            participantIds.add(userId);
            currentNum++;

            if (isFull()) {
                status = "已完成";
            }
        }
    }

    public int getRemainingSpots() {
        return Math.max(0, needNum - currentNum);
    }

    public long getRemainingTime() {
        return Math.max(0, endTime - System.currentTimeMillis());
    }

    public String getProductName() {
        return productName;
    }
}
