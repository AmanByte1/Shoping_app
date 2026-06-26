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

public class PaymentsManagementActivity extends AppCompatActivity {
    DatabaseHelper db;
    RecyclerView rv;
    SimpleTextAdapter adapter;
    ArrayList<String> items = new ArrayList<>();
    EditText etSearch;
    Button btnBack;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payments_management);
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
        Cursor c;
        if(q==null||q.isEmpty()){
            // list all active payments
            c = db.getReadableDatabase().rawQuery("SELECT * FROM payments ORDER BY payment_date DESC", null);
        }else{
            c = db.searchByNameOrDate("payments","payment_method","payment_date",q,null,null);
        }
        if(c!=null){
            while(c.moveToNext()){
                String amt = c.getString(c.getColumnIndexOrThrow("amount"));
                String method = c.getString(c.getColumnIndexOrThrow("payment_method"));
                String status = c.getString(c.getColumnIndexOrThrow("status"));
                String date = c.getString(c.getColumnIndexOrThrow("payment_date"));
                items.add("$"+amt+"  "+(method!=null?method:"")+"  "+(status!=null?status:"")+ (date!=null?"\n"+date:"") );
            }
            c.close();
        }
        adapter.notifyDataSetChanged();
    }
}
