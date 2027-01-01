package com.adewale.aitv;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.speech.RecognizerIntent;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    Handler handler = new Handler();
    FrameLayout root;
    LinearLayout screensaver;
    TextView clock, saverClock;
    Runnable saverRunnable = new Runnable() {
        public void run() { screensaver.setVisibility(View.VISIBLE); }
    };
    Runnable clockRunnable = new Runnable() {
        public void run() {
            String t = new SimpleDateFormat("hh:mm a", Locale.US).format(new Date());
            String d = new SimpleDateFormat("EEEE, dd MMM yyyy", Locale.US).format(new Date());
            clock.setText(t + "   " + d);
            saverClock.setText(t + "\n" + d + "\n\nADEWALE AI");
            handler.postDelayed(this, 1000);
        }
    };

    GradientDrawable bg(int c1, int c2, int radius) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{c1, c2});
        g.setCornerRadius(radius);
        return g;
    }

    void resetSaver() {
        screensaver.setVisibility(View.GONE);
        handler.removeCallbacks(saverRunnable);
        handler.postDelayed(saverRunnable, 120000);
    }

    void startVoice() {
        try {
            Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            i.putExtra(RecognizerIntent.EXTRA_PROMPT, "Say: Open YouTube");
            startActivityForResult(i, 100);
        } catch (Exception e) {
            Toast.makeText(this, "Voice not available on this TV", Toast.LENGTH_LONG).show();
        }
    }

    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == 100 && res == RESULT_OK && data != null) {
            ArrayList<String> list = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (list != null && list.size() > 0) handleVoice(list.get(0).toLowerCase(Locale.US));
        }
    }

    void handleVoice(String s) {
        Toast.makeText(this, "Heard: " + s, Toast.LENGTH_LONG).show();
        if (s.contains("search youtube for")) {
            String q = s.replace("search youtube for", "").trim();
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/results?search_query=" + Uri.encode(q))));
        } else if (s.contains("youtube music")) {
            launch("YouTube Music", new String[]{"com.google.android.apps.youtube.music"});
        } else if (s.contains("youtube") || s.contains("church")) {
            launch("YouTube", new String[]{"com.google.android.youtube.tv", "com.google.android.youtube"});
        } else if (s.contains("netflix")) {
            launch("Netflix", new String[]{"com.netflix.ninja", "com.netflix.mediaclient"});
        } else if (s.contains("showmax")) {
            launch("Showmax", new String[]{"com.showmax.app", "com.showmax.android"});
        } else if (s.contains("prime")) {
            launch("Prime Video", new String[]{"com.amazon.amazonvideo.livingroom", "com.amazon.avod.thirdpartyclient"});
        } else if (s.contains("disney")) {
            launch("Disney+", new String[]{"com.disney.disneyplus"});
        } else if (s.contains("spotify") || s.contains("music")) {
            launch("Spotify", new String[]{"com.spotify.tv.android", "com.spotify.music"});
        } else if (s.contains("browser") || s.contains("chrome") || s.contains("google")) {
            launch("Browser", new String[]{"com.android.chrome"});
        } else if (s.contains("settings")) {
            launch("Settings", new String[]{});
        } else if (s.contains("play store")) {
            launch("Play Store", new String[]{"com.android.vending"});
        } else if (s.contains("files")) {
            launch("Files", new String[]{"com.google.android.apps.nbu.files", "com.android.documentsui"});
        } else if (s.contains("screensaver") || s.contains("sleep")) {
            screensaver.setVisibility(View.VISIBLE);
        } else {
            Toast.makeText(this, "Try: Open YouTube", Toast.LENGTH_LONG).show();
        }
    }

    public boolean dispatchKeyEvent(KeyEvent e) {
        if (e.getAction() == KeyEvent.ACTION_DOWN &&
            (e.getKeyCode() == KeyEvent.KEYCODE_SEARCH || e.getKeyCode() == KeyEvent.KEYCODE_VOICE_ASSIST)) {
            resetSaver();
            startVoice();
            return true;
        }
        if (screensaver.getVisibility() == View.VISIBLE && e.getAction() == KeyEvent.ACTION_DOWN) {
            resetSaver();
            return true;
        }
        resetSaver();
        return super.dispatchKeyEvent(e);
    }

    void launch(final String name, final String[] pkgs) {
        for (String p : pkgs) {
            Intent i = getPackageManager().getLaunchIntentForPackage(p);
            if (i != null) { startActivity(i); return; }
        }
        if (name.equals("Browser")) {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com")));
            return;
        }
        if (name.equals("Settings")) {
            startActivity(new Intent(Settings.ACTION_SETTINGS));
            return;
        }
        Toast.makeText(this, name + " is not installed", Toast.LENGTH_LONG).show();
    }

    Button card(String icon, final String name, final String[] pkgs) {
        final Button b = new Button(this);
        b.setText(icon + "\n" + name);
        b.setTextSize(18);
        b.setTextColor(Color.WHITE);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setAllCaps(false);
        b.setBackground(bg(Color.parseColor("#1B2A4A"), Color.parseColor("#0D1526"), 28));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(260, 170);
        lp.setMargins(12, 12, 12, 12);
        b.setLayoutParams(lp);
        b.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (name.equals("Voice")) startVoice();
                else launch(name, pkgs);
            }
        });
        b.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            public void onFocusChange(View v, boolean f) {
                if (f) {
                    b.setBackground(bg(Color.parseColor("#FFB300"), Color.parseColor("#FF6F00"), 28));
                    b.setTextColor(Color.BLACK);
                    b.setScaleX(1.08f); b.setScaleY(1.08f);
                } else {
                    b.setBackground(bg(Color.parseColor("#1B2A4A"), Color.parseColor("#0D1526"), 28));
                    b.setTextColor(Color.WHITE);
                    b.setScaleX(1f); b.setScaleY(1f);
                }
            }
        });
        return b;
    }

    void row(LinearLayout parent, String title, Button[] cards) {
        TextView t = new TextView(this);
        t.setText(title);
        t.setTextSize(24);
        t.setTextColor(Color.parseColor("#FFC107"));
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(24, 24, 0, 4);
        parent.addView(t);
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        for (Button b : cards) r.addView(b);
        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        hs.addView(r);
        parent.addView(hs);
    }

    protected void onCreate(Bundle s) {
        super.onCreate(s);
        root = new FrameLayout(this);
        root.setBackground(bg(Color.parseColor("#07142E"), Color.parseColor("#3B1D5A"), 0));
        ScrollView scroll = new ScrollView(this);
        LinearLayout main = new LinearLayout(this);
        main.setOrientation(LinearLayout.VERTICAL);
        main.setPadding(36, 30, 36, 40);
        TextView title = new TextView(this);
        title.setText("ADEWALE AI  Home OS");
        title.setTextSize(38);
        title.setTextColor(Color.WHITE);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        main.addView(title);
        clock = new TextView(this);
        clock.setTextSize(20);
        clock.setTextColor(Color.parseColor("#B0BEC5"));
        main.addView(clock);
        row(main, "🎤 Voice Control", new Button[]{
            card("🎤", "Voice", new String[]{}),
            card("▶️", "YouTube", new String[]{"com.google.android.youtube.tv", "com.google.android.youtube"})
        });
        row(main, "🎬 Movies & TV", new Button[]{
            card("▶️", "YouTube", new String[]{"com.google.android.youtube.tv", "com.google.android.youtube"}),
            card("🎥", "Netflix", new String[]{"com.netflix.ninja", "com.netflix.mediaclient"}),
            card("🍿", "Showmax", new String[]{"com.showmax.app", "com.showmax.android"}),
            card("📺", "Prime Video", new String[]{"com.amazon.amazonvideo.livingroom", "com.amazon.avod.thirdpartyclient"}),
            card("✨", "Disney+", new String[]{"com.disney.disneyplus"})
        });
        row(main, "🎵 Music & Church", new Button[]{
            card("🎧", "Spotify", new String[]{"com.spotify.tv.android", "com.spotify.music"}),
            card("▶️", "YouTube Music", new String[]{"com.google.android.apps.youtube.music"}),
            card("⛪", "Church", new String[]{"com.google.android.youtube.tv", "com.google.android.youtube"})
        });
        row(main, "🛠 Tools", new Button[]{
            card("🌐", "Browser", new String[]{"com.android.chrome"}),
            card("⚙️", "Settings", new String[]{}),
            card("🛍", "Play Store", new String[]{"com.android.vending"}),
            card("📁", "Files", new String[]{"com.google.android.apps.nbu.files", "com.android.documentsui"})
        });
        scroll.addView(main);
        root.addView(scroll);
        screensaver = new LinearLayout(this);
        screensaver.setOrientation(LinearLayout.VERTICAL);
        screensaver.setGravity(Gravity.CENTER);
        screensaver.setBackground(bg(Color.parseColor("#020617"), Color.parseColor("#7C2D12"), 0));
        screensaver.setVisibility(View.GONE);
        saverClock = new TextView(this);
        saverClock.setTextSize(54);
        saverClock.setTextColor(Color.WHITE);
        saverClock.setGravity(Gravity.CENTER);
        saverClock.setTypeface(Typeface.DEFAULT_BOLD);
        screensaver.addView(saverClock);
        root.addView(screensaver);
        setContentView(root);
        handler.post(clockRunnable);
        resetSaver();
    }
}
