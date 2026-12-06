package com.example.nexapos;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ToggleButton;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class PurchaseActivity extends AppCompatActivity {

    private final ArrayList<Product> products = new ArrayList<>();
    private final ArrayList<String> productNames = new ArrayList<>();
    private ArrayAdapter<String> productAdapter;

    private Spinner spProduct;
    private EditText etPrice, etQty;
    private ToggleButton tbStatus;
    private TextView tvTotal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_purchase);

        spProduct = findViewById(R.id.spProduct);
        etPrice = findViewById(R.id.etPrice);
        etQty = findViewById(R.id.etQty);
        tbStatus = findViewById(R.id.tbStatus);
        tvTotal = findViewById(R.id.tvTotal);
        Button btnComplete = findViewById(R.id.btnCompletePurchase);

        productAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, productNames);
        productAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spProduct.setAdapter(productAdapter);

        spProduct.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                showSelectedProduct();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        btnComplete.setOnClickListener(v -> completePurchase());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProducts();
    }

    private void loadProducts() {
        Object current = spProduct.getSelectedItem();
        String keep = current == null ? null : current.toString();

        ApiClient.get(this, "products.php", response -> {
            try {
                ArrayList<Product> loaded = Product.listFromJson(response);
                products.clear();
                products.addAll(loaded);

                productNames.clear();
                for (Product p : loaded) {
                    productNames.add(p.getName());
                }
                productAdapter.notifyDataSetChanged();

                int index = keep == null ? -1 : productNames.indexOf(keep);
                if (index >= 0) {
                    spProduct.setSelection(index);
                }
                showSelectedProduct();
            } catch (JSONException e) {
                Toast.makeText(this, R.string.msg_bad_response, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private Product getSelectedProduct() {
        int position = spProduct.getSelectedItemPosition();
        if (position < 0 || position >= products.size()) {
            return null;
        }
        return products.get(position);
    }

    // Pre-fill the product's current purchase price
    private void showSelectedProduct() {
        Product p = getSelectedProduct();
        if (p == null) {
            etPrice.setText("");
        } else {
            etPrice.setText(String.valueOf(p.getPurchasePrice()));
        }
    }

    private void completePurchase() {
        Product product = getSelectedProduct();
        if (product == null) {
            Toast.makeText(this, R.string.msg_select_product, Toast.LENGTH_SHORT).show();
            return;
        }

        String qtyText = etQty.getText().toString().trim();
        String priceText = etPrice.getText().toString().trim();
        if (qtyText.isEmpty() || priceText.isEmpty()) {
            Toast.makeText(this, R.string.msg_fill_all, Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int qty = Integer.parseInt(qtyText);
            double price = Double.parseDouble(priceText);
            if (qty <= 0) {
                Toast.makeText(this, R.string.msg_enter_quantity, Toast.LENGTH_SHORT).show();
                return;
            }

            double total = qty * price;
            String status = tbStatus.isChecked()
                    ? getString(R.string.status_paid)
                    : getString(R.string.status_unpaid);

            Map<String, String> params = new HashMap<>();
            params.put("product_name", product.getName());
            params.put("quantity", String.valueOf(qty));
            params.put("price", String.valueOf(price));
            params.put("total", String.valueOf(total));
            params.put("payment_status", status);

            tvTotal.setText(getString(R.string.money_format, total));

            ApiClient.post(this, "purchases.php", params, response -> {
                if (ApiClient.showReply(this, response)) {
                    etQty.setText("");
                    tvTotal.setText(getString(R.string.money_format, total));
                    loadProducts();   // stock and purchase price changed on the server
                }
            });
        } catch (NumberFormatException e) {
            Toast.makeText(this, R.string.msg_fill_all, Toast.LENGTH_SHORT).show();
        }
    }
}