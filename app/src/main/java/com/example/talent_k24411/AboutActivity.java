package com.example.talent_k24411;

import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_about);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        MaterialButton btnBackToBmi = findViewById(R.id.btnBackToBmi);
        btnBackToBmi.setOnClickListener(v -> finish());

        playEntranceAnimations();
    }

    private void playEntranceAnimations() {
        View cardAvatar = findViewById(R.id.cardAvatar);
        View cardAboutInfo = findViewById(R.id.cardAboutInfo);

        cardAvatar.setScaleX(0.8f);
        cardAvatar.setScaleY(0.8f);
        cardAvatar.setAlpha(0f);
        cardAvatar.animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .setDuration(450)
                .setInterpolator(new OvershootInterpolator(1.2f))
                .start();

        cardAboutInfo.setAlpha(0f);
        cardAboutInfo.setTranslationY(40f);
        cardAboutInfo.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(120)
                .setDuration(450)
                .setInterpolator(new DecelerateInterpolator(1.5f))
                .start();
    }
}
