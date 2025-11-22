package com.example.myapplicationfinal.util;

import android.content.SharedPreferences;

import com.example.myapplicationfinal.bean.CartItem;
import com.example.myapplicationfinal.bean.Order;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * 订单管理工具类
 * 负责订单的增删改查操作，使用SharedPreferences进行数据持久化
 */
public class OrderManager {
    private static OrderManager instance;
    private SharedPreferences sharedPreferences;
    private Gson gson;

    private static final String PREF_NAME = "order_pref";
    private static final String KEY_ORDER_LIST = "order_list";
    private static final String KEY_LAST_ORDER_ID = "last_order_id";

    private OrderManager(SharedPreferences sharedPreferences) {
        this.sharedPreferences = sharedPreferences;
        this.gson = new Gson();
    }
    /**
     * 批量创建订单（用于购物车结算）
     */
    public boolean createOrders(List<CartItem> cartItems, int userId) {
        try {
            List<Order> orders = getAllOrders();
            boolean allSuccess = true;

            for (CartItem item : cartItems) {
                // 这里需要获取商品价格，由于CartItem不包含价格信息，
                // 需要在外部计算好总价传入，或者在这里查询商品价格
                // 暂时留空，由调用者处理
            }

            if (allSuccess) {
                saveOrders(orders);
                return true;
            }
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


    /**
     * 获取单例实例
     */
    public static synchronized OrderManager getInstance(SharedPreferences sharedPreferences) {
        if (instance == null) {
            instance = new OrderManager(sharedPreferences);
        }
        return instance;
    }

    /**
     * 创建订单
     */
    public boolean createOrder(int productId, int groupId, int userId, int quantity, double totalPrice) {
        try {
            List<Order> orders = getAllOrders();

            Order order = new Order();
            order.setId(generateOrderId());
            order.setProductId(productId);
            order.setGroupId(groupId);
            order.setUserId(userId);
            order.setQuantity(quantity);
            order.setTotalPrice(totalPrice);
            order.setStatus("待支付");
            order.setCreateTime(getCurrentTime());

            orders.add(order);
            saveOrders(orders);

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 根据用户ID获取订单列表
     */
    public List<Order> getOrdersByUser(int userId) {
        List<Order> allOrders = getAllOrders();
        List<Order> userOrders = new ArrayList<>();

        for (Order order : allOrders) {
            if (order.getUserId() == userId) {
                userOrders.add(order);
            }
        }

        // 按创建时间倒序排列（最新的在前）
        userOrders.sort((o1, o2) -> {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
                Date date1 = sdf.parse(o1.getCreateTime());
                Date date2 = sdf.parse(o2.getCreateTime());
                return date2.compareTo(date1);
            } catch (Exception e) {
                return 0;
            }
        });

        return userOrders;
    }

    /**
     * 根据订单ID获取订单
     */
    public Order getOrderById(int orderId) {
        List<Order> allOrders = getAllOrders();
        for (Order order : allOrders) {
            if (order.getId() == orderId) {
                return order;
            }
        }
        return null;
    }

    /**
     * 根据商品ID获取订单
     */
    public List<Order> getOrdersByProduct(int productId) {
        List<Order> allOrders = getAllOrders();
        List<Order> productOrders = new ArrayList<>();

        for (Order order : allOrders) {
            if (order.getProductId() == productId) {
                productOrders.add(order);
            }
        }

        return productOrders;
    }

    /**
     * 根据团购组ID获取订单
     */
    public List<Order> getOrdersByGroup(int groupId) {
        List<Order> allOrders = getAllOrders();
        List<Order> groupOrders = new ArrayList<>();

        for (Order order : allOrders) {
            if (order.getGroupId() == groupId) {
                groupOrders.add(order);
            }
        }

        return groupOrders;
    }

    /**
     * 获取所有订单
     */
    public List<Order> getAllOrders() {
        try {
            String json = sharedPreferences.getString(KEY_ORDER_LIST, "[]");
            Type type = new TypeToken<List<Order>>(){}.getType();
            List<Order> orders = gson.fromJson(json, type);
            return orders != null ? orders : new ArrayList<>();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * 更新订单状态
     */
    public boolean updateOrderStatus(int orderId, String status) {
        try {
            List<Order> orders = getAllOrders();
            boolean found = false;

            for (Order order : orders) {
                if (order.getId() == orderId) {
                    order.setStatus(status);
                    found = true;
                    break;
                }
            }

            if (found) {
                saveOrders(orders);
                return true;
            }
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 支付订单
     */
    public boolean payOrder(int orderId) {
        return updateOrderStatus(orderId, "已支付");
    }

    /**
     * 发货订单
     */
    public boolean shipOrder(int orderId) {
        return updateOrderStatus(orderId, "已发货");
    }

    /**
     * 完成订单
     */
    public boolean completeOrder(int orderId) {
        return updateOrderStatus(orderId, "已完成");
    }

    /**
     * 取消订单
     */
    public boolean cancelOrder(int orderId) {
        return updateOrderStatus(orderId, "已取消");
    }

    /**
     * 删除订单
     */
    public boolean deleteOrder(int orderId) {
        try {
            List<Order> orders = getAllOrders();
            boolean removed = orders.removeIf(order -> order.getId() == orderId);

            if (removed) {
                saveOrders(orders);
            }
            return removed;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 获取用户订单统计
     */
    public OrderStats getUserOrderStats(int userId) {
        List<Order> userOrders = getOrdersByUser(userId);
        OrderStats stats = new OrderStats();

        for (Order order : userOrders) {
            stats.totalOrders++;
            stats.totalAmount += order.getTotalPrice();

            switch (order.getStatus()) {
                case "待支付":
                    stats.pendingCount++;
                    break;
                case "已支付":
                    stats.paidCount++;
                    break;
                case "已发货":
                    stats.shippedCount++;
                    break;
                case "已完成":
                    stats.completedCount++;
                    break;
                case "已取消":
                    stats.cancelledCount++;
                    break;
            }
        }

        return stats;
    }

    /**
     * 获取待支付订单数量
     */
    public int getPendingOrderCount(int userId) {
        List<Order> userOrders = getOrdersByUser(userId);
        int count = 0;

        for (Order order : userOrders) {
            if ("待支付".equals(order.getStatus())) {
                count++;
            }
        }

        return count;
    }

    /**
     * 检查用户是否有未完成的订单
     */
    public boolean hasUncompletedOrders(int userId) {
        List<Order> userOrders = getOrdersByUser(userId);

        for (Order order : userOrders) {
            String status = order.getStatus();
            if ("待支付".equals(status) || "已支付".equals(status) || "已发货".equals(status)) {
                return true;
            }
        }

        return false;
    }

    /**
     * 获取团购组的订单数量
     */
    public int getGroupOrderCount(int groupId) {
        List<Order> groupOrders = getOrdersByGroup(groupId);
        return groupOrders.size();
    }

    /**
     * 获取团购组的参与用户ID列表
     */
    public List<Integer> getGroupParticipantIds(int groupId) {
        List<Order> groupOrders = getOrdersByGroup(groupId);
        List<Integer> participantIds = new ArrayList<>();

        for (Order order : groupOrders) {
            if (!participantIds.contains(order.getUserId())) {
                participantIds.add(order.getUserId());
            }
        }

        return participantIds;
    }

    /**
     * 获取用户的最近订单
     */
    public Order getLatestOrder(int userId) {
        List<Order> userOrders = getOrdersByUser(userId);
        return userOrders.isEmpty() ? null : userOrders.get(0);
    }

    /**
     * 清空所有订单数据（用于测试）
     */
    public void clearAllOrders() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.remove(KEY_ORDER_LIST);
        editor.remove(KEY_LAST_ORDER_ID);
        editor.apply();
    }

    /**
     * 生成订单ID
     */
    private int generateOrderId() {
        int lastId = sharedPreferences.getInt(KEY_LAST_ORDER_ID, 1000);
        int newId = lastId + 1;
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt(KEY_LAST_ORDER_ID, newId);
        editor.apply();
        return newId;
    }

    /**
     * 获取当前时间字符串
     */
    private String getCurrentTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date());
    }

    /**
     * 保存订单列表
     */
    private void saveOrders(List<Order> orders) {
        try {
            String json = gson.toJson(orders);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString(KEY_ORDER_LIST, json);
            editor.apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 订单统计类
     */
    public static class OrderStats {
        public int totalOrders = 0;
        public int pendingCount = 0;
        public int paidCount = 0;
        public int shippedCount = 0;
        public int completedCount = 0;
        public int cancelledCount = 0;
        public double totalAmount = 0.0;

        @Override
        public String toString() {
            return String.format(Locale.getDefault(),
                    "总订单: %d, 待支付: %d, 已支付: %d, 已发货: %d, 已完成: %d, 已取消: %d, 总金额: %.2f",
                    totalOrders, pendingCount, paidCount, shippedCount, completedCount, cancelledCount, totalAmount);
        }
    }
}
