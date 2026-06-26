package com.fone.fusionfit;

import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class UsersManagementActivity extends AppCompatActivity {
    DatabaseHelper db;
    RecyclerView rv;
    SimpleTextAdapter adapter;
    ArrayList<String> items = new ArrayList<>();
    EditText etSearch;
    Button btnBack;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_users_management);
        db = new DatabaseHelper(this);
        rv = findViewById(R.id.recycler);
        etSearch = findViewById(R.id.etSearch);
        btnBack = findViewById(R.id.btnBack);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SimpleTextAdapter(items);
        rv.setAdapter(adapter);
        btnBack.setOnClickListener(v -> finish());
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { load(s.toString()); }
        });
        load("");
    }

    private void load(String q) {
        items.clear();
        Cursor c;
        if (q == null || q.isEmpty()) {
            c = db.getAllUsers();
        } else {
            // reuse generic search by name
            c = db.searchByNameOrDate("users", "first_name", "created_at", q, null, null);
        }
        if (c != null) {
            while (c.moveToNext()) {
                String name = c.getString(c.getColumnIndexOrThrow("first_name")) + " " + c.getString(c.getColumnIndexOrThrow("last_name"));
                String email = c.getString(c.getColumnIndexOrThrow("email"));
                items.add(name + "\n" + email);
            }
            c.close();
        }
        adapter.notifyDataSetChanged();
    }
}
