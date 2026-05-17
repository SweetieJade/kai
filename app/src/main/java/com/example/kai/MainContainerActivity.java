package com.example.kai;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainContainerActivity extends AppCompatActivity {

    private LinearLayout navHome, navHistory, navAccount;
    private TextView     navHomeLabel, navHistoryLabel, navAccountLabel;

    private static final int TAB_HOME    = 0;
    private static final int TAB_HISTORY = 1;
    private static final int TAB_ACCOUNT = 2;

    private int currentTab = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main_container);

        navHome    = findViewById(R.id.navHome);
        navHistory = findViewById(R.id.navHistory);
        navAccount = findViewById(R.id.navAccount);

        navHomeLabel    = findViewById(R.id.navHomeLabel);
        navHistoryLabel = findViewById(R.id.navHistoryLabel);
        navAccountLabel = findViewById(R.id.navAccountLabel);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() {
                if (currentTab != TAB_HOME) switchTab(TAB_HOME);
                else moveTaskToBack(true);
            }
        });

        navHome.setOnClickListener(v    -> switchTab(TAB_HOME));
        navHistory.setOnClickListener(v -> switchTab(TAB_HISTORY));
        navAccount.setOnClickListener(v -> switchTab(TAB_ACCOUNT));

        switchTab(TAB_HOME);
    }

    private void switchTab(int tab) {
        if (tab == currentTab) return;
        currentTab = tab;

        Fragment fragment;
        switch (tab) {
            case TAB_HISTORY: fragment = new HistoryFragment(); break;
            case TAB_ACCOUNT: fragment = new AccountFragment(); break;
            default:          fragment = new HomeFragment();    break;
        }

        getSupportFragmentManager().beginTransaction()
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.fragmentContainer, fragment)
                .commit();

        updateNavHighlight(tab);
    }

    private void updateNavHighlight(int activeTab) {
        navHomeLabel.setTextColor(Color.parseColor("#C09090"));
        navHistoryLabel.setTextColor(Color.parseColor("#C09090"));
        navAccountLabel.setTextColor(Color.parseColor("#C09090"));

        switch (activeTab) {
            case TAB_HOME:    navHomeLabel.setTextColor(Color.parseColor("#FFB3B3"));    break;
            case TAB_HISTORY: navHistoryLabel.setTextColor(Color.parseColor("#FFB3B3")); break;
            case TAB_ACCOUNT: navAccountLabel.setTextColor(Color.parseColor("#FFB3B3")); break;
        }
    }
}