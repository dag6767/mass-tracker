package com.masstracker;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.*;
import android.content.SharedPreferences;

public class MainActivity extends Activity {
    static final String[] TASKS = {
        "Позавтракать и не пропускать еду",
        "Нормально пообедать",
        "Съесть перекус",
        "Поужинать",
        "Выполнить тренировку или погулять"
    };
    SharedPreferences prefs;
    LinearLayout list;
    TextView progress;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("mass_tracker", MODE_PRIVATE);
        resetIfNewDay();
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(22, 30, 22, 22);
        page.setBackgroundColor(Color.rgb(13, 12, 24));

        TextView title = new TextView(this);
        title.setText("MASS TRACKER");
        title.setTextColor(Color.WHITE);
        title.setTextSize(25);
        title.setTypeface(null, Typeface.BOLD);
        page.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Питайся регулярно. Тренируйся безопасно. Отдыхай.");
        sub.setTextColor(Color.rgb(190, 177, 255));
        sub.setTextSize(14);
        sub.setPadding(0, 8, 0, 18);
        page.addView(sub);

        progress = new TextView(this);
        progress.setTextColor(Color.WHITE);
        progress.setTextSize(16);
        progress.setPadding(0, 0, 0, 12);
        page.addView(progress);

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        page.addView(list);

        TextView note = new TextView(this);
        note.setText("Тренировки: 3 раза в неделю, например ПН / СР / ПТ. В остальные дни отдых или прогулка. Сон: 8–10 часов. Не используй капсулы и препараты для набора веса без врача.");
        note.setTextColor(Color.LTGRAY);
        note.setTextSize(13);
        note.setPadding(0, 22, 0, 0);
        page.addView(note);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(page);
        setContentView(scroll);
        render();
    }

    void resetIfNewDay() {
        String today = new java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.US).format(new java.util.Date());
        if (!today.equals(prefs.getString("day", ""))) {
            prefs.edit().clear().putString("day", today).apply();
        }
    }

    void render() {
        list.removeAllViews();
        int done = 0;
        for (int i=0; i<TASKS.length; i++) {
            final int index = i;
            CheckBox cb = new CheckBox(this);
            cb.setText(TASKS[i]);
            cb.setTextColor(Color.WHITE);
            cb.setTextSize(15);
            cb.setButtonTintList(android.content.res.ColorStateList.valueOf(Color.rgb(166, 132, 255)));
            cb.setChecked(prefs.getBoolean("task"+i, false));
            if (cb.isChecked()) done++;
            cb.setPadding(4, 12, 4, 12);
            cb.setOnCheckedChangeListener((button, checked) -> {
                prefs.edit().putBoolean("task"+index, checked).apply();
                PlanWidget.updateAll(this);
                render();
            });
            list.addView(cb);
        }
        progress.setText("Прогресс за сегодня: " + done + " / " + TASKS.length);
    }

    @Override protected void onResume() { super.onResume(); if (prefs != null) { resetIfNewDay(); if (list != null) render(); } }
}
