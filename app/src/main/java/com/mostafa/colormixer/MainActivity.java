package com.mostafa.colormixer;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends Activity {
    final boolean ar = Locale.getDefault().getLanguage().equals("ar");
    final SeekBar[] bars = new SeekBar[3];
    final TextView[] vals = new TextView[3];
    View swatch;
    TextView info;
    final Random rnd = new Random();

    String t(String en, String a) { return ar ? a : en; }
    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle(t("Colour Mixer", "خلاط الألوان"));
        ScrollView sv = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(16));
        sv.addView(root);
        swatch = new View(this);
        root.addView(swatch, new LinearLayout.LayoutParams(-1, dp(160)));
        info = new TextView(this);
        info.setTextSize(18);
        info.setGravity(Gravity.CENTER);
        info.setTextIsSelectable(true);
        info.setPadding(0, dp(12), 0, dp(12));
        root.addView(info, new LinearLayout.LayoutParams(-1, -2));
        String[] names = {t("Red", "أحمر"), t("Green", "أخضر"), t("Blue", "أزرق")};
        SeekBar.OnSeekBarChangeListener l = new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean u) { update(); }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        };
        for (int i = 0; i < 3; i++) {
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            TextView n = new TextView(this);
            n.setText(names[i]);
            row.addView(n, new LinearLayout.LayoutParams(dp(70), -2));
            bars[i] = new SeekBar(this);
            bars[i].setMax(255);
            bars[i].setProgress(i == 0 ? 200 : (i == 1 ? 80 : 60));
            bars[i].setOnSeekBarChangeListener(l);
            row.addView(bars[i], new LinearLayout.LayoutParams(0, -2, 1));
            vals[i] = new TextView(this);
            vals[i].setGravity(Gravity.END);
            row.addView(vals[i], new LinearLayout.LayoutParams(dp(44), -2));
            root.addView(row, new LinearLayout.LayoutParams(-1, -2));
        }
        LinearLayout bar = new LinearLayout(this);
        Button rndBtn = new Button(this);
        rndBtn.setText(t("Random", "عشوائي"));
        rndBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { for (int i = 0; i < 3; i++) bars[i].setProgress(rnd.nextInt(256)); }
        });
        bar.addView(rndBtn, new LinearLayout.LayoutParams(0, -2, 1));
        Button cp = new Button(this);
        cp.setText(t("Copy HEX", "انسخ HEX"));
        cp.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                cm.setPrimaryClip(ClipData.newPlainText("hex", hex()));
                Toast.makeText(MainActivity.this, t("Copied ", "اتنسخ ") + hex(), Toast.LENGTH_SHORT).show();
            }
        });
        bar.addView(cp, new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(bar, new LinearLayout.LayoutParams(-1, -2));
        setContentView(sv);
        update();
    }

    int rgb() { return Color.rgb(bars[0].getProgress(), bars[1].getProgress(), bars[2].getProgress()); }

    String hex() {
        return String.format(Locale.US, "#%02X%02X%02X", bars[0].getProgress(), bars[1].getProgress(), bars[2].getProgress());
    }

    void update() {
        int c = rgb();
        swatch.setBackgroundColor(c);
        for (int i = 0; i < 3; i++) vals[i].setText(String.valueOf(bars[i].getProgress()));
        float[] hsv = new float[3];
        Color.colorToHSV(c, hsv);
        info.setText(hex() + "\nRGB(" + bars[0].getProgress() + ", " + bars[1].getProgress() + ", " + bars[2].getProgress() + ")\n"
            + String.format(Locale.US, "HSV(%d, %d%%, %d%%)", Math.round(hsv[0]), Math.round(hsv[1] * 100), Math.round(hsv[2] * 100)));
    }
}
