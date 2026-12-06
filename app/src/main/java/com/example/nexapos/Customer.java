package com.example.nexapos;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class Customer {
    private String name;
    private String phone;
    private String address;
    private String type;

    public Customer(String name, String phone, String address, String type) {
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.type = type;
    }

    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public String getType() { return type; }

    public static Customer fromJson(JSONObject o) throws JSONException {
        return new Customer(
                o.getString("name"),
                o.getString("phone"),
                o.optString("address"),
                o.optString("type"));
    }

    public static ArrayList<Customer> listFromJson(String text) throws JSONException {
        ArrayList<Customer> list = new ArrayList<>();
        JSONArray array = new JSONArray(text);
        for (int i = 0; i < array.length(); i++) {
            list.add(fromJson(array.getJSONObject(i)));
        }
        return list;
    }

    @Override
    public String toString() {
        return name + "  •  " + phone;
    }
}