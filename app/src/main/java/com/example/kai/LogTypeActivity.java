package com.example.kai;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class LogTypeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_log_type);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() { finish(); }
        });

        // Show current time on emotion card
        String time = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());
        TextView timeTv = findViewById(R.id.emotionTimeTv);
        timeTv.setText("now · " + time);

        findViewById(R.id.backBtn).setOnClickListener(v -> finish());

        // Emotion selected
        findViewById(R.id.emotionTypeCard).setOnClickListener(v -> {
            Intent intent = new Intent(this, FlowerSelectActivity.class);
            intent.putExtra("type", EmotionEntry.TYPE_EMOTION);
            startActivity(intent);
        });

        // Mood selected
        findViewById(R.id.moodTypeCard).setOnClickListener(v -> {
            Intent intent = new Intent(this, FlowerSelectActivity.class);
            intent.putExtra("type", EmotionEntry.TYPE_MOOD);
            startActivity(intent);
        });
    }
}