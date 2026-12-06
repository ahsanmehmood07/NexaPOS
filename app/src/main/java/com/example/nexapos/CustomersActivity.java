package com.example.nexapos;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class CustomersActivity extends AppCompatActivity {

    private EditText etName, etPhone, etAddress;
    private RadioGroup rgType;
    private ListView listCustomers;
    private TextView tvEmpty;

    private final ArrayList<Customer> customers = new ArrayList<>();
    private ArrayAdapter<Customer> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customers);

        // true when the Sale screen opened this screen to pick a customer
        boolean selectMode = getIntent().getBooleanExtra("select_mode", false);

        etName = findViewById(R.id.etCustomerName);
        etPhone = findViewById(R.id.etPhone);
        etAddress = findViewById(R.id.etAddress);
        rgType = findViewById(R.id.rgType);
        listCustomers = findViewById(R.id.listCustomers);
        tvEmpty = findViewById(R.id.tvEmpty);
        Button btnAdd = findViewById(R.id.btnAddCustomer);
        Button btnClear = findViewById(R.id.btnClearCustomer);

        adapter = new ArrayAdapter<>(this, R.layout.row_text, R.id.tvRowText, customers);
        listCustomers.setAdapter(adapter);

        btnAdd.setOnClickListener(v -> addCustomer());
        btnClear.setOnClickListener(v -> clearFields());

        listCustomers.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= customers.size()) return;
            Customer c = customers.get(position);

            if (selectMode) {
                Intent result = new Intent();
                result.putExtra("customer_name", c.getName());
                setResult(RESULT_OK, result);
                finish();
            } else {
                Toast.makeText(this,
                        getString(R.string.msg_customer_selected, c.getName()),
                        Toast.LENGTH_SHORT).show();
            }
        });

        // Long press opens the phone dialer (implicit Intent)
        listCustomers.setOnItemLongClickListener((parent, view, position, id) -> {
            if (position < customers.size()) {
                Customer c = customers.get(position);
                startActivity(new Intent(Intent.ACTION_DIAL,
                        Uri.parse("tel:" + Uri.encode(c.getPhone()))));
            }
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCustomers();
    }

    private void loadCustomers() {
        ApiClient.get(this, "customers.php", response -> {
            try {
                ArrayList<Customer> loaded = Customer.listFromJson(response);
                customers.clear();
                customers.addAll(loaded);
                adapter.notifyDataSetChanged();
                ListHelper.fitHeight(listCustomers);
                tvEmpty.setVisibility(customers.isEmpty() ? View.VISIBLE : View.GONE);
            } catch (JSONException e) {
                Toast.makeText(this, R.string.msg_bad_response, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void addCustomer() {
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String address = etAddress.getText().toString().trim();

        if (name.isEmpty() || phone.isEmpty() || address.isEmpty()) {
            Toast.makeText(this, R.string.msg_fill_all, Toast.LENGTH_SHORT).show();
            return;
        }

        RadioButton selected = findViewById(rgType.getCheckedRadioButtonId());

        Map<String, String> params = new HashMap<>();
        params.put("name", name);
        params.put("phone", phone);
        params.put("address", address);
        params.put("type", selected.getText().toString());

        ApiClient.post(this, "customers.php", params, response -> {
            if (ApiClient.showReply(this, response)) {
                clearFields();
                loadCustomers();
            }
        });
    }

    private void clearFields() {
        etName.setText("");
        etPhone.setText("");
        etAddress.setText("");
        rgType.check(R.id.rbRetail);
        etName.requestFocus();
    }
}