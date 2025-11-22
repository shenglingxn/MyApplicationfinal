package com.example.myapplicationfinal;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.example.myapplicationfinal.bean.Product;
import com.example.myapplicationfinal.util.ProductManager;
import java.util.HashMap;
import java.util.Map;

public class AddProductActivity extends AppCompatActivity {

    private EditText etTitle, etDescription, etPrice, etGroupPrice, etStock, etNeedNum;
    private Spinner spinnerCategory;
    private ImageView ivProductImage;
    private Button btnSelectImage, btnSubmit;

    private Uri selectedImageUri;
    private ProductManager productManager;
    private static final int PICK_IMAGE_REQUEST = 1;

    // 分类映射
    private Map<String, Integer> categoryMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_product);

        initCategoryMap();
        initViews();
        setupClickListeners();

        // 修正：ProductManager 现在接收 Context 对象
        productManager = ProductManager.getInstance(this);
    }

    private void initCategoryMap() {
        categoryMap.put("水果", 1);
        categoryMap.put("蔬菜", 2);
        categoryMap.put("肉类", 3);
        categoryMap.put("海鲜", 4);
        categoryMap.put("乳制品", 5);
        categoryMap.put("熟食", 6);
        categoryMap.put("粮油调味", 7);
        categoryMap.put("休闲零食", 8);
    }

    private void initViews() {
        etTitle = findViewById(R.id.et_title);
        etDescription = findViewById(R.id.et_description);
        etPrice = findViewById(R.id.et_price);
        etGroupPrice = findViewById(R.id.et_group_price);
        etStock = findViewById(R.id.et_stock);
        etNeedNum = findViewById(R.id.et_need_num);
        spinnerCategory = findViewById(R.id.spinner_category);
        ivProductImage = findViewById(R.id.iv_product_image);
        btnSelectImage = findViewById(R.id.btn_select_image);
        btnSubmit = findViewById(R.id.btn_submit);

        // 设置分类Spinner
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.categories, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
    }

    private void setupClickListeners() {
        btnSelectImage.setOnClickListener(v -> selectImage());
        btnSubmit.setOnClickListener(v -> submitProduct());
    }

    private void selectImage() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            selectedImageUri = data.getData();
            ivProductImage.setImageURI(selectedImageUri);
        }
    }

    private void submitProduct() {
        if (!validateInputs()) {
            return;
        }

        try {
            // 获取输入的值
            String title = etTitle.getText().toString().trim();
            String description = etDescription.getText().toString().trim();
            double price = Double.parseDouble(etPrice.getText().toString().trim());
            double groupPrice = Double.parseDouble(etGroupPrice.getText().toString().trim());
            int stock = Integer.parseInt(etStock.getText().toString().trim());
            int needNum = Integer.parseInt(etNeedNum.getText().toString().trim());
            String categoryName = spinnerCategory.getSelectedItem().toString();
            int categoryId = categoryMap.get(categoryName);

            // 创建商品对象
            Product product = new Product();
            product.setTitle(title);
            product.setDescription(description);
            product.setPrice(price);
            product.setGroupPrice(groupPrice);
            product.setStock(stock);
            product.setNeedNum(needNum);
            product.setCategoryId(categoryId);
            product.setStatus("上架");
            product.setStartAt(System.currentTimeMillis());
            product.setEndAt(System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000); // 30天后结束

            // 如果有图片，设置图片URL（这里简单处理，实际应该上传到服务器）
            if (selectedImageUri != null) {
                product.setImageUrl(selectedImageUri.toString());
            } else {
                // 使用默认图片
                product.setImageUrl("https://picsum.photos/200/200?random=" + System.currentTimeMillis());
            }

            // 保存商品
            boolean success = productManager.addProduct(product);

            if (success) {
                Toast.makeText(this, "商品上传成功！", Toast.LENGTH_SHORT).show();

                // 返回首页
                Intent intent = new Intent(this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
            } else {
                Toast.makeText(this, "商品上传失败，请重试", Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Toast.makeText(this, "上传失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private boolean validateInputs() {
        boolean isValid = true;

        // 验证标题
        if (etTitle.getText().toString().trim().isEmpty()) {
            etTitle.setError("请输入商品标题");
            isValid = false;
        } else {
            etTitle.setError(null);
        }

        // 验证价格
        if (etPrice.getText().toString().trim().isEmpty()) {
            etPrice.setError("请输入商品原价");
            isValid = false;
        } else {
            try {
                double price = Double.parseDouble(etPrice.getText().toString().trim());
                if (price <= 0) {
                    etPrice.setError("价格必须大于0");
                    isValid = false;
                } else {
                    etPrice.setError(null);
                }
            } catch (NumberFormatException e) {
                etPrice.setError("请输入有效的价格");
                isValid = false;
            }
        }

        // 验证拼团价
        if (etGroupPrice.getText().toString().trim().isEmpty()) {
            etGroupPrice.setError("请输入拼团价");
            isValid = false;
        } else {
            try {
                double groupPrice = Double.parseDouble(etGroupPrice.getText().toString().trim());
                double price = Double.parseDouble(etPrice.getText().toString().trim());

                if (groupPrice <= 0) {
                    etGroupPrice.setError("拼团价必须大于0");
                    isValid = false;
                } else if (groupPrice >= price) {
                    etGroupPrice.setError("拼团价必须低于原价");
                    isValid = false;
                } else {
                    etGroupPrice.setError(null);
                }
            } catch (NumberFormatException e) {
                etGroupPrice.setError("请输入有效的价格");
                isValid = false;
            }
        }

        // 可以在这里添加对库存、成团人数等的验证

        return isValid;
    }
}