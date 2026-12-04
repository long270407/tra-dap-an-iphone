package com.long270407.snapanswer;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

final class ResultNotifications {
    private static final String CAPTURE = "capture";
    private static final String RESULTS = "results";
    static final int CAPTURE_ID = 17;

    private ResultNotifications() {}

    private static NotificationManager channels(Context context) {
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        manager.createNotificationChannel(new NotificationChannel(CAPTURE, "Chụp màn hình", NotificationManager.IMPORTANCE_LOW));
        manager.createNotificationChannel(new NotificationChannel(RESULTS, "Kết quả tra đáp án", NotificationManager.IMPORTANCE_HIGH));
        return manager;
    }

    static void prepare(Context context) {
        channels(context);
    }

    private static PendingIntent openApp(Context context) {
        return PendingIntent.getActivity(context, 31, new Intent(context, MainActivity.class)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    static Notification capture(Context context) {
        channels(context);
        return new Notification.Builder(context, CAPTURE)
                .setSmallIcon(R.drawable.ic_capture)
                .setContentTitle("Đang chụp màn hình")
                .setOngoing(true)
                .setContentIntent(openApp(context))
                .build();
    }

    static void show(Context context, String text) {
        if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) return;
        channels(context).notify(18, new Notification.Builder(context, RESULTS)
                .setSmallIcon(R.drawable.ic_capture)
                .setContentTitle("Kết quả SnapAnswer")
                .setContentText(text)
                .setStyle(new Notification.BigTextStyle().bigText(text))
                .setVisibility(Notification.VISIBILITY_PRIVATE)
                .setAutoCancel(true)
                .setContentIntent(openApp(context))
                .build());
    }
}
