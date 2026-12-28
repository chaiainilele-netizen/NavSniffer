package com.nissa.navsniffer;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

public class NavReceiver extends BroadcastReceiver {

    public static final String TAG = "NavSniffer";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) return;

        String action = intent.getAction();
        Bundle b = intent.getExtras();

        StringBuilder sb = new StringBuilder();
        sb.append("==== ").append(System.currentTimeMillis()).append(" ====\n");
        sb.append("ACTION: ").append(action).append("\n");

        if (b != null) {
            for (String key : b.keySet()) {
                Object v = b.get(key);
                sb.append("  ").append(key).append(" = ").append(String.valueOf(v)).append("\n");
            }
        } else {
            sb.append("  (no extras)\n");
        }

        String line = sb.toString();
        Log.d(TAG, line);
        LogStore.append(context, line);
        LocalBus.publish(line);
    }
}
