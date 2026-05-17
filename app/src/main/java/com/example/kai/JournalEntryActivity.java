package com.example.kai;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.firebase.Timestamp;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class JournalEntryActivity extends AppCompatActivity {

    public static final String EXTRA_ENTRY_ID   = "entry_id";
    public static final String EXTRA_ENTRY_TEXT = "entry_text";
    public static final String EXTRA_ENTRY_TYPE = "entry_type";
    public static final String EXTRA_PROMPT     = "prompt";

    private EditText entryInput;
    private TextView entryDateTv, promptTv, saveBtn, deleteBtn;
    private CardView promptCard;

    private String existingEntryId = null;
    private String entryType = JournalEntry.TYPE_FREE;
    private String prompt    = null;

    private JournalRepository repo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_journal_entry);

        repo = new JournalRepository();

        entryInput  = findViewById(R.id.entryInput);
        entryDateTv = findViewById(R.id.entryDateTv);
        promptTv    = findViewById(R.id.promptTv);
        saveBtn     = findViewById(R.id.saveBtn);
        deleteBtn   = findViewById(R.id.deleteBtn);
        promptCard  = findViewById(R.id.promptCard);

        entryDateTv.setText(new SimpleDateFormat(
                "EEEE, MMMM d yyyy · HH:mm", Locale.getDefault())
                .format(new Date()));

        existingEntryId = getIntent().getStringExtra(EXTRA_ENTRY_ID);
        entryType       = getIntent().getStringExtra(EXTRA_ENTRY_TYPE);
        prompt          = getIntent().getStringExtra(EXTRA_PROMPT);

        if (entryType == null) entryType = JournalEntry.TYPE_FREE;

        if (existingEntryId != null) {
            String existingText = getIntent().getStringExtra(EXTRA_ENTRY_TEXT);
            entryInput.setText(existingText);
            deleteBtn.setVisibility(View.VISIBLE);
            ((TextView) findViewById(R.id.entryTitleTv)).setText("edit entry");
        }

        if (JournalEntry.TYPE_PROMPTED.equals(entryType) && prompt != null) {
            promptTv.setText(prompt);
            promptCard.setVisibility(View.VISIBLE);
        }

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() { finish(); }
        });

        findViewById(R.id.backBtn).setOnClickListener(v -> finish());
        saveBtn.setOnClickListener(v -> saveEntry());
        deleteBtn.setOnClickListener(v -> confirmDelete());
    }

    private void saveEntry() {
        String text = entryInput.getText().toString().trim();
        if (text.isEmpty()) {
            Toast.makeText(this, "write something first 🌿", Toast.LENGTH_SHORT).show();
            return;
        }

        saveBtn.setClickable(false);

        if (existingEntryId != null) {
            repo.update(existingEntryId, text, new JournalRepository.OnSaveListener() {
                @Override public void onSuccess(String id) {
                    Toast.makeText(JournalEntryActivity.this,
                            "updated 🌸", Toast.LENGTH_SHORT).show();
                    finish();
                }
                @Override public void onError(Exception e) {
                    saveBtn.setClickable(true);
                    Toast.makeText(JournalEntryActivity.this,
                            "error saving", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            JournalEntry entry = new JournalEntry(
                    repo.getUserId(), text, null, prompt, entryType,
                    new Timestamp(new Date()), JournalRepository.todayKey());

            repo.save(entry, new JournalRepository.OnSaveListener() {
                @Override public void onSuccess(String id) {
                    Toast.makeText(JournalEntryActivity.this,
                            "saved 🌸", Toast.LENGTH_SHORT).show();
                    finish();
                }
                @Override public void onError(Exception e) {
                    saveBtn.setClickable(true);
                    Toast.makeText(JournalEntryActivity.this,
                            "error saving", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setMessage("delete this entry?")
                .setPositiveButton("yes, delete", (d, w) -> {
                    repo.delete(existingEntryId, new JournalRepository.OnDeleteListener() {
                        @Override public void onSuccess() {
                            Toast.makeText(JournalEntryActivity.this,
                                    "deleted", Toast.LENGTH_SHORT).show();
                            finish();
                        }
                        @Override public void onError(Exception e) {
                            Toast.makeText(JournalEntryActivity.this,
                                    "error deleting", Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("cancel", null)
                .show();
    }
}