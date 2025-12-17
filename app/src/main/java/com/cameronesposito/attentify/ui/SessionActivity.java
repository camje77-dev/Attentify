package com.cameronesposito.attentify.ui;

import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.cameronesposito.attentify.R;
import com.cameronesposito.attentify.services.UsagePermissionHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SessionActivity extends AppCompatActivity {

    public static final String EXTRA_BLOCKED_PACKAGES = "blocked_packages";
    public static final String EXTRA_PRESET_NAME = "preset_name";
    public static final String EXTRA_DURATION_MINUTES = "duration_minutes";

    private ArrayList<String> blockedPackages = new ArrayList<>();
    private long sessionEndTimeMillis;

    private TextView txtPresetName;
    private TextView txtTimer;
    private TextView txtStatus;
    private Button btnEndEarly;

    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_session);

        txtPresetName = findViewById(R.id.txtPresetName);
        txtTimer = findViewById(R.id.txtTimer);
        txtStatus = findViewById(R.id.txtStatus);
        btnEndEarly = findViewById(R.id.btnEndEarly);

        Intent intent = getIntent();
        String presetName = intent.getStringExtra(EXTRA_PRESET_NAME);
        if (presetName != null) {
            txtPresetName.setText(presetName);
        }

        ArrayList<String> fromIntent =
                intent.getStringArrayListExtra(EXTRA_BLOCKED_PACKAGES);
        if (fromIntent != null) {
            blockedPackages = fromIntent;
        }

        int durationMinutes = intent.getIntExtra(EXTRA_DURATION_MINUTES, 15);
        long durationMillis = durationMinutes * 60L * 1000L;
        sessionEndTimeMillis = System.currentTimeMillis() + durationMillis;

        btnEndEarly.setOnClickListener(v -> finishSession());


        if (!UsagePermissionHelper.hasUsageAccess(this)) {
            txtStatus.setText("Usage access is OFF. Turn it on in Settings so Attentify can block apps.");
            Toast.makeText(this,
                    "Turn on 'Usage access' for Attentify in Android Settings.",
                    Toast.LENGTH_LONG).show();
        } else {
            txtStatus.setText("Focus session running. Blocked apps will be stopped.");
        }

        handler.post(tickRunnable);
    }

    private final Runnable tickRunnable = new Runnable() {
        @Override
        public void run() {
            long now = System.currentTimeMillis();


            if (now >= sessionEndTimeMillis) {
                finishSession();
                return;
            }


            long remainingMs = sessionEndTimeMillis - now;
            int totalSeconds = (int) (remainingMs / 1000);
            int mins = totalSeconds / 60;
            int secs = totalSeconds % 60;
            txtTimer.setText(String.format(Locale.getDefault(), "%02d:%02d", mins, secs));


            if (UsagePermissionHelper.hasUsageAccess(SessionActivity.this)) {
                String foreground = getForegroundAppPackage();
                if (foreground != null
                        && !foreground.equals(getPackageName())
                        && blockedPackages.contains(foreground)) {


                    Intent i = new Intent(SessionActivity.this, BlockedAppActivity.class);
                    i.putExtra(BlockedAppActivity.EXTRA_BLOCKED_PACKAGE, foreground);
                    startActivity(i);
                }
            }


            handler.postDelayed(this, 1000);
        }
    };

    private String getForegroundAppPackage() {
        UsageStatsManager usm =
                (UsageStatsManager) getSystemService(Context.USAGE_STATS_SERVICE);
        if (usm == null) return null;

        long end = System.currentTimeMillis();
        long begin = end - 10_000;

        List<UsageStats> stats =
                usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, begin, end);
        if (stats == null || stats.isEmpty()) {
            return null;
        }

        UsageStats recent = null;
        for (UsageStats s : stats) {
            if (recent == null || s.getLastTimeUsed() > recent.getLastTimeUsed()) {
                recent = s;
            }
        }

        return (recent != null) ? recent.getPackageName() : null;
    }

    private void finishSession() {
        handler.removeCallbacks(tickRunnable);
        Toast.makeText(this, "Focus session ended", Toast.LENGTH_SHORT).show();
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(tickRunnable);
    }
}