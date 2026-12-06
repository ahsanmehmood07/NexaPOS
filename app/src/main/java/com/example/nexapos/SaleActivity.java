package com.example.nexapos;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class SaleActivity extends AppCompatActivity {

    private static final int REQUEST_CUSTOMER = 101;

    private final ArrayList<Product> products = new ArrayList<>();
    private final ArrayList<String> productNames = new ArrayList<>();
    private ArrayAdapter<String> productAdapter;

    private Spinner spProduct;
    private TextView tvPrice, tvStock, tvDiscount, tvCustomer, tvTotal;
    private EditText etQty;
    private RadioGroup rgPayment;
    private SeekBar seekDiscount;
    private String selectedCustomer = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sale);

        spProduct = findViewById(R.id.spProduct);
        tvPrice = findViewById(R.id.tvPrice);
        tvStock = findViewById(R.id.tvStock);
        tvDiscount = findViewById(R.id.tvDiscount);
        tvCustomer = findViewById(R.id.tvCustomer);
        tvTotal = findViewById(R.id.tvTotal);
        etQty = findViewById(R.id.etQty);
        rgPayment = findViewById(R.id.rgPayment);
        seekDiscount = findViewById(R.id.seekDiscount);
        Button btnSelectCustomer = findViewById(R.id.btnSelectCustomer);
        Button btnComplete = findViewById(R.id.btnCompleteSale);

        productAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, productNames);
        productAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spProduct.setAdapter(productAdapter);

        spProduct.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                showSelectedProduct();
                showTotalPreview();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        seekDiscount.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvDiscount.setText(getString(R.string.discount_value, progress));
                showTotalPreview();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });

        etQty.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                showTotalPreview();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        btnSelectCustomer.setOnClickListener(v -> {
            Intent intent = new Intent(SaleActivity.this, CustomersActivity.class);
            intent.putExtra("select_mode", true);
            startActivityForResult(intent, REQUEST_CUSTOMER);
        });

        btnComplete.setOnClickListener(v -> completeSale());
    }

    // Always reload, so a product added on the Products screen shows up here
    @Override
    protected void onResume() {
        super.onResume();
        loadProducts();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CUSTOMER && resultCode == RESULT_OK && data != null) {
            selectedCustomer = data.getStringExtra("customer_name");
            tvCustomer.setText(getString(R.string.customer_selected, selectedCustomer));
        }
    }

    private void loadProducts() {
        // Remember the selected product so the Spinner doesn't jump back to the first one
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

    private void showSelectedProduct() {
        Product p = getSelectedProduct();
        if (p == null) {
            tvPrice.setText(R.string.money_zero);
            tvStock.setText("");
        } else {
            tvPrice.setText(getString(R.string.money_format, p.getSalePrice()));
            tvStock.setText(getString(R.string.stock_available, p.getQuantity()));
        }
    }

    private int parseQuantity(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private double calculateTotal(Product product, int qty, int discount) {
        double gross = qty * product.getSalePrice();
        return gross - (gross * discount / 100.0);
    }

    private void showTotalPreview() {
        Product p = getSelectedProduct();
        int qty = parseQuantity(etQty.getText().toString().trim());
        if (p == null || qty <= 0) {
            tvTotal.setText(R.string.money_zero);
            return;
        }
        double total = calculateTotal(p, qty, seekDiscount.getProgress());
        tvTotal.setText(getString(R.string.money_format, total));
    }

    private void completeSale() {
        Product product = getSelectedProduct();
        if (product == null) {
            Toast.makeText(this, R.string.msg_select_product, Toast.LENGTH_SHORT).show();
            return;
        }

        int qty = parseQuantity(etQty.getText().toString().trim());
        if (qty <= 0) {
            Toast.makeText(this, R.string.msg_enter_quantity, Toast.LENGTH_SHORT).show();
            return;
        }

        if (qty > product.getQuantity()) {
            Toast.makeText(this, R.string.msg_no_stock, Toast.LENGTH_SHORT).show();
            return;
        }

        int discount = seekDiscount.getProgress();
        double total = calculateTotal(product, qty, discount);

        RadioButton payment = findViewById(rgPayment.getCheckedRadioButtonId());
        String customer = selectedCustomer.isEmpty()
                ? getString(R.string.walk_in) : selectedCustomer;

        Map<String, String> params = new HashMap<>();
        params.put("product_name", product.getName());
        params.put("customer_name", customer);
        params.put("quantity", String.valueOf(qty));
        params.put("price", String.valueOf(product.getSalePrice()));
        params.put("discount", String.valueOf(discount));
        params.put("total", String.valueOf(total));
        params.put("payment_method", payment.getText().toString());

        tvTotal.setText(getString(R.string.money_format, total));

        ApiClient.post(this, "sales.php", params, response -> {
            if (ApiClient.showReply(this, response)) {
                etQty.setText("");
                selectedCustomer = "";
                tvCustomer.setText(R.string.customer_none);
                tvTotal.setText(getString(R.string.money_format, total));
                loadProducts();   // stock is now lower on the server
            }
        });
    }
}