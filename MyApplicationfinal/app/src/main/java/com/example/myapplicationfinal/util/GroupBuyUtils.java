package com.example.myapplicationfinal.util;

import android.text.TextUtils;
import com.example.myapplicationfinal.bean.Group;
import com.example.myapplicationfinal.bean.Product;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * 团购工具类
 * 负责处理团购相关的业务逻辑，包括团购状态判断、倒计时管理、团购规则验证等
 */
public class GroupBuyUtils {
    private static final String TAG = "GroupBuyUtils";

    // 团购状态常量
    public static final String STATUS_PENDING = "pending";      // 待成团
    public static final String STATUS_PROCESSING = "processing"; // 进行中
    public static final String STATUS_SUCCESS = "success";      // 已成团
    public static final String STATUS_FAILED = "failed";        // 已失败
    public static final String STATUS_EXPIRED = "expired";      // 已过期
    public static final String STATUS_CANCELLED = "cancelled";  // 已取消

    // 团购规则常量
    public static final int DEFAULT_GROUP_DURATION = 24 * 60 * 60 * 1000; // 默认团购时长24小时
    public static final int MIN_GROUP_MEMBERS = 2; // 最小成团人数
    public static final int MAX_GROUP_MEMBERS = 50; // 最大成团人数

    /**
     * 检查团购是否可以加入
     */
    public static boolean canJoinGroup(Group group) {
        if (group == null) {
            return false;
        }

        String status = getGroupStatus(group);
        return STATUS_PROCESSING.equals(status) &&
                !isGroupFull(group) &&
                !isGroupExpired(group);
    }

    /**
     * 检查团购是否已满
     */
    public static boolean isGroupFull(Group group) {
        if (group == null) {
            return false;
        }
        return group.getCurrentNum() >= group.getNeedNum();
    }

    /**
     * 检查团购是否已过期
     */
    public static boolean isGroupExpired(Group group) {
        if (group == null) {
            return true;
        }
        return System.currentTimeMillis() > group.getEndTime();
    }

    /**
     * 获取团购状态
     */
    public static String getGroupStatus(Group group) {
        if (group == null) {
            return STATUS_FAILED;
        }

        // 如果团组本身有状态字段，优先使用
        if (!TextUtils.isEmpty(group.getStatus())) {
            return group.getStatus();
        }

        // 动态计算状态
        if (isGroupFull(group)) {
            return STATUS_SUCCESS;
        } else if (isGroupExpired(group)) {
            return STATUS_FAILED;
        } else {
            return STATUS_PROCESSING;
        }
    }

    /**
     * 获取团购状态的中文描述
     */
    public static String getGroupStatusText(Group group) {
        String status = getGroupStatus(group);
        switch (status) {
            case STATUS_PENDING:
                return "待成团";
            case STATUS_PROCESSING:
                return "进行中";
            case STATUS_SUCCESS:
                return "已成团";
            case STATUS_FAILED:
                return "拼团失败";
            case STATUS_EXPIRED:
                return "已过期";
            case STATUS_CANCELLED:
                return "已取消";
            default:
                return "未知状态";
        }
    }

    /**
     * 获取团购剩余时间（毫秒）
     */
    public static long getRemainingTime(Group group) {
        if (group == null) {
            return 0;
        }
        long remaining = group.getEndTime() - System.currentTimeMillis();
        return Math.max(0, remaining);
    }

    /**
     * 格式化剩余时间（HH:mm:ss格式）
     */
    public static String formatRemainingTime(long remainingTime) {
        if (remainingTime <= 0) {
            return "00:00:00";
        }

        long hours = remainingTime / (60 * 60 * 1000);
        long minutes = (remainingTime % (60 * 60 * 1000)) / (60 * 1000);
        long seconds = (remainingTime % (60 * 1000)) / 1000;

        return String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds);
    }

    /**
     * 获取剩余拼团人数
     */
    public static int getRemainingMembers(Group group) {
        if (group == null) {
            return 0;
        }
        return Math.max(0, group.getNeedNum() - group.getCurrentNum());
    }

    /**
     * 计算拼团进度百分比（0-100）
     */
    public static int getGroupProgress(Group group) {
        if (group == null || group.getNeedNum() == 0) {
            return 0;
        }
        int progress = (int) ((double) group.getCurrentNum() / group.getNeedNum() * 100);
        return Math.min(100, progress);
    }

    /**
     * 验证团购参数是否有效
     */
    public static boolean validateGroupParams(int needNum, long duration) {
        if (needNum < MIN_GROUP_MEMBERS || needNum > MAX_GROUP_MEMBERS) {
            return false;
        }

        if (duration <= 0 || duration > 7 * 24 * 60 * 60 * 1000L) { // 不超过7天
            return false;
        }

        return true;
    }

    /**
     * 验证商品是否支持团购
     */
    public static boolean isProductSupportGroupBuy(Product product) {
        if (product == null) {
            return false;
        }

        // 检查商品状态
        if (!"上架".equals(product.getStatus())) {
            return false;
        }

        // 检查库存
        if (product.getStock() <= 0) {
            return false;
        }

        // 检查团购时间
        long currentTime = System.currentTimeMillis();
        if (currentTime < product.getStartAt() || currentTime > product.getEndAt()) {
            return false;
        }

        // 检查是否需要拼团
        return product.getNeedNum() > 1;
    }

    /**
     * 计算团购节省金额
     */
    public static double calculateSavings(Product product) {
        if (product == null) {
            return 0;
        }
        return product.getPrice() - product.getGroupPrice();
    }

    /**
     * 获取团购节省金额的文本描述
     */
    public static String getSavingsText(Product product) {
        double savings = calculateSavings(product);
        if (savings > 0) {
            return String.format(Locale.getDefault(), "省￥%.2f", savings);
        }
        return "";
    }

    /**
     * 计算团购折扣（0-1之间的小数）
     */
    public static double calculateDiscount(Product product) {
        if (product == null || product.getPrice() == 0) {
            return 1;
        }
        return product.getGroupPrice() / product.getPrice();
    }

    /**
     * 获取团购折扣的文本描述
     */
    public static String getDiscountText(Product product) {
        double discount = calculateDiscount(product);
        if (discount < 1) {
            int discountPercent = (int) ((1 - discount) * 100);
            return String.format(Locale.getDefault(), "%d折", discountPercent);
        }
        return "";
    }

    /**
     * 格式化团购结束时间
     */
    public static String formatEndTime(long endTime) {
        if (endTime <= 0) {
            return "未知";
        }
        SimpleDateFormat sdf = new SimpleDateFormat("MM月dd日 HH:mm", Locale.getDefault());
        return sdf.format(new Date(endTime));
    }

    /**
     * 检查用户是否可以创建团购
     */
    public static boolean canCreateGroup(Product product, int userId) {
        if (!isProductSupportGroupBuy(product)) {
            return false;
        }

        // 这里可以添加更多业务规则，比如：
        // - 用户是否在黑名单中
        // - 用户是否已达到今日创建团购上限
        // - 用户是否有未支付的团购订单等

        return true;
    }

    /**
     * 生成团购分享文案
     */
    public static String generateShareText(Product product, Group group, String userName) {
        if (product == null) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("我在社区生鲜团购发现了一个好商品！\n");
        sb.append("【").append(product.getTitle()).append("】\n");
        sb.append("拼团价：￥").append(String.format(Locale.getDefault(), "%.2f", product.getGroupPrice())).append("\n");

        if (group != null) {
            sb.append("还差").append(getRemainingMembers(group)).append("人成团\n");
            sb.append("剩余时间：").append(formatRemainingTime(getRemainingTime(group))).append("\n");
        } else {
            sb.append("需要").append(product.getNeedNum()).append("人拼团\n");
        }

        sb.append("快来和我一起拼团吧！");

        return sb.toString();
    }

    /**
     * 计算预估成团时间（基于历史数据）
     */
    public static long estimateGroupSuccessTime(Product product) {
        if (product == null) {
            return System.currentTimeMillis() + DEFAULT_GROUP_DURATION;
        }

        // 这里可以根据商品的历史成团数据来计算预估时间
        // 暂时使用简单的算法：基于商品销量和剩余时间
        long currentTime = System.currentTimeMillis();
        long timeElapsed = currentTime - product.getStartAt();
        long totalDuration = product.getEndAt() - product.getStartAt();

        if (timeElapsed <= 0 || totalDuration <= 0) {
            return currentTime + DEFAULT_GROUP_DURATION;
        }

        double progressRate = (double) product.getSales() / timeElapsed;
        double estimatedTotalTime = product.getNeedNum() / progressRate;

        return currentTime + (long) Math.min(estimatedTotalTime, totalDuration - timeElapsed);
    }

    /**
     * 获取团购热度等级（1-5星）
     */
    public static int getGroupHeatLevel(Product product) {
        if (product == null) {
            return 1;
        }

        // 基于商品销量和剩余时间计算热度
        long currentTime = System.currentTimeMillis();
        long timeElapsed = currentTime - product.getStartAt();
        long totalDuration = product.getEndAt() - product.getStartAt();

        if (timeElapsed <= 0 || totalDuration <= 0) {
            return 1;
        }

        double timeProgress = (double) timeElapsed / totalDuration;
        double salesProgress = (double) product.getSales() / product.getNeedNum();

        // 综合计算热度
        double heat = (salesProgress / timeProgress) * 5;

        return (int) Math.min(5, Math.max(1, Math.round(heat)));
    }
}
