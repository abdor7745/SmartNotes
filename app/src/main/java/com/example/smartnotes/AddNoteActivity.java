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
import java.util.Locale;

public class AddNoteActivity extends AppCompatActivity {

    EditText etTitle, etContent;
    TextView tvDate;
    ImageView btnSave, btnBack;
    DatabaseReference dbRef;
    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_note);

        mAuth = FirebaseAuth.getInstance();
        String uid = mAuth.getCurrentUser().getUid();
        dbRef = FirebaseDatabase.getInstance()
                .getReference("users_notes")
                .child(uid);

        etTitle = findViewById(R.id.etTitle);
        etContent = findViewById(R.id.etContent);
        btnSave = findViewById(R.id.btnSave);
        btnBack = findViewById(R.id.btnBack);
        tvDate = findViewById(R.id.tvDate);

        // Affiche la date actuelle dans la barre du bas
        String date = new SimpleDateFormat("dd MMMM yyyy • HH:mm",
                Locale.getDefault()).format(new Date());
        tvDate.setText(date);

        btnBack.setOnClickListener(v -> finish());

        btnSave.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String content = etContent.getText().toString().trim();

            if (title.isEmpty() && content.isEmpty()) {
                // Note vide → on ne sauvegarde pas, on ferme juste
                finish();
                return;
            }

            // Si titre vide → on met "Sans titre"
            if (title.isEmpty()) title = "Sans titre";

            String dateNote = new SimpleDateFormat("dd/MM/yyyy HH:mm",
                    Locale.getDefault()).format(new Date());

            String noteId = dbRef.push().getKey();
            Note note = new Note(noteId, title, content, dateNote);
            dbRef.child(noteId).setValue(note)
                    .addOnSuccessListener(unused -> finish())
                    .addOnFailureListener(e -> Toast.makeText(this,
                            "Erreur : " + e.getMessage(),
                            Toast.LENGTH_SHORT).show());
        });
    }
}