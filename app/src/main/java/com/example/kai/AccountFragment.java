package com.example.kai;


import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class AccountFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_fragment_account, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        SharedPreferences prefs = requireActivity()
                .getSharedPreferences("kai_prefs", Context.MODE_PRIVATE);

        TextView nameView  = view.findViewById(R.id.accountName);
        TextView emailView = view.findViewById(R.id.accountEmail);
        String nickname = prefs.getString("nickname", null);
        nameView.setText(nickname != null && !nickname.isEmpty() ? nickname : "you");
        emailView.setText(user != null ? user.getEmail() : "");

        view.findViewById(R.id.editNicknameBtn).setOnClickListener(v ->
                showNicknameDialog(nameView, prefs));

        view.findViewById(R.id.featureTodo).setOnClickListener(v ->
                startActivity(new Intent(getActivity(), TodoActivity.class)));
        view.findViewById(R.id.featureEmotion).setOnClickListener(v ->
                startActivity(new Intent(getActivity(), EmotionActivity.class)));
        view.findViewById(R.id.featureSleep).setOnClickListener(v -> { });
        view.findViewById(R.id.featureJournal).setOnClickListener(v ->
                startActivity(new Intent(getActivity(), JournalActivity.class)));

        view.findViewById(R.id.settingLanguage).setOnClickListener(v ->
                showLanguageDialog(prefs));
        view.findViewById(R.id.settingPin).setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), PinLockActivity.class);
            intent.putExtra("mode", "change");            startActivity(intent);
        });
        view.findViewById(R.id.settingSwitchAccount).setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            intent.putExtra("switch_account", true);
            startActivity(intent);
            requireActivity().finish();
        });
        view.findViewById(R.id.settingLogout).setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(getActivity(), LoginActivity.class));
            requireActivity().finish();
        });
    }

    private void showNicknameDialog(TextView nameView, SharedPreferences prefs) {
        Dialog dialog = new Dialog(requireContext());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout root = new LinearLayout(requireContext());
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24), dp(24), dp(24), dp(20));
        root.setBackgroundColor(Color.parseColor("#FFF8F0"));
        TextView header = new TextView(requireContext());
        header.setText("your nickname 🌸");
        header.setTextSize(18);
        header.setTextColor(Color.parseColor("#3D2C2C"));
        header.setTypeface(android.graphics.Typeface.SERIF, android.graphics.Typeface.BOLD);
        header.setPadding(0, 0, 0, dp(16));
        root.addView(header);
        EditText input = new EditText(requireContext());
        input.setHint("enter a nickname");
        input.setTextColor(Color.parseColor("#3D2C2C"));
        input.setHintTextColor(Color.parseColor("#C09090"));
        input.setTextSize(15);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#F0CCCC")));
        input.setPadding(dp(4), dp(8), dp(4), dp(8));
        String current = prefs.getString("nickname", "");
        input.setText(current);
        input.setSelection(current.length());
        root.addView(input);
        View spacer = new View(requireContext());
        spacer.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(20)));
        root.addView(spacer);
        LinearLayout btnRow = new LinearLayout(requireContext());
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        TextView cancelBtn = new TextView(requireContext());
        cancelBtn.setText("cancel");
        cancelBtn.setTextSize(14);
        cancelBtn.setTextColor(Color.parseColor("#A08080"));
        cancelBtn.setPadding(dp(16), dp(10), dp(16), dp(10));
        cancelBtn.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        cancelBtn.setGravity(Gravity.CENTER);
        cancelBtn.setOnClickListener(v -> dialog.dismiss());
        btnRow.addView(cancelBtn);
        TextView saveBtn = new TextView(requireContext());
        saveBtn.setText("save 🌸");
        saveBtn.setTextSize(14);
        saveBtn.setTextColor(Color.parseColor("#3D2C2C"));
        saveBtn.setTypeface(android.graphics.Typeface.SERIF, android.graphics.Typeface.BOLD);
        saveBtn.setBackgroundColor(Color.parseColor("#FFD6D6"));
        saveBtn.setPadding(dp(16), dp(10), dp(16), dp(10));
        LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        saveLp.setMarginStart(dp(8));
        saveBtn.setLayoutParams(saveLp);
        saveBtn.setGravity(Gravity.CENTER);
        saveBtn.setOnClickListener(v -> {
            String nick = input.getText().toString().trim();
            prefs.edit().putString("nickname", nick).apply();
            nameView.setText(nick.isEmpty() ? "you" : nick);
            dialog.dismiss();
            Toast.makeText(getContext(), "nickname saved 🌸", Toast.LENGTH_SHORT).show();
        });
        btnRow.addView(saveBtn);
        root.addView(btnRow);
        dialog.setContentView(root);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
            window.setGravity(Gravity.BOTTOM);
            window.getAttributes().windowAnimations = android.R.style.Animation_InputMethod;
        }
        dialog.show();
    }

    private void showLanguageDialog(SharedPreferences prefs) {
        Dialog dialog = new Dialog(requireContext());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout root = new LinearLayout(requireContext());
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24), dp(24), dp(24), dp(24));
        root.setBackgroundColor(Color.parseColor("#FFF8F0"));
        TextView header = new TextView(requireContext());
        header.setText("language 🌐");
        header.setTextSize(18);
        header.setTextColor(Color.parseColor("#3D2C2C"));
        header.setTypeface(android.graphics.Typeface.SERIF, android.graphics.Typeface.BOLD);
        header.setPadding(0, 0, 0, dp(8));
        root.addView(header);
        TextView note = new TextView(requireContext());
        note.setText("restart app to apply language changes");
        note.setTextSize(12);
        note.setTextColor(Color.parseColor("#A08080"));
        note.setPadding(0, 0, 0, dp(20));
        root.addView(note);
        String[][] langs = {{"🇬🇧", "English", "en"}, {"🇷🇺", "Русский", "ru"}, {"🇨🇳", "中文", "zh"}};
        String currentLang = prefs.getString("language", "en");
        for (String[] lang : langs) {
            LinearLayout row = new LinearLayout(requireContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(12), dp(14), dp(12), dp(14));
            row.setClickable(true);
            row.setFocusable(true);
            TextView flag = new TextView(requireContext());
            flag.setText(lang[0]);
            flag.setTextSize(22);
            flag.setLayoutParams(new LinearLayout.LayoutParams(dp(36), LinearLayout.LayoutParams.WRAP_CONTENT));
            row.addView(flag);
            TextView name = new TextView(requireContext());
            name.setText(lang[1]);
            name.setTextSize(15);
            name.setTextColor(Color.parseColor("#3D2C2C"));
            name.setTypeface(android.graphics.Typeface.SERIF);
            LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            nlp.setMarginStart(dp(12));
            name.setLayoutParams(nlp);
            row.addView(name);
            // Checkmark if current
            if (lang[2].equals(currentLang)) {
                TextView check = new TextView(requireContext());
                check.setText("✓");
                check.setTextSize(16);
                check.setTextColor(Color.parseColor("#FFB3B3"));
                row.addView(check);
            }
            final String langCode = lang[2];
            row.setOnClickListener(v -> {
                prefs.edit().putString("language", langCode).apply();
                android.content.res.Configuration config = new android.content.res.Configuration();
                config.setLocale(new java.util.Locale(langCode));
                requireContext().getResources().updateConfiguration(config, requireContext().getResources().getDisplayMetrics());
                dialog.dismiss();
                Toast.makeText(getContext(), "language changed — restart to apply", Toast.LENGTH_LONG).show();
            });
            root.addView(row);
            View div = new View(requireContext());
            div.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(1)));
            div.setBackgroundColor(Color.parseColor("#F5EEEE"));
            root.addView(div);
        }
        dialog.setContentView(root);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
            window.setGravity(Gravity.BOTTOM);
            window.getAttributes().windowAnimations = android.R.style.Animation_InputMethod;
        }
        dialog.show();
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
}