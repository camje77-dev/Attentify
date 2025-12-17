package com.cameronesposito.attentify.services;

import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.accessibility.AccessibilityEvent;

import com.cameronesposito.attentify.ui.BlockedAppActivity;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AppBlockerService extends AccessibilityService {


    public static final String PREFS_NAME = "attentify_blocker_prefs";
    public static final String KEY_ACTIVE = "active";
    public static final String KEY_END_TIME = "end_time";
    public static final String KEY_PACKAGES = "packages";

    private boolean active = false;
    private long endTimeMillis = 0L;
    private final Set<String> blockedPackages = new HashSet<>();

    @Override
    public void onCreate() {
        super.onCreate();
        loadState();
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {

        if (event.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            return;
        }


        loadState();

        if (!active) {
            return;
        }


        long now = System.currentTimeMillis();
        if (endTimeMillis > 0 && now > endTimeMillis) {
            clearSession(this);
            return;
        }

        CharSequence pkgCs = event.getPackageName();
        if (pkgCs == null) {
            return;
        }
        String pkg = pkgCs.toString();


        if (pkg.equals(getPackageName())) {
            return;
        }


        if (blockedPackages.contains(pkg)) {
            Intent i = new Intent(this, BlockedAppActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            i.putExtra(BlockedAppActivity.EXTRA_BLOCKED_PACKAGE, pkg);
            startActivity(i);
        }
    }

    @Override
    public void onInterrupt() {

    }
    private void loadState() {
        SharedPreferences prefs =
                getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        active = prefs.getBoolean(KEY_ACTIVE, false);
        endTimeMillis = prefs.getLong(KEY_END_TIME, 0L);

        blockedPackages.clear();
        Set<String> stored =
                prefs.getStringSet(KEY_PACKAGES, null);
        if (stored != null) {
            blockedPackages.addAll(stored);
        }
    }

    public static void startBlockingSession(Context ctx,
                                            long endTimeMillis,
                                            List<String> packages) {
        SharedPreferences prefs =
                ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        Set<String> set = new HashSet<>(packages);

        prefs.edit()
                .putBoolean(KEY_ACTIVE, true)
                .putLong(KEY_END_TIME, endTimeMillis)
                .putStringSet(KEY_PACKAGES, set)
                .apply();
    }
    public static void clearSession(Context ctx) {
        SharedPreferences prefs =
                ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        prefs.edit()
                .putBoolean(KEY_ACTIVE, false)
                .putLong(KEY_END_TIME, 0L)
                .putStringSet(KEY_PACKAGES, new HashSet<String>())
                .apply();
    }
}