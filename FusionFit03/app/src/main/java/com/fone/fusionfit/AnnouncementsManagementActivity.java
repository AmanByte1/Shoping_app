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
    ArrayList<Integer> ids = new ArrayList<>();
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
        Cursor c = (q==null||q.isEmpty())? db.getAllAnnouncements(): db.searchAnnouncements(q);
        if(c!=null){
            while(c.moveToNext()){
                int id = c.getInt(c.getColumnIndexOrThrow("id"));
                String title=c.getString(c.getColumnIndexOrThrow("title"));
                String date=c.getString(c.getColumnIndexOrThrow("announcement_date"));
                ids.add(id);
                items.add(title+ (date!=null?"\n"+date:"") );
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
        b.setTitle("Add Announcement");
        android.widget.LinearLayout l = new android.widget.LinearLayout(this);
        l.setOrientation(android.widget.LinearLayout.VERTICAL);
        final EditText etTitle = new EditText(this); etTitle.setHint("Title"); l.addView(etTitle);
        final EditText etContent = new EditText(this); etContent.setHint("Content"); l.addView(etContent);
        final EditText etType = new EditText(this); etType.setHint("Type"); l.addView(etType);
        final EditText etDate = new EditText(this); etDate.setHint("YYYY-MM-DD"); l.addView(etDate);
        b.setView(l);
        b.setPositiveButton("Save", (d, w) -> {
            boolean ok = db.insertAnnouncement(etTitle.getText().toString().trim(), etContent.getText().toString().trim(), etType.getText().toString().trim(), etDate.getText().toString().trim());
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
        String title = parts.length > 0 ? parts[0] : "";
        String date = parts.length > 1 ? parts[1] : "";
        android.app.AlertDialog.Builder b = new android.app.AlertDialog.Builder(this);
        b.setTitle("Edit Announcement");
        android.widget.LinearLayout l = new android.widget.LinearLayout(this);
        l.setOrientation(android.widget.LinearLayout.VERTICAL);
        final EditText etTitle = new EditText(this); etTitle.setText(title); l.addView(etTitle);
        final EditText etContent = new EditText(this); etContent.setHint("Content"); l.addView(etContent);
        final EditText etType = new EditText(this); etType.setHint("Type"); l.addView(etType);
        final EditText etDate = new EditText(this); etDate.setText(date); l.addView(etDate);
        b.setView(l);
        b.setPositiveButton("Update", (d, w) -> {
            boolean ok = db.updateAnnouncement(id, etTitle.getText().toString().trim(), etContent.getText().toString().trim(), etType.getText().toString().trim(), etDate.getText().toString().trim());
            if (ok) load(etSearch.getText().toString());
        });
        b.setNegativeButton("Cancel", null);
        b.show();
    }

    private void deleteDialog(int position) {
        if (position < 0 || position >= ids.size()) return;
        int id = ids.get(position);
        new android.app.AlertDialog.Builder(this)
            .setTitle("Delete Announcement")
            .setMessage("Are you sure?")
            .setPositiveButton("Delete", (d, w) -> { if (db.deleteAnnouncement(id)) load(etSearch.getText().toString()); })
            .setNegativeButton("Cancel", null)
            .show();
    }
}
