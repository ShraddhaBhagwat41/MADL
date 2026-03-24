package com.example.smartreminderapp;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReminderWorker extends Worker {

    private static final String CHANNEL_ID = "REMINDER_CHANNEL_ID";
    private static final String TAG = "WORKER_DEBUG";

    public ReminderWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        Log.d(TAG, "🔥 Worker Started");

        try {
            Context context = getApplicationContext();
            DatabaseHelper databaseHelper = new DatabaseHelper(context);

            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
            String currentTime = sdf.format(new Date());

            Log.d(TAG, "Current Time: " + currentTime);

            // Map sqlite DB perfectly to the List syntax loop required
            List<Reminder> reminderList = new ArrayList<>();
            Cursor cursor = databaseHelper.getAllReminders();
            
            if (cursor != null) {
                try {
                    int timeIndex = cursor.getColumnIndex("time");
                    int titleIndex = cursor.getColumnIndex("title");
                    int descIndex = cursor.getColumnIndex("description");
                    int locIndex = cursor.getColumnIndex("location");
                    int prioIndex = cursor.getColumnIndex("priority");

                    while (cursor.moveToNext()) {
                        String time = timeIndex != -1 ? cursor.getString(timeIndex) : "";
                        String title = titleIndex != -1 ? cursor.getString(titleIndex) : "Reminder";
                        String description = descIndex != -1 ? cursor.getString(descIndex) : "";
                        String location = locIndex != -1 ? cursor.getString(locIndex) : "";
                        String priority = prioIndex != -1 ? cursor.getString(prioIndex) : "";
                        
                        reminderList.add(new Reminder(title, description, time, location, priority));
                    }
                } finally {
                    cursor.close();
                }
            }

            // Example loop matching the explicit diagnostics trace requested
            for (Reminder r : reminderList) {
                Log.d(TAG, "Checking: " + r.getTitle());
                Log.d(TAG, "Reminder Time: " + r.getTime());

                if (r.getTime() == null || r.getTime().trim().isEmpty() || r.getTime().equals("No time selected")) {
                    continue;
                }

                if (r.getTime().compareTo(currentTime) <= 0) {
                    Log.d(TAG, "✅ MATCH FOUND → Trigger Notification");
                    showNotification(context, r.getTitle(), r.getDescription());
                }
            }

            Log.d(TAG, "✅ Worker completed successfully");
            return Result.success();
        } catch (Exception e) {
            Log.e(TAG, "❌ Worker failed with exception: " + e.getMessage(), e);
            return Result.retry();
        }
    }

    private void showNotification(Context context, String title, String description) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                Log.d(TAG, "🚨 POST_NOTIFICATIONS permission missing! Notification aborted.");
                return;
            }
        }

        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Reminder Notifications",
                    NotificationManager.IMPORTANCE_HIGH
            );
            notificationManager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(description.isEmpty() ? "Reminder notification" : description)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        int notificationId = (int) System.currentTimeMillis();
        notificationManager.notify(notificationId, builder.build());
        Log.d(TAG, "Notification completely processed with ID: " + notificationId);
    }
}
