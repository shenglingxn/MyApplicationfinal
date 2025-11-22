package com.example.myapplicationfinal.bean;

public class Product {
    private int id;
    private String title;
    private String description;
    private String imageUrl;
    private double price; // 原价
    private double groupPrice; // 拼团价
    private int stock; // 库存
    private int sales; // 销量
    private int categoryId;
    private int communityId;
    private int needNum; // 成团所需人数
    private long startAt; // 开始时间
    private long endAt; // 结束时间
    private String status; // 状态：上架、下架
    private int imageResId; // 本地图片资源ID（保留此字段，删除重复的localIcon）



    public Product() {}

    public Product(int id, String title, double groupPrice, int needNum) {
        this.id = id;
        this.title = title;
        this.groupPrice = groupPrice;
        this.needNum = needNum;
        this.status = "上架";
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public double getGroupPrice() { return groupPrice; }
    public void setGroupPrice(double groupPrice) { this.groupPrice = groupPrice; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public int getSales() { return sales; }
    public void setSales(int sales) { this.sales = sales; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public int getCommunityId() { return communityId; }
    public void setCommunityId(int communityId) { this.communityId = communityId; }

    public int getNeedNum() { return needNum; }
    public void setNeedNum(int needNum) { this.needNum = needNum; }

    public long getStartAt() { return startAt; }
    public void setStartAt(long startAt) { this.startAt = startAt; }

    public long getEndAt() { return endAt; }
    public void setEndAt(long endAt) { this.endAt = endAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    // 本地图片资源ID的Getter/Setter（保留）
    public int getImageResId() { return imageResId; }
    public void setImageResId(int imageResId) { this.imageResId = imageResId; }


    // 业务方法
    public boolean isAvailable() {
        long currentTime = System.currentTimeMillis();
        return "上架".equals(status) &&
                stock > 0 &&
                currentTime >= startAt &&
                currentTime <= endAt;
    }

    public double getDiscount() {
        if (price <= 0) return 0;
        return (price - groupPrice) / price;
    }

    public String getDiscountText() {
        double discount = getDiscount();
        if (discount > 0) {
            return String.format("省%.1f元", price - groupPrice);
        }
        return "";
    }

    public boolean isGroupProduct() {
        return needNum > 1;
    }


}