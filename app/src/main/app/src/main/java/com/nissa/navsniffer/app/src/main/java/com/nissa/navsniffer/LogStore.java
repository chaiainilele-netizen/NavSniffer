package com.nissa.navsniffer;

import android.content.Context;
import android.os.Environment;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class LogStore {

    private static final String FILE = "nissa_nav_log.txt";

    public static void append(Context context, String text) {
        try {
            File f = new File(Environment.getExternalStorageDirectory(), FILE);
            FileOutputStream fos = new FileOutputStream(f, true);
            String time = new SimpleDateFormat("HH:mm:ss", Locale.CHINA).format(new Date());
            fos.write((time + " " + text).getBytes("UTF-8"));
            fos.close();
        } catch (Exception ignored) {}
    }

    public static String readAll(Context context) {
        try {
            File f = new File(Environment.getExternalStorageDirectory(), FILE);
            if (!f.exists()) return "";
            FileInputStream fis = new FileInputStream(f);
            byte[] buf = new byte[(int) f.length()];
            int len = fis.read(buf);
            fis.close();
            return new String(buf, 0, len, "UTF-8");
        } catch (Exception e) {
            return "";
        }
    }

    public static void clear(Context context) {
        try {
            File f = new File(Environment.getExternalStorageDirectory(), FILE);
            if (f.exists()) f.delete();
        } catch (Exception ignored) {}
    }
}
