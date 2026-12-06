package com.example.nexapos;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONException;

import java.util.ArrayList;

public class ReportsActivity extends AppCompatActivity {

    private final ArrayList<String> lines = new ArrayList<>();
    private ArrayAdapter<String> adapter;
    private Spinner spReport;
    private TextView tvTotal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);

        spReport = findViewById(R.id.spReport);
        ListView listReport = findViewById(R.id.listReport);
        tvTotal = findViewById(R.id.tvReportTotal);

        adapter = new ArrayAdapter<>(this, R.layout.row_text, R.id.tvRowText, lines);
        listReport.setAdapter(adapter);

        // Reload the list whenever the Spinner selection changes
        spReport.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                loadReport();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadReport();
    }

    private void loadReport() {
        int requested = spReport.getSelectedItemPosition();
        String endpoint = requested == 0 ? "sales.php"
                : requested == 1 ? "purchases.php" : "products.php";

        ApiClient.get(this, endpoint, response -> {
            // Ignore an old reply if the user already switched to another report
            if (requested != spReport.getSelectedItemPosition()) {
                return;
            }
            try {
                lines.clear();
                double total = 0;

                if (requested == 0) {
                    for (SaleRecord s : SaleRecord.listFromJson(response)) {
                        lines.add(s.toString());
                        total += s.getTotal();
                    }
                    tvTotal.setText(getString(R.string.total_sales, total));
                } else if (requested == 1) {
                    for (PurchaseRecord p : PurchaseRecord.listFromJson(response)) {
                        lines.add(p.toString());
                        total += p.getTotal();
                    }
                    tvTotal.setText(getString(R.string.total_purchases, total));
                } else {
                    for (Product p : Product.listFromJson(response)) {
                        double value = p.getQuantity() * p.getPurchasePrice();
                        lines.add(getString(R.string.stock_line,
                                p.getName(), p.getQuantity(), value));
                        total += value;
                    }
                    tvTotal.setText(getString(R.string.total_stock, total));
                }
                adapter.notifyDataSetChanged();
            } catch (JSONException e) {
                Toast.makeText(this, R.string.msg_bad_response, Toast.LENGTH_SHORT).show();
            }
        });
    }
}