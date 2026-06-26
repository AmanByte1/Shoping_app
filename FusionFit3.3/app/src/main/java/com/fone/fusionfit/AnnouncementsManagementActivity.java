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

public class AnnouncementsManagementActivity extends AppCompatActivity {
    DatabaseHelper db;
    RecyclerView rv;
    SimpleTextAdapter adapter;
    ArrayList<String> items = new ArrayList<>();
    EditText etSearch;
    Button btnBack;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_announcements_management);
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
        Cursor c = (q==null||q.isEmpty())? db.getAllAnnouncements(): db.searchAnnouncements(q);
        if(c!=null){
            while(c.moveToNext()){
                String title=c.getString(c.getColumnIndexOrThrow("title"));
                String date=c.getString(c.getColumnIndexOrThrow("announcement_date"));
                items.add(title+ (date!=null?"\n"+date:"") );
            }
            c.close();
        }
        adapter.notifyDataSetChanged();
    }
}
