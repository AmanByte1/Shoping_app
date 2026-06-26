package com.fone.fusionfit;

import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class CouriersManagementActivity extends AppCompatActivity {
    DatabaseHelper db;
    RecyclerView rv;
    SimpleTextAdapter adapter;
    ArrayList<String> items = new ArrayList<>();
    EditText etSearch;
    Button btnBack;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_couriers_management);
        db = new DatabaseHelper(this);
        rv = findViewById(R.id.recycler);
        etSearch = findViewById(R.id.etSearch);
        btnBack = findViewById(R.id.btnBack);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SimpleTextAdapter(items);
        rv.setAdapter(adapter);
        btnBack.setOnClickListener(v -> finish());
        etSearch.addTextChangedListener(new TextWatcher(){
            @Override public void beforeTextChanged(CharSequence s,int st,int c,int a){}
            @Override public void onTextChanged(CharSequence s,int st,int b,int c){}
            @Override public void afterTextChanged(Editable s){ load(s.toString());}
        });
        load("");
    }

    private void load(String q){
        items.clear();
        Cursor c = (q==null||q.isEmpty())? db.getAllCouriers(): db.searchByNameOrDate("couriers","name","created_at",q,null,null);
        if(c!=null){
            while(c.moveToNext()){
                String name=c.getString(c.getColumnIndexOrThrow("name"));
                String contact=c.getString(c.getColumnIndexOrThrow("contact_info"));
                items.add(name+"\n"+(contact!=null?contact:""));
            }
            c.close();
        }
        adapter.notifyDataSetChanged();
    }
}
