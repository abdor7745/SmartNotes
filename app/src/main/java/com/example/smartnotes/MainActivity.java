package com.example.smartnotes;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    FloatingActionButton fabAdd;
    TextView tvUserEmail, tvNoteCount;
    ImageView btnLogout;
    LinearLayout layoutEmpty;
    SearchView searchView;
    FirebaseAuth mAuth;
    DatabaseReference dbRef;
    List<Note> noteList;
    NoteAdapter adapter;
    ValueEventListener notesListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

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

        recyclerView = findViewById(R.id.recyclerView);
        fabAdd = findViewById(R.id.fabAdd);
        btnLogout = findViewById(R.id.btnLogout);
        tvUserEmail = findViewById(R.id.tvUserEmail);
        tvNoteCount = findViewById(R.id.tvNoteCount);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        searchView = findViewById(R.id.searchView);

        tvUserEmail.setText(email);

        noteList = new ArrayList<>();
        adapter = new NoteAdapter(
                noteList,
                note -> dbRef.child(note.id).removeValue(),
                note -> {
                    Intent intent = new Intent(this, EditNoteActivity.class);
                    intent.putExtra("noteId", note.id);
                    intent.putExtra("noteTitle", note.title);
                    intent.putExtra("noteContent", note.content);
                    startActivity(intent);
                }
        );

        recyclerView.setLayoutManager(new GridLayoutManager(this,2));
        recyclerView.setAdapter(adapter);

        // Écoute Firebase en temps réel
        notesListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Note> newList = new ArrayList<>();
                for (DataSnapshot noteSnap : snapshot.getChildren()) {
                    Note note = noteSnap.getValue(Note.class);
                    if (note != null) newList.add(note);
                }

                Collections.reverse(newList);

                // Met à jour l'adapter avec la nouvelle liste
                adapter.updateList(newList);

                // Compteur
                int count = newList.size();
                tvNoteCount.setText(count + (count <= 1 ? " note" : " notes"));

                // Écran vide
                if (newList.isEmpty()) {
                    layoutEmpty.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                } else {
                    layoutEmpty.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        };
        dbRef.addValueEventListener(notesListener);

        // Recherche en temps réel
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                adapter.filter(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                // Filtre à chaque lettre tapée
                adapter.filter(newText);
                return true;
            }
        });

        fabAdd.setOnClickListener(v ->
                startActivity(new Intent(this, AddNoteActivity.class))
        );

        // Nouveau → ouvre le profil
        btnLogout.setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class))
        );
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbRef != null && notesListener != null) {
            dbRef.removeEventListener(notesListener);
        }
    }
}