package com.example.kai;

import android.content.Context;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class JournalAdapter extends RecyclerView.Adapter<JournalAdapter.VH> {

    public interface OnEntryClickListener {
        void onClick(JournalEntry entry);
    }

    private final Context             context;
    private final List<JournalEntry>  entries;
    private final OnEntryClickListener listener;
    private final SimpleDateFormat    fmt =
            new SimpleDateFormat("EEE, MMM d · HH:mm", Locale.getDefault());

    public JournalAdapter(Context context, List<JournalEntry> entries,
                          OnEntryClickListener listener) {
        this.context  = context;
        this.entries  = entries;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context)
                .inflate(R.layout.activity_item_journal_entry, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        JournalEntry entry = entries.get(position);

        // Date
        String date = entry.getTimestamp() != null
                ? fmt.format(entry.getTimestamp().toDate()) : "";
        holder.date.setText(date);

        // Type tag
        holder.typeTag.setText(JournalEntry.TYPE_PROMPTED.equals(entry.getType())
                ? "✨ prompted" : "📝 free write");

        // Prompt
        if (entry.getPrompt() != null && !entry.getPrompt().isEmpty()) {
            holder.prompt.setText("\"" + entry.getPrompt() + "\"");
            holder.prompt.setVisibility(View.VISIBLE);
        } else {
            holder.prompt.setVisibility(View.GONE);
        }

        // Text
        holder.text.setText(entry.getText() != null ? entry.getText() : "");

        // Photo
        if (entry.getPhotoPath() != null && !entry.getPhotoPath().isEmpty()) {
            try {
                holder.photo.setImageBitmap(
                        BitmapFactory.decodeFile(entry.getPhotoPath()));
                holder.photo.setVisibility(View.VISIBLE);
            } catch (Exception e) {
                holder.photo.setVisibility(View.GONE);
            }
        } else {
            holder.photo.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> listener.onClick(entry));
    }

    @Override
    public int getItemCount() { return entries.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView  date, typeTag, prompt, text;
        ImageView photo;

        VH(View v) {
            super(v);
            date    = v.findViewById(R.id.entryDate);
            typeTag = v.findViewById(R.id.entryTypeTag);
            prompt  = v.findViewById(R.id.entryPrompt);
            text    = v.findViewById(R.id.entryText);
            photo   = v.findViewById(R.id.entryPhoto);
        }
    }
}