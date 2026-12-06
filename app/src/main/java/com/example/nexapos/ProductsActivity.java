package com.example.nexapos;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ProductsActivity extends AppCompatActivity {

    private EditText etName, etSalePrice, etPurchasePrice, etQuantity;
    private Spinner spCategory;
    private CheckBox cbTaxable;
    private ListView listProducts;
    private TextView tvEmpty;

    private final ArrayList<Product> products = new ArrayList<>();
    private ProductAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_products);

        etName = findViewById(R.id.etProductName);
        etSalePrice = findViewById(R.id.etSalePrice);
        etPurchasePrice = findViewById(R.id.etPurchasePrice);
        etQuantity = findViewById(R.id.etQuantity);
        spCategory = findViewById(R.id.spCategory);
        cbTaxable = findViewById(R.id.cbTaxable);
        listProducts = findViewById(R.id.listProducts);
        tvEmpty = findViewById(R.id.tvEmpty);
        Button btnAdd = findViewById(R.id.btnAddProduct);
        Button btnClear = findViewById(R.id.btnClearProduct);

        adapter = new ProductAdapter(this, products);
        listProducts.setAdapter(adapter);

        btnAdd.setOnClickListener(v -> addProduct());
        btnClear.setOnClickListener(v -> clearFields());

        // Long press deletes the product on the server, then reloads the list
        listProducts.setOnItemLongClickListener((parent, view, position, id) -> {
            if (position < products.size()) {
                Product p = products.get(position);
                Map<String, String> params = new HashMap<>();
                params.put("action", "delete");
                params.put("id", String.valueOf(p.getId()));

                ApiClient.post(this, "products.php", params, response -> {
                    if (ApiClient.showReply(this, response)) {
                        loadProducts();
                    }
                });
            }
            return true;
        });
    }

    // Reload every time the screen comes back to the front
    @Override
    protected void onResume() {
        super.onResume();
        loadProducts();
    }

    private void loadProducts() {
        ApiClient.get(this, "products.php", response -> {
            try {
                ArrayList<Product> loaded = Product.listFromJson(response);
                products.clear();
                products.addAll(loaded);
                adapter.notifyDataSetChanged();
                ListHelper.fitHeight(listProducts);
                tvEmpty.setVisibility(products.isEmpty() ? View.VISIBLE : View.GONE);
            } catch (JSONException e) {
                Toast.makeText(this, R.string.msg_bad_response, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void addProduct() {
        String name = etName.getText().toString().trim();
        String salePriceText = etSalePrice.getText().toString().trim();
        String purchasePriceText = etPurchasePrice.getText().toString().trim();
        String quantityText = etQuantity.getText().toString().trim();

        if (name.isEmpty() || salePriceText.isEmpty()
                || purchasePriceText.isEmpty() || quantityText.isEmpty()) {
            Toast.makeText(this, R.string.msg_fill_all, Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double salePrice = Double.parseDouble(salePriceText);
            double purchasePrice = Double.parseDouble(purchasePriceText);
            int quantity = Integer.parseInt(quantityText);

            Map<String, String> params = new HashMap<>();
            params.put("action", "add");
            params.put("name", name);
            params.put("category", spCategory.getSelectedItem().toString());
            params.put("sale_price", String.valueOf(salePrice));
            params.put("purchase_price", String.valueOf(purchasePrice));
            params.put("quantity", String.valueOf(quantity));
            params.put("taxable", String.valueOf(cbTaxable.isChecked()));

            ApiClient.post(this, "products.php", params, response -> {
                if (ApiClient.showReply(this, response)) {
                    clearFields();
                    loadProducts();
                }
            });
        } catch (NumberFormatException e) {
            Toast.makeText(this, R.string.msg_fill_all, Toast.LENGTH_SHORT).show();
        }
    }

    private void clearFields() {
        etName.setText("");
        etSalePrice.setText("");
        etPurchasePrice.setText("");
        etQuantity.setText("");
        cbTaxable.setChecked(false);
        spCategory.setSelection(0);
        etName.requestFocus();
    }
}