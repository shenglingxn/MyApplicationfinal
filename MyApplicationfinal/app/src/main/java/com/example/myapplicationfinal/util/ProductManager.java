package com.example.myapplicationfinal.util;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.myapplicationfinal.R;
import com.example.myapplicationfinal.bean.Product;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Comparator;

public class ProductManager {
    private static ProductManager instance;
    private SharedPreferences sharedPreferences;
    private Gson gson;

    private static final String PREF_NAME = "product_pref";
    private static final String KEY_PRODUCT_LIST = "product_list";
    private static final String KEY_LAST_PRODUCT_ID = "last_product_id";


    private ProductManager(Context context) {
        this.sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        this.gson = new Gson();
        // 修复：初始化前清空旧数据（解决异常商品问题）
        clearAllProducts();
        initializeDefaultProducts();
    }


    public static synchronized ProductManager getInstance(Context context) {
        if (instance == null) {
            instance = new ProductManager(context.getApplicationContext());
        }
        return instance;
    }


    private void initializeDefaultProducts() {
        List<Product> existingProducts = getAllProducts();
        if (existingProducts.isEmpty()) {
            List<Product> defaultProducts = createDefaultProducts();
            saveProducts(defaultProducts);
        }
    }


    private List<Product> createDefaultProducts() {
        List<Product> products = new ArrayList<>();
        long currentTime = System.currentTimeMillis();
        long oneWeek = 7 * 24 * 60 * 60 * 1000L;

        // 水果类（确保图片资源存在）
        products.add(createProduct(1, "新鲜红富士苹果", "精选优质红富士苹果，香甜可口",
                15.8, 12.8, 2, 1, 100, 156,
                R.drawable.ic_9, currentTime, currentTime + oneWeek));

        products.add(createProduct(2, "泰国金枕榴莲", "进口金枕榴莲，果肉饱满",
                120.0, 99.0, 3, 1, 50, 89,
                R.drawable.ic_10, currentTime, currentTime + oneWeek));

        // 蔬菜类
        products.add(createProduct(3, "有机西兰花", "新鲜有机西兰花，营养丰富",
                8.5, 6.9, 2, 2, 80, 120,
                R.drawable.ic_11, currentTime, currentTime + oneWeek));

        products.add(createProduct(4, "新鲜菠菜", "绿色无公害菠菜",
                6.5, 4.9, 3, 2, 60, 95,
                R.drawable.ic_12, currentTime, currentTime + oneWeek));

        // 肉类
        products.add(createProduct(5, "精品五花肉", "优质五花肉，肥瘦相间",
                45.0, 38.5, 5, 3, 30, 67,
                R.drawable.ic_13, currentTime, currentTime + oneWeek));

        products.add(createProduct(6, "优质鸡胸肉", "低脂高蛋白鸡胸肉",
                25.0, 19.9, 3, 3, 40, 112,
                R.drawable.ic_14, currentTime, currentTime + oneWeek));

        // 海鲜类
        products.add(createProduct(7, "鲜活大闸蟹", "阳澄湖大闸蟹，膏满黄肥",
                88.0, 68.0, 4, 4, 20, 45,
                R.drawable.ic_15, currentTime, currentTime + oneWeek));

        products.add(createProduct(8, "冷冻海虾", "深海捕捞，个大鲜美",
                55.0, 45.0, 2, 4, 35, 78,
                R.drawable.ic_16, currentTime, currentTime + oneWeek));

        // 乳制品
        products.add(createProduct(9, "纯牛奶1L装", "新鲜纯牛奶，营养丰富",
                12.0, 9.9, 2, 5, 200, 345,
                R.drawable.ic_17, currentTime, currentTime + oneWeek));

        products.add(createProduct(10, "酸奶组合装", "多种口味酸奶组合",
                25.0, 19.9, 3, 5, 150, 267,
                R.drawable.ic_18, currentTime, currentTime + oneWeek));

        // 熟食
        products.add(createProduct(11, "卤味鸭脖", "香辣卤味，休闲零食",
                25.0, 19.9, 3, 6, 80, 189,
                R.drawable.ic_19, currentTime, currentTime + oneWeek));

        products.add(createProduct(12, "酱香牛肉", "传统工艺酱香牛肉",
                68.0, 55.0, 4, 6, 40, 92,
                R.drawable.ic_20, currentTime, currentTime + oneWeek));

        return products;
    }


    private Product createProduct(int id, String title, String description,
                                  double price, double groupPrice, int needNum,
                                  int categoryId, int stock, int sales,
                                  int imageResId, long startAt, long endAt) {
        Product product = new Product();
        product.setId(id);
        product.setTitle(title);
        product.setDescription(description);
        product.setPrice(price);
        product.setGroupPrice(groupPrice);
        product.setNeedNum(needNum);
        product.setCategoryId(categoryId);
        product.setStock(stock);
        product.setSales(sales);
        product.setImageResId(imageResId); // 确保设置图片资源ID
        product.setStartAt(startAt);
        product.setEndAt(endAt);
        product.setStatus("上架");
        return product;
    }


    // 其余方法（getAllProducts、getProductsByCategory等）保持不变
    public List<Product> getAllProducts() {
        try {
            String json = sharedPreferences.getString(KEY_PRODUCT_LIST, "[]");
            Type type = new TypeToken<List<Product>>() {}.getType();
            List<Product> products = gson.fromJson(json, type);
            return products != null ? products : new ArrayList<>();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public List<Product> getProductsByCategory(int categoryId) {
        List<Product> allProducts = getAllProducts();
        List<Product> filteredProducts = new ArrayList<>();

        for (Product product : allProducts) {
            if (product != null
                    && product.getCategoryId() == categoryId
                    && "上架".equals(product.getStatus())) {
                filteredProducts.add(product);
            }
        }
        return filteredProducts;
    }

    public Product getProductById(int productId) {
        List<Product> allProducts = getAllProducts();
        for (Product product : allProducts) {
            if (product != null && product.getId() == productId) {
                return product;
            }
        }
        return null;
    }

    public boolean addProduct(Product product) {
        if (product == null) return false;

        try {
            List<Product> products = getAllProducts();
            int newId = generateProductId();
            product.setId(newId);

            if (product.getStatus() == null) product.setStatus("上架");
            if (product.getStartAt() == 0) product.setStartAt(System.currentTimeMillis());
            if (product.getEndAt() == 0) product.setEndAt(System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000);
            if (product.getSales() == 0) product.setSales(0);
            if (product.getStock() == 0) product.setStock(100);

            products.add(product);
            saveProducts(products);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateProduct(Product updatedProduct) {
        if (updatedProduct == null) return false;

        try {
            List<Product> products = getAllProducts();
            boolean found = false;

            for (int i = 0; i < products.size(); i++) {
                Product product = products.get(i);
                if (product != null && product.getId() == updatedProduct.getId()) {
                    products.set(i, updatedProduct);
                    found = true;
                    break;
                }
            }

            if (found) {
                saveProducts(products);
                return true;
            }
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteProduct(int productId) {
        try {
            List<Product> products = getAllProducts();
            boolean removed = false;
            Iterator<Product> iterator = products.iterator();
            while (iterator.hasNext()) {
                Product product = iterator.next();
                if (product != null && product.getId() == productId) {
                    iterator.remove();
                    removed = true;
                    break;
                }
            }

            if (removed) {
                saveProducts(products);
            }
            return removed;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean disableProduct(int productId) {
        Product product = getProductById(productId);
        if (product != null) {
            product.setStatus("下架");
            return updateProduct(product);
        }
        return false;
    }

    public boolean enableProduct(int productId) {
        Product product = getProductById(productId);
        if (product != null) {
            product.setStatus("上架");
            return updateProduct(product);
        }
        return false;
    }

    public boolean decreaseStock(int productId, int quantity) {
        if (quantity <= 0) return false;

        Product product = getProductById(productId);
        if (product != null && product.getStock() >= quantity) {
            product.setStock(product.getStock() - quantity);
            product.setSales(product.getSales() + quantity);
            return updateProduct(product);
        }
        return false;
    }

    public boolean increaseStock(int productId, int quantity) {
        if (quantity <= 0) return false;

        Product product = getProductById(productId);
        if (product != null) {
            product.setStock(product.getStock() + quantity);
            return updateProduct(product);
        }
        return false;
    }

    public List<Product> searchProducts(String keyword) {
        List<Product> allProducts = getAllProducts();
        List<Product> result = new ArrayList<>();

        if (keyword == null || keyword.trim().isEmpty()) {
            return allProducts;
        }

        String lowerKeyword = keyword.toLowerCase().trim();
        for (Product product : allProducts) {
            if (product != null
                    && "上架".equals(product.getStatus())
                    && (product.getTitle().toLowerCase().contains(lowerKeyword)
                    || (product.getDescription() != null && product.getDescription().toLowerCase().contains(lowerKeyword)))) {
                result.add(product);
            }
        }
        return result;
    }

    public List<Product> getHotProducts(int limit) {
        List<Product> allProducts = getAllProducts();
        List<Product> availableProducts = new ArrayList<>();

        for (Product product : allProducts) {
            if (product != null && "上架".equals(product.getStatus()) && product.isAvailable()) {
                availableProducts.add(product);
            }
        }

        Collections.sort(availableProducts, new Comparator<Product>() {
            @Override
            public int compare(Product p1, Product p2) {
                return Integer.compare(p2.getSales(), p1.getSales());
            }
        });

        if (limit > 0 && availableProducts.size() > limit) {
            return availableProducts.subList(0, limit);
        }
        return availableProducts;
    }

    public List<Product> getRecommendedProducts(int limit) {
        List<Product> allProducts = getAllProducts();
        List<Product> availableProducts = new ArrayList<>();

        for (Product product : allProducts) {
            if (product != null && "上架".equals(product.getStatus()) && product.isAvailable()) {
                availableProducts.add(product);
            }
        }

        Collections.shuffle(availableProducts);

        if (limit > 0 && availableProducts.size() > limit) {
            return availableProducts.subList(0, limit);
        }
        return availableProducts;
    }

    public boolean isProductAvailable(int productId) {
        Product product = getProductById(productId);
        return product != null && product.isAvailable();
    }

    public int getProductStock(int productId) {
        Product product = getProductById(productId);
        return product != null ? product.getStock() : 0;
    }

    public void clearAllProducts() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.remove(KEY_PRODUCT_LIST);
        editor.remove(KEY_LAST_PRODUCT_ID);
        editor.apply();
    }

    private void saveProducts(List<Product> products) {
        try {
            String json = gson.toJson(products);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString(KEY_PRODUCT_LIST, json);
            editor.apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private int generateProductId() {
        int lastId = sharedPreferences.getInt(KEY_LAST_PRODUCT_ID, 100);
        int newId = lastId + 1;
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt(KEY_LAST_PRODUCT_ID, newId);
        editor.apply();
        return newId;
    }

    public boolean checkStock(int productId, int quantity) {
        if (quantity <= 0) return false;

        Product product = getProductById(productId);
        return product != null && product.getStock() >= quantity;
    }
}