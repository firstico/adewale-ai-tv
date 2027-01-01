package com.adewale.aitv;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    LinearLayout root;
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(60, 40, 60, 60);
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{Color.rgb(2,10,35), Color.rgb(5,35,90), Color.rgb(0,0,0)});
        root.setBackground(bg);
        scroll.addView(root);
        setContentView(scroll);

        TextView title = text("ADEWALE AI", 54, Color.rgb(212,175,55));
        root.addView(title);
        String time = new SimpleDateFormat("EEE, d MMM  h:mm a", Locale.ENGLISH).format(new Date());
        root.addView(text("Home OS  •  " + time, 22, Color.WHITE));

        row("Movies & TV", new String[][]{
            {"YouTube","com.google.android.youtube.tv"},
            {"Netflix","com.netflix.ninja"},
            {"Prime Video","com.amazon.amazonvideo.livingroom"},
            {"Showmax","com.showmax.app"}});
        row("Music & Church", new String[][]{
            {"YouTube Music","com.google.android.youtube.tvmusic"},
            {"TED","com.ted.android.tv"},
            {"Spotify","com.spotify.tv.android"}});
        row("Tools", new String[][]{
            {"Telegram","org.thunderdog.challegram"},
            {"Play Store","com.android.vending"},
            {"Downloader","com.esaba.downloader"},
            {"Settings","SETTINGS"}});
    }
    TextView text(String s, int size, int color) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        t.setPadding(0,10,0,10); return t;
    }
    void row(String name, String[][] apps) {
        root.addView(text(name, 28, Color.WHITE));
        HorizontalScrollView hs = new HorizontalScrollView(this);
        LinearLayout line = new LinearLayout(this); line.setOrientation(LinearLayout.HORIZONTAL);
        for (String[] app : apps) line.addView(card(app[0], app[1]));
        hs.addView(line); root.addView(hs);
    }
    Button card(String name, String pkg) {
        Button btn = new Button(this); btn.setText(name); btn.setTextSize(20);
        btn.setTextColor(Color.WHITE); btn.setAllCaps(false);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(320, 180);
        p.setMargins(0,10,20,25); btn.setLayoutParams(p);
        btn.setBackground(cardBg(false));
        btn.setOnFocusChangeListener((v, f) -> { v.setBackground(cardBg(f)); v.setScaleX(f?1.06f:1f); v.setScaleY(f?1.06f:1f); });
        btn.setOnClickListener(v -> launch(pkg, name));
        return btn;
    }
    GradientDrawable cardBg(boolean focused) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(focused ? Color.rgb(212,175,55) : Color.rgb(18,45,95));
        d.setCornerRadius(24); d.setStroke(focused?5:2, Color.WHITE); return d;
    }
    void launch(String pkg, String name) {
        try {
            if (pkg.equals("SETTINGS")) { startActivity(new Intent(Settings.ACTION_SETTINGS)); return; }
            Intent i = getPackageManager().getLaunchIntentForPackage(pkg);
            if (i == null && pkg.contains("youtube")) i = getPackageManager().getLaunchIntentForPackage("com.google.android.youtube");
            if (i != null) startActivity(i);
            else Toast.makeText(this, name + " not installed", Toast.LENGTH_LONG).show();
        } catch (Exception e) { Toast.makeText(this, "Cannot open " + name, Toast.LENGTH_LONG).show(); }
    }
}
