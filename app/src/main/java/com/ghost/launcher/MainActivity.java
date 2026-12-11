package com.ghost.launcher;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
import android.text.Editable;
import android.text.TextWatcher;
import java.util.*;

public class MainActivity extends Activity {

    private final String PIN = "1234";
    private final int BG = Color.rgb(10,13,18);
    private final int PANEL = Color.rgb(22,27,35);
    private final int GREEN = Color.rgb(183,243,107);
    private final int WHITE = Color.WHITE;
    private final int MUTED = Color.rgb(145,155,168);

    private FrameLayout root;
    private LinearLayout home;
    private GridLayout grid;
    private FrameLayout panic;
    private LinearLayout pinPanel;
    private TextView dots;
    private EditText search;
    private float downX;
    private boolean panicMode = false;
    private String entered = "";

    private final ArrayList<ResolveInfo> apps = new ArrayList<>();
    private final ArrayList<ResolveInfo> filtered = new ArrayList<>();
    private PackageManager pm;

    private int dp(float value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);

        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        getWindow().setSoftInputMode(
            WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN
        );

        pm = getPackageManager();
        buildInterface();
        loadApps();
    }

    private void buildInterface() {
        root = new FrameLayout(this);
        root.setBackgroundColor(BG);

        home = new LinearLayout(this);
        home.setOrientation(LinearLayout.VERTICAL);
        home.setPadding(dp(20), dp(18), dp(20), dp(8));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(LinearLayout.VERTICAL);
        brand.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));

        TextView title = text("G H O S T", 22, WHITE, true);
        TextView subtitle = text("YOUR SPACE. YOUR RULES.", 9, MUTED, true);

        brand.addView(title);
        brand.addView(subtitle);
        header.addView(brand);

        TextClock clock = new TextClock(this);
        clock.setFormat12Hour("h:mm");
        clock.setFormat24Hour("HH:mm");
        clock.setTextColor(GREEN);
        clock.setTextSize(25);
        clock.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        header.addView(clock);

        home.addView(header);

        TextClock date = new TextClock(this);
        date.setFormat12Hour("EEEE  •  MMMM d");
        date.setFormat24Hour("EEEE  •  MMMM d");
        date.setTextColor(MUTED);
        date.setTextSize(12);
        LinearLayout.LayoutParams dateParams =
            new LinearLayout.LayoutParams(-1, -2);
        dateParams.topMargin = dp(5);
        dateParams.bottomMargin = dp(22);
        home.addView(date, dateParams);

        search = new EditText(this);
        search.setSingleLine(true);
        search.setTextColor(WHITE);
        search.setHintTextColor(MUTED);
        search.setHint("Search your apps...");
        search.setTextSize(14);
        search.setPadding(dp(17), 0, dp(17), 0);
        search.setBackground(rounded(PANEL, 18));
        search.setImeOptions(EditorInfo.IME_ACTION_SEARCH);

        LinearLayout.LayoutParams searchParams =
            new LinearLayout.LayoutParams(-1, dp(52));
        searchParams.bottomMargin = dp(22);
        home.addView(search, searchParams);

        TextView section = text("APPLICATIONS", 11, MUTED, true);
        LinearLayout.LayoutParams sectionParams =
            new LinearLayout.LayoutParams(-1, -2);
        sectionParams.bottomMargin = dp(12);
        home.addView(section, sectionParams);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);
        scroll.setClipToPadding(false);

        grid = new GridLayout(this);
        grid.setColumnCount(4);
        grid.setUseDefaultMargins(false);

        scroll.addView(grid);
        home.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        TextView footer = text("GHOST  •  SWIPE LEFT FOR PANIC MODE",
            9, MUTED, true);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams footerParams =
            new LinearLayout.LayoutParams(-1, dp(34));
        home.addView(footer, footerParams);

        root.addView(home, new FrameLayout.LayoutParams(-1, -1));

        buildPanic();

        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            public void onTextChanged(CharSequence s, int st, int before, int count) {
                filterApps(s.toString());
            }
            public void afterTextChanged(Editable e) {}
        });

        setContentView(root);
    }

    private void buildPanic() {
        panic = new FrameLayout(this);
        panic.setBackgroundColor(BG);
        panic.setVisibility(View.GONE);

        LinearLayout center = new LinearLayout(this);
        center.setOrientation(LinearLayout.VERTICAL);
        center.setGravity(Gravity.CENTER);

        TextView ghost = text("G H O S T", 26, GREEN, true);
        ghost.setGravity(Gravity.CENTER);

        TextView message = text("SAFE MODE", 11, MUTED, true);
        message.setGravity(Gravity.CENTER);

        TextView hint = text("Swipe right to unlock", 12, MUTED, false);
        hint.setGravity(Gravity.CENTER);

        center.addView(ghost);
        center.addView(message);
        LinearLayout.LayoutParams hintParams =
            new LinearLayout.LayoutParams(-2, -2);
        hintParams.topMargin = dp(20);
        center.addView(hint, hintParams);

        panic.addView(center, new FrameLayout.LayoutParams(-1, -1));

        pinPanel = new LinearLayout(this);
        pinPanel.setOrientation(LinearLayout.VERTICAL);
        pinPanel.setGravity(Gravity.CENTER);
        pinPanel.setPadding(dp(25), dp(25), dp(25), dp(25));
        pinPanel.setBackgroundColor(BG);
        pinPanel.setVisibility(View.GONE);

        TextView pinTitle = text("ENTER YOUR PIN", 15, WHITE, true);
        pinTitle.setGravity(Gravity.CENTER);
        pinPanel.addView(pinTitle);

        dots = text("○  ○  ○  ○", 25, GREEN, true);
        dots.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams dotsParams =
            new LinearLayout.LayoutParams(-1, dp(75));
        pinPanel.addView(dots, dotsParams);

        GridLayout keypad = new GridLayout(this);
        keypad.setColumnCount(3);

        for (int i = 1; i <= 9; i++) addKey(keypad, String.valueOf(i));
        addKey(keypad, "C");
        addKey(keypad, "0");
        addKey(keypad, "←");

        pinPanel.addView(keypad);
        panic.addView(pinPanel, new FrameLayout.LayoutParams(-1, -1));

        root.addView(panic, new FrameLayout.LayoutParams(-1, -1));
    }

    private void addKey(GridLayout keypad, String value) {
        TextView key = text(value, 21, WHITE, true);
        key.setGravity(Gravity.CENTER);
        key.setBackground(rounded(PANEL, 18));

        GridLayout.LayoutParams lp = new GridLayout.LayoutParams(
            GridLayout.spec(GridLayout.UNDEFINED),
            GridLayout.spec(GridLayout.UNDEFINED, 1f)
        );
        lp.width = dp(76);
        lp.height = dp(58);
        lp.setMargins(dp(5), dp(5), dp(5), dp(5));

        keypad.addView(key, lp);
        key.setOnClickListener(v -> {
            if (value.equals("C")) {
                entered = "";
                updateDots();
            } else if (value.equals("←")) {
                if (!entered.isEmpty())
                    entered = entered.substring(0, entered.length() - 1);
                updateDots();
            } else {
                digit(value);
            }
        });
    }

    private void loadApps() {
        apps.clear();

        Intent query = new Intent(Intent.ACTION_MAIN);
        query.addCategory(Intent.CATEGORY_LAUNCHER);

        try {
            List<ResolveInfo> found = pm.queryIntentActivities(query, 0);
            for (ResolveInfo info : found) {
                if (info.activityInfo != null &&
                    !info.activityInfo.packageName.equals(getPackageName())) {
                    apps.add(info);
                }
            }
        } catch (Exception ignored) {}

        Collections.sort(apps, (a, b) ->
            a.loadLabel(pm).toString().compareToIgnoreCase(
                b.loadLabel(pm).toString()
            )
        );

        filterApps("");
    }

    private void filterApps(String query) {
        filtered.clear();
        String q = query.toLowerCase(Locale.ROOT);

        for (ResolveInfo app : apps) {
            String label = app.loadLabel(pm).toString();
            if (label.toLowerCase(Locale.ROOT).contains(q))
                filtered.add(app);
        }

        renderGrid();
    }

    private void renderGrid() {
        grid.removeAllViews();

        if (filtered.isEmpty()) {
            TextView empty = text("No apps found", 14, MUTED, false);
            empty.setGravity(Gravity.CENTER);
            grid.addView(empty, new GridLayout.LayoutParams());
            return;
        }

        for (ResolveInfo app : filtered) {
            LinearLayout tile = new LinearLayout(this);
            tile.setOrientation(LinearLayout.VERTICAL);
            tile.setGravity(Gravity.CENTER);
            tile.setPadding(dp(3), dp(8), dp(3), dp(8));
            tile.setBackground(rounded(PANEL, 17));

            ImageView icon = new ImageView(this);
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);

            try {
                icon.setImageDrawable(app.loadIcon(pm));
            } catch (Exception ignored) {}

            tile.addView(icon, new LinearLayout.LayoutParams(dp(43), dp(43)));

            TextView label = text(app.loadLabel(pm).toString(),
                10, WHITE, false);
            label.setGravity(Gravity.CENTER);
            label.setMaxLines(2);
            label.setPadding(dp(2), dp(6), dp(2), 0);

            tile.addView(label, new LinearLayout.LayoutParams(-1, -2));

            GridLayout.LayoutParams lp = new GridLayout.LayoutParams(
                GridLayout.spec(GridLayout.UNDEFINED),
                GridLayout.spec(GridLayout.UNDEFINED, 1f)
            );
            lp.width = 0;
            lp.height = dp(105);
            lp.setMargins(dp(3), dp(3), dp(3), dp(3));

            grid.addView(tile, lp);

            tile.setOnClickListener(v -> {
                try {
                    Intent launch = pm.getLaunchIntentForPackage(
                        app.activityInfo.packageName
                    );
                    if (launch != null) {
                        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(launch);
                    }
                } catch (Exception e) {
                    Toast.makeText(this, "Unable to open app",
                        Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void enterPanic() {
        panicMode = true;
        panic.setVisibility(View.VISIBLE);
        pinPanel.setVisibility(View.GONE);
        entered = "";
        updateDots();
    }

    private void showPin() {
        pinPanel.setVisibility(View.VISIBLE);
        entered = "";
        updateDots();
    }

    private void digit(String value) {
        if (entered.length() >= 4) return;
        entered += value;
        updateDots();

        if (entered.length() == 4) {
            if (entered.equals(PIN)) {
                panicMode = false;
                panic.setVisibility(View.GONE);
                entered = "";
                search.clearFocus();
            } else {
                entered = "";
                updateDots();
                Toast.makeText(this, "Incorrect PIN",
                    Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void updateDots() {
        if (dots == null) return;
        String value = "";
        for (int i = 0; i < 4; i++)
            value += (i < entered.length() ? "●  " : "○  ");
        dots.setText(value.trim());
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            downX = event.getX();
        } else if (event.getAction() == MotionEvent.ACTION_UP) {
            float dx = event.getX() - downX;
            if (!panicMode && dx < -dp(110)) {
                enterPanic();
            } else if (panicMode && dx > dp(110)) {
                showPin();
            }
        }
        return super.dispatchTouchEvent(event);
    }

    @Override
    public void onBackPressed() {
        if (panicMode) return;
        super.onBackPressed();
    }
}
