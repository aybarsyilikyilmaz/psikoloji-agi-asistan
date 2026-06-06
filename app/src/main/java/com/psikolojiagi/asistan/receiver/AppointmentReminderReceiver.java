package com.psikolojiagi.asistan.receiver;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.psikolojiagi.asistan.MainActivity;

/**
 * Android Broadcast Receiver Bileşeni
 * Sistem veya uygulama içinden yayınlanan (Broadcast) sinyalleri yakalayarak bildirim basar.
 */
public class AppointmentReminderReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "PsikolojiAgiNotificationChannel";
    private static final int NOTIFICATION_ID = 101;

    @Override
    public void onReceive(Context context, Intent intent) {
        // Alınan yayındaki verileri çöz
        String title = "PA Engelsiz Destek";
        String message = "Destek talebiniz işleniyor.";

        if (intent != null) {
            if (intent.hasExtra("NOTIFICATION_TITLE")) {
                title = intent.getStringExtra("NOTIFICATION_TITLE");
            }
            if (intent.hasExtra("NOTIFICATION_TEXT")) {
                message = intent.getStringExtra("NOTIFICATION_TEXT");
            }
        }

        // Bildirime tıklanıldığında açılacak ekranı belirt (PendingIntent)
        Intent nextIntent = new Intent(context, MainActivity.class);
        nextIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        
        // PendingIntent: Gelecekte sistem tarafından tetiklenecek güvenli Intent
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                0,
                nextIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        // Android 8.0 (Oreo) ve üzeri için Bildirim Kanalı (Notification Channel) gereklidir
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Randevu Hatırlatıcılar",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Psikoloji Ağı Engelsiz Asistan randevu bildirimleri.");
            channel.enableVibration(true);
            channel.setVibrationPattern(new long[]{100, 200, 300, 400, 500, 400, 300, 200, 400});
            
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.stat_notify_chat) // Standard public notification icon
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message)) // Uzun mesajlar için genişleyebilir stil
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true) // Tıklandığında bildirimi otomatik sil
                .setVibrate(new long[]{100, 200, 300, 400, 500})
                .setDefaults(NotificationCompat.DEFAULT_ALL);

        if (notificationManager != null) {
            notificationManager.notify(NOTIFICATION_ID, builder.build());
        }
    }
}
