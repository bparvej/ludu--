package com.ludubhai.game.ui;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.ludubhai.game.R;
import com.ludubhai.game.ads.AdManager;
import com.ludubhai.game.util.LanguageHelper;

@SuppressLint("CustomSplashScreen")
public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        LanguageHelper.applyLanguage(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        AdManager.getInstance().initialize(this);
        AdManager.getInstance().preloadRewardedAd(this, null);

        setupFooterCredits();

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            startActivity(new Intent(SplashActivity.this, HomeActivity.class));
            finish();
        }, 2000);
    }

    private void setupFooterCredits() {
        TextView tvFooter = findViewById(R.id.tv_footer_credits);
        if (tvFooter != null) {
            tvFooter.setOnClickListener(v -> {
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.developer_url)));
                    startActivity(intent);
                } catch (Exception ignored) {}
            });
        }
    }
}
