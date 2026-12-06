package com.example.nexapos;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class Product {
    private int id;
    private String name;
    private String category;
    private double salePrice;
    private double purchasePrice;
    private int quantity;
    private boolean taxable;

    public Product(int id, String name, String category, double salePrice,
                   double purchasePrice, int quantity, boolean taxable) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.salePrice = salePrice;
        this.purchasePrice = purchasePrice;
        this.quantity = quantity;
        this.taxable = taxable;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getSalePrice() { return salePrice; }
    public double getPurchasePrice() { return purchasePrice; }
    public int getQuantity() { return quantity; }
    public boolean isTaxable() { return taxable; }

    // Builds one Product from one JSON object sent by the server
    public static Product fromJson(JSONObject o) throws JSONException {
        return new Product(
                o.getInt("id"),
                o.getString("name"),
                o.getString("category"),
                o.getDouble("sale_price"),
                o.getDouble("purchase_price"),
                o.getInt("quantity"),
                o.optBoolean("taxable", false));
    }

    // Builds a whole list from the JSON array text
    public static ArrayList<Product> listFromJson(String text) throws JSONException {
        ArrayList<Product> list = new ArrayList<>();
        JSONArray array = new JSONArray(text);
        for (int i = 0; i < array.length(); i++) {
            list.add(fromJson(array.getJSONObject(i)));
        }
        return list;
    }
}