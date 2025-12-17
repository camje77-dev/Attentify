package com.cameronesposito.attentify.services;

import android.app.AppOpsManager;
import android.content.Context;
import android.content.Intent;
import android.provider.Settings;

public class UsagePermissionHelper {

    public static boolean hasUsageAccess(Context ctx) {
        AppOpsManager appOps =
                (AppOpsManager) ctx.getSystemService(Context.APP_OPS_SERVICE);

        int mode = appOps.checkOpNoThrow(
                "android:get_usage_stats",
                android.os.Process.myUid(),
                ctx.getPackageName()
        );

        return mode == AppOpsManager.MODE_ALLOWED;
    }

    public static void openUsageAccessSettings(Context ctx) {
        Intent i = new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        ctx.startActivity(i);
    }
}