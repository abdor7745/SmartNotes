package com.example.smartnotes;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteViewHolder> {

    private List<Note> noteList = new ArrayList<>();
    private List<Note> noteListFull = new ArrayList<>();
    private String currentQuery = "";
    private OnNoteDeleteListener deleteListener;
    private OnNoteEditListener editListener;

    // Couleurs des cartes
    private final int[] cardColors = {
            0xFFFFFFFF,  // Blanc
            0xFFF0EEFF,  // Violet clair
            0xFFFFEEF0,  // Rose clair
            0xFFEEF8F0,  // Vert clair
            0xFFFFF8EE,  // Orange clair
            0xFFEEF4FF   // Bleu clair
    };

    public interface OnNoteDeleteListener {
        void onDelete(Note note);
    }

    public interface OnNoteEditListener {
        void onEdit(Note note);
    }

    public NoteAdapter(List<Note> noteList,
                       OnNoteDeleteListener deleteListener,
                       OnNoteEditListener editListener) {
        if (noteList != null) {
            this.noteList = noteList;
            this.noteListFull = new ArrayList<>(noteList);
        }
        this.deleteListener = deleteListener;
        this.editListener = editListener;
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_note, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        Note note = noteList.get(position);
        holder.tvTitle.setText(note.title);
        holder.tvContent.setText(note.content);

        // Formate la date en style "OCT 12"
        if (note.date != null && note.date.length() >= 8) {
            try {
                String[] parts = note.date.split("/");
                String[] months = {"", "JAN", "FÉV", "MAR", "AVR",
                        "MAI", "JUN", "JUL", "AOÛ", "SEP", "OCT", "NOV", "DÉC"};
                int month = Integer.parseInt(parts[1]);
                holder.tvDate.setText(months[month] + " " + parts[0]);
            } catch (Exception e) {
                holder.tvDate.setText(note.date);
            }
        }

        // Couleur alternée selon la position
        int color = cardColors[position % cardColors.length];
        holder.cardNote.setCardBackgroundColor(color);

        holder.btnDelete.setOnClickListener(v -> deleteListener.onDelete(note));
        holder.btnEdit.setOnClickListener(v -> editListener.onEdit(note));
        // Clic sur toute la carte → modifier aussi
        holder.itemView.setOnClickListener(v -> editListener.onEdit(note));
    }

    @Override
    public int getItemCount() {
        return noteList.size();
    }

    public void updateList(List<Note> newList) {
        this.noteListFull = new ArrayList<>(newList);
        filter(currentQuery);
    }

    public void filter(String query) {
        this.currentQuery = query.toLowerCase().trim();
        noteList.clear();
        if (currentQuery.isEmpty()) {
            noteList.addAll(noteListFull);
        } else {
            for (Note note : noteListFull) {
                String title = note.title != null ? note.title.toLowerCase() : "";
                String content = note.content != null ? note.content.toLowerCase() : "";
                if (title.contains(currentQuery) || content.contains(currentQuery)) {
                    noteList.add(note);
                }
            }
        }
        notifyDataSetChanged();
    }

    static class NoteViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvContent, tvDate;
        ImageView btnDelete, btnEdit;
        CardView cardNote;

        public NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvNoteTitle);
            tvContent = itemView.findViewById(R.id.tvNoteContent);
            tvDate = itemView.findViewById(R.id.tvNoteDate);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            cardNote = itemView.findViewById(R.id.cardNote);
        }
    }
}