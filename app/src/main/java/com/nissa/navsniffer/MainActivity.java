package com.nissa.navsniffer;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity implements LocalBus.Listener {

    private TextView tvLog;
    private ScrollView scroll;
    private final Handler ui = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvLog = findViewById(R.id.tv_log);
        scroll = findViewById(R.id.scroll);

        Button btnOpen = findViewById(R.id.btn_open_amap);
        Button btnScan = findViewById(R.id.btn_scan);
        Button btnClear = findViewById(R.id.btn_clear);

        btnOpen.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                try {
                    Intent i = getPackageManager().getLaunchIntentForPackage("com.autonavi.amapauto");
                    if (i == null) i = getPackageManager().getLaunchIntentForPackage("com.autonavi.minimap");
                    if (i == null) i = getPackageManager().getLaunchIntentForPackage("com.autonavi.amap");
                    if (i != null) {
                        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(i);
                    } else {
                        appendUi("未找到高德包名，请手动打开高德\n");
                    }
                } catch (Exception e) {
                    appendUi("打开高德失败: " + e + "\n");
                }
            }
        });

        btnScan.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String result = ScanUtil.scan(MainActivity.this);
                tvLog.setText(result);
            }
        });

        btnClear.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                LogStore.clear(MainActivity.this);
                tvLog.setText("");
            }
        });

        LocalBus.subscribe(this);
        tvLog.setText(LogStore.readAll(this));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        LocalBus.unsubscribe(this);
    }

    @Override
    public void onLog(final String s) {
        ui.post(new Runnable() {
            @Override public void run() {
                appendUi(s);
            }
        });
    }

    private void appendUi(String s) {
        tvLog.append(s);
        scroll.post(new Runnable() {
            @Override public void run() {
                scroll.fullScroll(ScrollView.FOCUS_DOWN);
            }
        });
    }
}
