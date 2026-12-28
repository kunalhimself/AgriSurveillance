package com.agri.surveillance.utils;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import com.agri.surveillance.R;
import com.agri.surveillance.activities.AlertCallActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

public class AlertService extends Service {

    private static final String TAG = "AlertService";
    private static final String CHANNEL_ID = "agri_service";
    private static final int POLL_INTERVAL = 5000;

    private Handler handler;
    private long lastAlertTimestamp = 0;
    private boolean isRunning = false;
    private long serviceStartTime = 0;

    @Override
    public void onCreate() {
        super.onCreate();
        handler = new Handler(Looper.getMainLooper());
        serviceStartTime = System.currentTimeMillis() / 1000;
        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        startForeground(1, buildNotification());
        isRunning = true;
        startPolling();
        Log.d(TAG, "AlertService started");
        return START_STICKY;
    }

    private void startPolling() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (!isRunning) return;
                checkForNewAlerts();
                handler.postDelayed(this, POLL_INTERVAL);
            }
        }, POLL_INTERVAL);
    }

    private void checkForNewAlerts() {
        // First check if system is armed
        com.google.firebase.auth.FirebaseAuth auth =
                com.google.firebase.auth.FirebaseAuth.getInstance();
        if (auth.getCurrentUser() == null) return;

        String uid = auth.getCurrentUser().getUid();

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(userDoc -> {
                    Boolean armed = userDoc.getBoolean("armed");
                    if (armed != null && !armed) {
                        Log.d(TAG, "System DISARMED — skipping alert check");
                        return;
                    }
                    // System is armed — check for alerts
                    checkLatestAlert();
                });
    }

    private void checkLatestAlert() {
        String uid = com.google.firebase.auth.FirebaseAuth
                .getInstance().getCurrentUser().getUid();
        FirebaseFirestore.getInstance()
                .collection("users")
                .document(uid)
                .collection("alerts")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(1)
                .get()
                .addOnSuccessListener(snapshots -> {
                    if (snapshots == null || snapshots.isEmpty()) return;

                    com.google.firebase.firestore.DocumentSnapshot doc =
                            snapshots.getDocuments().get(0);

                    Long timestamp = doc.getLong("timestamp");
                    String type = doc.getString("type");
                    String snapUrl = doc.getString("snapshotUrl");
                    String time = doc.getString("time");

                    if (timestamp == null) return;
                    if (!"Human".equals(type) && !"Animal".equals(type)) return;

                    if (timestamp > serviceStartTime
                            && timestamp > lastAlertTimestamp) {
                        lastAlertTimestamp = timestamp;
                        Log.d(TAG, "🚨 Background alert: " + type);
                        triggerAlert(type, snapUrl, time);
                    }
                });
    }


    private void triggerAlert(String type, String snapUrl, String time) {
        NotificationManager manager =
                (NotificationManager) getSystemService(NOTIFICATION_SERVICE);

        Intent alertIntent = new Intent(this, AlertCallActivity.class);
        alertIntent.putExtra("type", type);
        alertIntent.putExtra("snapshotUrl", snapUrl);
        alertIntent.putExtra("time", time);
        alertIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                (int) System.currentTimeMillis(),
                alertIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        String title = "Animal".equals(type)
                ? "🐄 Animal Detected!" : "👤 Human Detected!";

        Notification notification = new NotificationCompat.Builder(this, "agri_alerts")
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle(title)
                .setContentText("Tap to view — " + time)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_CALL)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .setFullScreenIntent(pendingIntent, true)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setOngoing(true)
                .build();

        manager.notify(2001, notification);
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager manager =
                    (NotificationManager) getSystemService(NOTIFICATION_SERVICE);

            // Service channel
            NotificationChannel serviceChannel = new NotificationChannel(
                    CHANNEL_ID, "Farm Monitor",
                    NotificationManager.IMPORTANCE_LOW);
            manager.createNotificationChannel(serviceChannel);

            NotificationChannel alertChannel = new NotificationChannel(
                    "agri_alerts", "Farm Alerts",
                    NotificationManager.IMPORTANCE_HIGH);
            alertChannel.enableVibration(true);
            alertChannel.setVibrationPattern(new long[]{0, 500, 200, 500});
            alertChannel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
            alertChannel.setBypassDnd(true);
            manager.createNotificationChannel(alertChannel);
        }
    }

    private Notification buildNotification() {
        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_menu_camera)
                .setContentTitle("Agri Surveillance")
                .setContentText("Monitoring your farm")
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        isRunning = false;
        handler.removeCallbacksAndMessages(null);
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}