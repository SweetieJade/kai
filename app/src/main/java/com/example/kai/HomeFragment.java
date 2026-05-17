package com.example.kai;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class HomeFragment extends Fragment {

    private TextView sliderText, headerTagline;
    private Handler  handler  = new Handler();
    private int      index    = 0;

    private final String[] messages = {
            "You are doing amazing 🌷",
            "Small steps still count ✨",
            "Take care of yourself 💌",
            "Rest is productive too 🌙"
    };

    private final Runnable runnable = new Runnable() {
        @Override public void run() {
            if (sliderText != null) {
                sliderText.setText(messages[index]);
                index = (index + 1) % messages.length;
                handler.postDelayed(this, 3000);
            }
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sliderText    = view.findViewById(R.id.sliderText);
        headerTagline = view.findViewById(R.id.headerTagline);

        // Nickname
        String nickname = requireActivity()
                .getSharedPreferences("kai_prefs", requireContext().MODE_PRIVATE)
                .getString("nickname", null);
        if (nickname != null && !nickname.isEmpty()) {
            headerTagline.setText("hi, " + nickname + " 🌿");
        }

        handler.post(runnable);

        view.findViewById(R.id.todoCard).setOnClickListener(v ->
                startActivity(new Intent(getActivity(), TodoActivity.class)));
        view.findViewById(R.id.emotionCard).setOnClickListener(v ->
                startActivity(new Intent(getActivity(), EmotionActivity.class)));
        view.findViewById(R.id.sleepCard).setOnClickListener(v -> { });
        view.findViewById(R.id.journalCard).setOnClickListener(v ->
                startActivity(new Intent(getActivity(), JournalActivity.class)));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        handler.removeCallbacks(runnable);
        sliderText = null;
    }
}