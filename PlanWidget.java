package com.masstracker;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class PlanWidget extends AppWidgetProvider {
    static final int[] VIEW_IDS = {R.id.task0, R.id.task1, R.id.task2, R.id.task3, R.id.task4};

    @Override public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) updateOne(context, manager, id);
    }

    @Override public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if ("com.masstracker.TOGGLE".equals(intent.getAction())) {
            int index = intent.getIntExtra("index", -1);
            if (index >= 0 && index < MainActivity.TASKS.length) {
                android.content.SharedPreferences p = context.getSharedPreferences("mass_tracker", Context.MODE_PRIVATE);
                String today = new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
                if (!today.equals(p.getString("day", ""))) p.edit().clear().putString("day", today).apply();
                p.edit().putBoolean("task"+index, !p.getBoolean("task"+index, false)).apply();
            }
            updateAll(context);
        }
    }

    static void updateAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, PlanWidget.class));
        for (int id : ids) updateOne(context, manager, id);
    }

    static void updateOne(Context context, AppWidgetManager manager, int id) {
        android.content.SharedPreferences p = context.getSharedPreferences("mass_tracker", Context.MODE_PRIVATE);
        String today = new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
        if (!today.equals(p.getString("day", ""))) p.edit().clear().putString("day", today).apply();
        RemoteViews v = new RemoteViews(context.getPackageName(), R.layout.widget_plan);
        int done = 0;
        for (int i=0; i<MainActivity.TASKS.length; i++) {
            boolean checked = p.getBoolean("task"+i, false);
            if (checked) done++;
            v.setTextViewText(VIEW_IDS[i], (checked ? "☑  " : "○  ") + MainActivity.TASKS[i]);
            Intent toggle = new Intent(context, PlanWidget.class);
            toggle.setAction("com.masstracker.TOGGLE");
            toggle.putExtra("index", i);
            PendingIntent pi = PendingIntent.getBroadcast(context, 100+i, toggle,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            v.setOnClickPendingIntent(VIEW_IDS[i], pi);
        }
        v.setTextViewText(R.id.progress, done + " из " + MainActivity.TASKS.length + " выполнено • нажми на пункт");
        Intent open = new Intent(context, MainActivity.class);
        PendingIntent openPi = PendingIntent.getActivity(context, 1, open,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        v.setOnClickPendingIntent(R.id.title, openPi);
        manager.updateAppWidget(id, v);
    }
}
