package com.example.syneralite;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 900L;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private final Runnable openNextScreen = () -> {
        long savedUserId = AppSession.getUserId(this);
        Intent intent = savedUserId > 0
                ? new Intent(this, MainActivity.class).putExtra(AppConstants.EXTRA_USER_ID, savedUserId)
                : new Intent(this, LoginActivity.class);
        startActivity(intent);
        finish();
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        handler.postDelayed(openNextScreen, SPLASH_DELAY_MS);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(openNextScreen);
        super.onDestroy();
    }
}
