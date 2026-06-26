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
    ArrayList<Integer> ids = new ArrayList<>();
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
        adapter.setOnItemClickListener(position -> editDialog(position));
        adapter.setOnItemLongClickListener(position -> { deleteDialog(position); return true; });
        etSearch.addTextChangedListener(new TextWatcher(){
            @Override public void beforeTextChanged(CharSequence s,int st,int c,int a){}
            @Override public void onTextChanged(CharSequence s,int st,int b,int c){}
            @Override public void afterTextChanged(Editable s){ load(s.toString());}
        });
        load("");
    }

    private void load(String q){
        items.clear();
        ids.clear();
        Cursor c = (q==null||q.isEmpty())? db.getAllCouriers(): db.searchByNameOrDate("couriers","name","created_at",q,null,null);
        if(c!=null){
            while(c.moveToNext()){
                int id = c.getInt(c.getColumnIndexOrThrow("id"));
                String name=c.getString(c.getColumnIndexOrThrow("name"));
                String contact=c.getString(c.getColumnIndexOrThrow("contact_info"));
                ids.add(id);
                items.add(name+"\n"+(contact!=null?contact:""));
            }
            c.close();
        }
        adapter.notifyDataSetChanged();
    }

    @Override public boolean onCreateOptionsMenu(android.view.Menu menu) {
        menu.add("Add");
        return true;
    }

    @Override public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if ("Add".contentEquals(item.getTitle())) { addDialog(); return true; }
        return super.onOptionsItemSelected(item);
    }

    private void addDialog() {
        android.app.AlertDialog.Builder b = new android.app.AlertDialog.Builder(this);
        b.setTitle("Add Courier");
        android.widget.LinearLayout l = new android.widget.LinearLayout(this);
        l.setOrientation(android.widget.LinearLayout.VERTICAL);
        final EditText etName = new EditText(this); etName.setHint("Name"); l.addView(etName);
        final EditText etContact = new EditText(this); etContact.setHint("Contact Info"); l.addView(etContact);
        final EditText etAreas = new EditText(this); etAreas.setHint("Delivery Areas"); l.addView(etAreas);
        b.setView(l);
        b.setPositiveButton("Save", (d,w)->{
            boolean ok = db.insertCourier(etName.getText().toString().trim(), etContact.getText().toString().trim(), etAreas.getText().toString().trim());
            if (ok) load(etSearch.getText().toString());
        });
        b.setNegativeButton("Cancel", null);
        b.show();
    }

    private void editDialog(int position) {
        if (position < 0 || position >= ids.size()) return;
        int id = ids.get(position);
        String line = items.get(position);
        String[] parts = line.split("\n", 2);
        String name = parts.length > 0 ? parts[0] : "";
        String contact = parts.length > 1 ? parts[1] : "";
        android.app.AlertDialog.Builder b = new android.app.AlertDialog.Builder(this);
        b.setTitle("Edit Courier");
        android.widget.LinearLayout l = new android.widget.LinearLayout(this);
        l.setOrientation(android.widget.LinearLayout.VERTICAL);
        final EditText etName = new EditText(this); etName.setText(name); l.addView(etName);
        final EditText etContact = new EditText(this); etContact.setText(contact); l.addView(etContact);
        final EditText etAreas = new EditText(this); etAreas.setHint("Delivery Areas"); l.addView(etAreas);
        final android.widget.CheckBox cbActive = new android.widget.CheckBox(this); cbActive.setText("Active"); cbActive.setChecked(true); l.addView(cbActive);
        b.setView(l);
        b.setPositiveButton("Update", (d,w)->{
            boolean ok = db.updateCourier(id, etName.getText().toString().trim(), etContact.getText().toString().trim(), etAreas.getText().toString().trim(), cbActive.isChecked());
            if (ok) load(etSearch.getText().toString());
        });
        b.setNegativeButton("Cancel", null);
        b.show();
    }

    private void deleteDialog(int position) {
        if (position < 0 || position >= ids.size()) return;
        int id = ids.get(position);
        new android.app.AlertDialog.Builder(this)
            .setTitle("Delete Courier")
            .setMessage("Are you sure?")
            .setPositiveButton("Delete", (d,w)-> { if (db.deleteCourier(id)) load(etSearch.getText().toString()); })
            .setNegativeButton("Cancel", null)
            .show();
    }
}
