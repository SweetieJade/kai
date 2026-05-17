package com.example.kai;

import android.content.Intent;
import android.os.Bundle;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.Timestamp;

import java.util.Date;

public class EmotionNoteActivity extends AppCompatActivity {

    EditText  noteInput;
    ImageView noteFlowerImg;
    TextView  noteLevelLabel, noteTypeLabel, saveBtn, skipBtn;

    String type;
    int    level;
    String flower;

    boolean navigating = false; // prevent double tap

    EmotionRepository repo;

    private final int[] flowerDrawables = {
            R.drawable.flower_rose,
            R.drawable.flower_lavender,
            R.drawable.flower_dahila,
            R.drawable.flower_lotus,
            R.drawable.flower_peony,
            R.drawable.flower_daisy,
            R.drawable.flower_sunflower
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_emotion_note);

        type   = getIntent().getStringExtra("type");
        level  = getIntent().getIntExtra("level", 4);
        flower = getIntent().getStringExtra("flower");

        if (type == null)   type   = EmotionEntry.TYPE_EMOTION;
        if (flower == null) flower = "lotus";

        repo = new EmotionRepository();

        noteInput      = findViewById(R.id.noteInput);
        noteFlowerImg  = findViewById(R.id.noteFlowerImg);
        noteLevelLabel = findViewById(R.id.noteLevelLabel);
        noteTypeLabel  = findViewById(R.id.noteTypeLabel);
        saveBtn        = findViewById(R.id.saveBtn);
        skipBtn        = findViewById(R.id.skipBtn);

        noteFlowerImg.setImageResource(flowerDrawables[level - 1]);
        noteLevelLabel.setText(EmotionEntry.labelFromLevel(level));
        noteTypeLabel.setText(type);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() { finish(); }
        });

        findViewById(R.id.backBtn).setOnClickListener(v -> finish());

        skipBtn.setOnClickListener(v -> {
            if (navigating) return;
            navigating = true;
            hideKeyboard();
            saveInBackground("");
            goToEmotionScreen();
        });

        saveBtn.setOnClickListener(v -> {
            if (navigating) return;
            navigating = true;
            hideKeyboard();
            String note = noteInput.getText().toString().trim();
            saveInBackground(note);
            goToEmotionScreen();
        });
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager)
                getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null && noteInput != null) {
            imm.hideSoftInputFromWindow(noteInput.getWindowToken(), 0);
        }
    }

    private void saveInBackground(String note) {
        EmotionEntry entry = new EmotionEntry(
                repo.getUserId(),
                type,
                level,
                flower,
                note,
                new Timestamp(new Date()),
                EmotionRepository.todayKey()
        );

        repo.save(entry, new EmotionRepository.OnSaveListener() {
            @Override public void onSuccess() {}
            @Override public void onError(Exception e) {}
        });
    }

    private void goToEmotionScreen() {
        Toast.makeText(this, "logged 🌸", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, EmotionActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
        finish();
    }
}