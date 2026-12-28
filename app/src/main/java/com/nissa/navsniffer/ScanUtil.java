package com.nissa.navsniffer;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;

import java.io.File;
import java.io.FileOutputStream;
import java.util.List;

public class ScanUtil {

    public static String scan(Context ctx) {
        StringBuilder sb = new StringBuilder();
        sb.append("==== NISSA SCAN ====\n");
        sb.append("TIME: ").append(System.currentTimeMillis()).append("\n\n");

        PackageManager pm = ctx.getPackageManager();

        sb.append("---- PACKAGES ----\n");
        List<PackageInfo> packs = pm.getInstalledPackages(0);
        for (PackageInfo pi : packs) {
            String pkg = pi.packageName;
            ApplicationInfo ai = pi.applicationInfo;
            String name = "";
            try { name = String.valueOf(pm.getApplicationLabel(ai)); } catch (Exception ignored) {}
            sb.append(pkg).append(" | ").append(name).append("\n");
        }

        sb.append("\n---- RUNNING SERVICES ----\n");
        try {
            ActivityManager am = (ActivityManager) ctx.getSystemService(Context.ACTIVITY_SERVICE);
            List<ActivityManager.RunningServiceInfo> rs = am.getRunningServices(200);
            for (ActivityManager.RunningServiceInfo r : rs) {
                sb.append(r.service.getPackageName()).append(" / ")
                  .append(r.service.getClassName()).append("\n");
            }
        } catch (Exception e) {
            sb.append("getRunningServices error: ").append(e).append("\n");
        }

        sb.append("\n---- KEYWORD MATCH ----\n");
        String[] keys = {"car","can","mcu","air","climate","ac","bluetooth","bt","music","radio","vehicle","navi","autonavi"};
        for (PackageInfo pi : packs) {
            String low = pi.packageName.toLowerCase();
            for (String k : keys) {
                if (low.contains(k)) {
                    sb.append("MATCH PKG: ").append(pi.packageName).append("\n");
                    break;
                }
            }
        }

        sb.append("\n---- HOME CANDIDATES ----\n");
        try {
            Intent home = new Intent(Intent.ACTION_MAIN);
            home.addCategory(Intent.CATEGORY_HOME);
            List<ResolveInfo> homes = pm.queryIntentActivities(home, 0);
            for (ResolveInfo ri : homes) {
                sb.append(ri.activityInfo.packageName).append(" / ")
                  .append(ri.activityInfo.name).append("\n");
            }
        } catch (Exception ignored) {}

        try {
            File f = new File(android.os.Environment.getExternalStorageDirectory(), "nissa_scan.txt");
            FileOutputStream fos = new FileOutputStream(f);
            fos.write(sb.toString().getBytes("UTF-8"));
            fos.close();
            sb.append("\nSaved: ").append(f.getAbsolutePath()).append("\n");
        } catch (Exception e) {
            sb.append("Save error: ").append(e).append("\n");
        }

        return sb.toString();
    }
}
