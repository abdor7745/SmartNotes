package com.example.smartnotes;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

public class ProfileActivity extends AppCompatActivity {

    TextView tvInitiale, tvProfileEmail, tvProfileNoteCount;
    ImageView btnBack, btnProfileLogout;
    FirebaseAuth mAuth;
    DatabaseReference dbRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        mAuth = FirebaseAuth.getInstance();

        if (mAuth.getCurrentUser() == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        String uid = mAuth.getCurrentUser().getUid();
        String email = mAuth.getCurrentUser().getEmail();
        dbRef = FirebaseDatabase.getInstance()
                .getReference("users_notes")
                .child(uid);

        tvInitiale = findViewById(R.id.tvInitiale);
        tvProfileEmail = findViewById(R.id.tvProfileEmail);
        tvProfileNoteCount = findViewById(R.id.tvProfileNoteCount);
        btnBack = findViewById(R.id.btnBack);
        btnProfileLogout = findViewById(R.id.btnProfileLogout);

        // Affiche l'initiale de l'email
        if (email != null && !email.isEmpty()) {
            tvInitiale.setText(email.substring(0, 1).toUpperCase());
            tvProfileEmail.setText(email);
        }

        // Compte le nombre de notes
        dbRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                int count = (int) snapshot.getChildrenCount();
                tvProfileNoteCount.setText(String.valueOf(count));
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });

        btnBack.setOnClickListener(v -> finish());

        // Déconnexion depuis le profil
        LinearLayout layoutLogout = findViewById(R.id.layoutLogout);
        if (layoutLogout == null) {
            // Si le layout n'a pas d'ID, on utilise le bouton directement
            btnProfileLogout.setOnClickListener(v -> logout());
        } else {
            layoutLogout.setOnClickListener(v -> logout());
        }
    }

    private void logout() {
        mAuth.signOut();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finishAffinity();
    }
}