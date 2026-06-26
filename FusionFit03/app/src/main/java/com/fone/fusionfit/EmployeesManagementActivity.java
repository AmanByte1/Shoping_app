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

public class EmployeesManagementActivity extends AppCompatActivity {
    DatabaseHelper db;
    RecyclerView rv;
    SimpleTextAdapter adapter;
    ArrayList<String> items = new ArrayList<>();
    ArrayList<Integer> ids = new ArrayList<>();
    EditText etSearch;
    Button btnBack;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employees_management);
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
        Cursor c = (q==null||q.isEmpty())? db.getAllEmployees(): db.searchEmployees(q);
        if(c!=null){
            while(c.moveToNext()){
                int id = c.getInt(c.getColumnIndexOrThrow("id"));
                String name=c.getString(c.getColumnIndexOrThrow("first_name"))+" "+c.getString(c.getColumnIndexOrThrow("last_name"));
                String position = c.getString(c.getColumnIndexOrThrow("position"));
                ids.add(id);
                items.add(name+"\n"+(position!=null?position:""));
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
        b.setTitle("Add Employee");
        android.widget.LinearLayout l = new android.widget.LinearLayout(this);
        l.setOrientation(android.widget.LinearLayout.VERTICAL);
        final EditText etFirst = new EditText(this); etFirst.setHint("First Name"); l.addView(etFirst);
        final EditText etLast = new EditText(this); etLast.setHint("Last Name"); l.addView(etLast);
        final EditText etEmail = new EditText(this); etEmail.setHint("Email"); l.addView(etEmail);
        final EditText etPass = new EditText(this); etPass.setHint("Password"); l.addView(etPass);
        final EditText etGender = new EditText(this); etGender.setHint("Gender"); l.addView(etGender);
        final EditText etAddr = new EditText(this); etAddr.setHint("Address"); l.addView(etAddr);
        final EditText etContact = new EditText(this); etContact.setHint("Contact No"); l.addView(etContact);
        final EditText etPos = new EditText(this); etPos.setHint("Position"); l.addView(etPos);
        final EditText etDate = new EditText(this); etDate.setHint("YYYY-MM-DD"); l.addView(etDate);
        b.setView(l);
        b.setPositiveButton("Save", (d,w)->{
            boolean ok = db.insertEmployee(
                    etFirst.getText().toString().trim(), etLast.getText().toString().trim(), etEmail.getText().toString().trim(), etPass.getText().toString().trim(),
                    etGender.getText().toString().trim(), etAddr.getText().toString().trim(), etContact.getText().toString().trim(), etPos.getText().toString().trim(), etDate.getText().toString().trim());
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
        String name = parts.length>0?parts[0]:"";
        String pos = parts.length>1?parts[1]:"";
        String[] nm = name.split(" ",2);
        String first = nm.length>0?nm[0]:"";
        String last = nm.length>1?nm[1]:"";
        android.app.AlertDialog.Builder b = new android.app.AlertDialog.Builder(this);
        b.setTitle("Edit Employee");
        android.widget.LinearLayout l = new android.widget.LinearLayout(this);
        l.setOrientation(android.widget.LinearLayout.VERTICAL);
        final EditText etFirst = new EditText(this); etFirst.setText(first); l.addView(etFirst);
        final EditText etLast = new EditText(this); etLast.setText(last); l.addView(etLast);
        final EditText etEmail = new EditText(this); etEmail.setHint("Email"); l.addView(etEmail);
        final EditText etGender = new EditText(this); etGender.setHint("Gender"); l.addView(etGender);
        final EditText etAddr = new EditText(this); etAddr.setHint("Address"); l.addView(etAddr);
        final EditText etContact = new EditText(this); etContact.setHint("Contact No"); l.addView(etContact);
        final EditText etPos = new EditText(this); etPos.setText(pos); l.addView(etPos);
        final EditText etDate = new EditText(this); etDate.setHint("YYYY-MM-DD"); l.addView(etDate);
        b.setView(l);
        b.setPositiveButton("Update", (d,w)->{
            boolean ok = db.updateEmployee(id, etFirst.getText().toString().trim(), etLast.getText().toString().trim(), etEmail.getText().toString().trim(),
                    etGender.getText().toString().trim(), etAddr.getText().toString().trim(), etContact.getText().toString().trim(), etPos.getText().toString().trim(), etDate.getText().toString().trim());
            if (ok) load(etSearch.getText().toString());
        });
        b.setNegativeButton("Cancel", null);
        b.show();
    }

    private void deleteDialog(int position) {
        if (position < 0 || position >= ids.size()) return;
        int id = ids.get(position);
        new android.app.AlertDialog.Builder(this)
            .setTitle("Delete Employee")
            .setMessage("Are you sure?")
            .setPositiveButton("Delete", (d,w)-> { if (db.deleteEmployee(id)) load(etSearch.getText().toString()); })
            .setNegativeButton("Cancel", null)
            .show();
    }
}
