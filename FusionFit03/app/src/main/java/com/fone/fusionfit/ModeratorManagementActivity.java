package com.fone.fusionfit;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.fone.fusionfit.models.Moderator;

import java.util.ArrayList;

public class ModeratorManagementActivity extends AppCompatActivity implements ModeratorAdapter.OnModeratorActionListener {

    DatabaseHelper db;
    RecyclerView rv;
    ModeratorAdapter adapter;
    ArrayList<Moderator> data = new ArrayList<>();
    EditText etSearch;
    Button btnAdd, btnBack;

    ActivityResultLauncher<Intent> addEditLauncher;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_moderator_management);
        db = new DatabaseHelper(this);

        rv = findViewById(R.id.recyclerModerators);
        etSearch = findViewById(R.id.etSearchModerator);
        btnAdd = findViewById(R.id.btnAddModerator);
        btnBack = findViewById(R.id.btnBack);

        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ModeratorAdapter(data, this);
        rv.setAdapter(adapter);

        btnAdd.setOnClickListener(v -> {
            Intent i = new Intent(this, AddEditModeratorActivity.class);
            addEditLauncher.launch(i);
        });
        btnBack.setOnClickListener(v -> finish());

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { loadModerators(s.toString()); }
        });

        addEditLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK) {
                loadModerators(etSearch.getText().toString());
                Toast.makeText(this, "Updated moderator list", Toast.LENGTH_SHORT).show();
            }
        });

        loadModerators("");
    }

    private void loadModerators(String q) {
        data.clear();
        Cursor c;
        if (q == null || q.isEmpty()) {
            c = db.getAllModerators();
        } else {
            c = db.searchModerators(q);
        }
        if (c != null) {
            while (c.moveToNext()) {
                Moderator m = new Moderator();
                m.id = c.getInt(c.getColumnIndexOrThrow("id"));
                m.firstName = c.getString(c.getColumnIndexOrThrow("first_name"));
                m.lastName = c.getString(c.getColumnIndexOrThrow("last_name"));
                m.email = c.getString(c.getColumnIndexOrThrow("email"));
                m.domain = c.getString(c.getColumnIndexOrThrow("domain"));
                m.contactNo = c.getString(c.getColumnIndexOrThrow("contact_no"));
                m.profilePhotoUri = c.getString(c.getColumnIndexOrThrow("profile_photo_uri"));
                data.add(m);
            }
            c.close();
        }
        adapter.notifyDataSetChanged();
    }

    @Override
    public void onEdit(Moderator moderator) {
        Intent i = new Intent(this, AddEditModeratorActivity.class);
        i.putExtra("id", moderator.id);
        i.putExtra("first", moderator.firstName);
        i.putExtra("last", moderator.lastName);
        i.putExtra("email", moderator.email);
        i.putExtra("domain", moderator.domain);
        i.putExtra("contact", moderator.contactNo);
        i.putExtra("photo", moderator.profilePhotoUri);
        addEditLauncher.launch(i);
    }

    @Override
    public void onDelete(Moderator moderator) {
        boolean ok = db.deleteModerator(moderator.id);
        if (ok) {
            loadModerators(etSearch.getText().toString());
        } else {
            Toast.makeText(this, "Delete failed", Toast.LENGTH_SHORT).show();
        }
    }
}
