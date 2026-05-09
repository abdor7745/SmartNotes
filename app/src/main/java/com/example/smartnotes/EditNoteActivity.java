package com.example.smartnotes;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class EditNoteActivity extends AppCompatActivity {

    EditText etTitle, etContent;
    TextView tvDate;
    ImageView btnUpdate, btnBack;
    DatabaseReference dbRef;
    FirebaseAuth mAuth;
    String noteId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_note);

        mAuth = FirebaseAuth.getInstance();
        String uid = mAuth.getCurrentUser().getUid();
        dbRef = FirebaseDatabase.getInstance()
                .getReference("users_notes")
                .child(uid);

        etTitle = findViewById(R.id.etTitle);
        etContent = findViewById(R.id.etContent);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnBack = findViewById(R.id.btnBack);
        tvDate = findViewById(R.id.tvDate);

        noteId = getIntent().getStringExtra("noteId");
        String currentTitle = getIntent().getStringExtra("noteTitle");
        String currentContent = getIntent().getStringExtra("noteContent");

        etTitle.setText(currentTitle);
        etContent.setText(currentContent);

        // Date de modification
        String date = new SimpleDateFormat("dd MMMM yyyy • HH:mm",
                Locale.getDefault()).format(new Date());
        tvDate.setText("Modifié le " + date);

        btnBack.setOnClickListener(v -> finish());

        btnUpdate.setOnClickListener(v -> {
            String newTitle = etTitle.getText().toString().trim();
            String newContent = etContent.getText().toString().trim();

            if (newTitle.isEmpty()) newTitle = "Sans titre";

            String newDate = new SimpleDateFormat("dd/MM/yyyy HH:mm",
                    Locale.getDefault()).format(new Date());

            Map<String, Object> updates = new HashMap<>();
            updates.put("title", newTitle);
            updates.put("content", newContent);
            updates.put("date", newDate);

            dbRef.child(noteId).updateChildren(updates)
                    .addOnSuccessListener(unused -> finish())
                    .addOnFailureListener(e -> Toast.makeText(this,
                            "Erreur : " + e.getMessage(),
                            Toast.LENGTH_SHORT).show());
        });
    }
}