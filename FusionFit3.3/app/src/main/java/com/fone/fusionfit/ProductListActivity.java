package com.fone.fusionfit;

import android.database.Cursor;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.fone.fusionfit.models.Product;

import java.util.ArrayList;

public class ProductListActivity extends AppCompatActivity {

    RecyclerView rv;
    ProductListAdapter adapter;
    ArrayList<Product> data = new ArrayList<>();
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_list);
        db = new DatabaseHelper(this);

        rv = findViewById(R.id.recyclerProducts);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProductListAdapter(data);
        rv.setAdapter(adapter);

        load();
    }

    private void load() {
        data.clear();
        Cursor c = db.getAllProducts();
        if (c != null) {
            while (c.moveToNext()) {
                Product p = new Product();
                p.id = c.getInt(c.getColumnIndexOrThrow("id"));
                p.name = c.getString(c.getColumnIndexOrThrow("name"));
                p.description = c.getString(c.getColumnIndexOrThrow("description"));
                try { p.categoryName = c.getString(c.getColumnIndexOrThrow("category_name")); } catch (Exception ignore) {}
                try { p.imageUrl = c.getString(c.getColumnIndexOrThrow("image_url")); } catch (Exception ignore) {}
                data.add(p);
            }
            c.close();
        }
        adapter.notifyDataSetChanged();
    }
}
