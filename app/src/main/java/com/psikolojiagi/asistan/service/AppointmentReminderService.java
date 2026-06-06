package com.psikolojiagi.asistan.service;

import android.app.Service;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.psikolojiagi.asistan.receiver.AppointmentReminderReceiver;

/**
 * Android Background Service Bileşeni
 * Arka planda Node.js/MongoDB veritabanından randevu onay veya durum güncellemesi kontrolünü simüle eder.
 */
public class AppointmentReminderService extends Service {

    private Handler handler;
    private Runnable runnable;
    private static final int POLL_INTERVAL = 30000; // Her 30 saniyede bir kontrol et

    @Override
    public void onCreate() {
        super.onCreate();
        handler = new Handler(Looper.getMainLooper());
        
        // Arka plan sorgulama görevinin tanımlanması
        runnable = new Runnable() {
            @Override
            public void run() {
                // Arka planda veritabanı durum kontrol simülasyonu
                checkAppointmentStatusFromBackend();
                
                // Görevi tekrarla
                handler.postDelayed(this, POLL_INTERVAL);
            }
        };
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Toast.makeText(this, "Engelsiz Asistan Servisi başlatıldı.", Toast.LENGTH_SHORT).show();
        
        // Arka plan döngüsünü başlat
        handler.post(runnable);
        
        // Servis beklenmedik şekilde sonlanırsa sistem tarafından otomatik yeniden başlatılsın
        return START_STICKY;
    }

    /**
     * Node.js/MongoDB backend sorgulaması yapıp, durum onaylandığında Broadcast gönderen simülasyon metodu.
     */
    private void checkAppointmentStatusFromBackend() {
        // OOP Hata Yönetimi
        try {
            // Burada Retrofit ile asenkron HTTP GET isteği atılıp seans durumu "onaylandı" mı sorgulanabilir.
            // Örn: ApiClient.getApiInterface().getAppointmentStatus(...).enqueue(...)
            
            // Simülasyon: Randevu onaylandığını varsayarak Broadcast yolluyoruz
            Intent broadcastIntent = new Intent(this, AppointmentReminderReceiver.class);
            broadcastIntent.setAction("com.psikolojiagi.asistan.ACTION_REMINDER_NOTIFICATION");
            broadcastIntent.putExtra("NOTIFICATION_TITLE", "Uzmanınız Seansı Onayladı!");
            broadcastIntent.putExtra("NOTIFICATION_TEXT", "Sosyal Destek seans talebiniz uzman terapistimiz tarafından onaylandı. Giriş yapıp detayları görebilirsiniz.");
            
            sendBroadcast(broadcastIntent);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        // Servis kapatıldığında handler'ı durdur (Bellek sızıntısı - Memory Leak önlemi)
        if (handler != null && runnable != null) {
            handler.removeCallbacks(runnable);
        }
        Toast.makeText(this, "Asistan Servisi durduruldu.", Toast.LENGTH_SHORT).show();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        // Bound service yapmadığımız için null dönebiliriz.
        return null;
    }
}
