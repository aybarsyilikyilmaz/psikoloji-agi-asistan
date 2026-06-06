package com.psikolojiagi.asistan;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AlphaAnimation;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.bumptech.glide.Glide;
import com.psikolojiagi.asistan.api.ApiClient;
import com.psikolojiagi.asistan.api.ApiInterface;
import com.psikolojiagi.asistan.api.models.MatchedPsychologist;
import com.psikolojiagi.asistan.api.models.MatchResultResponse;
import com.psikolojiagi.asistan.api.models.Psychologist;
import com.psikolojiagi.asistan.receiver.AppointmentReminderReceiver;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * 3. Ekran: Yapay Zeka Destekli Eşleşme Sonuç Listeleme
 * Backend'den gelen en iyi uyumlu terapistleri listeler ve Broadcast ile durum bildirimi basar.
 */
public class MatchResultActivity extends AppCompatActivity {

    private ListView lvPsychologists;
    private Button btnBackToHome;
    private ProgressBar progressBar;

    private String recordId;
    private List<MatchedPsychologist> psychologistsList;
    private PsychologistAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_match_result);

        lvPsychologists = findViewById(R.id.lvPsychologists);
        btnBackToHome = findViewById(R.id.btnBackToHome);
        progressBar = findViewById(R.id.pbLoadingResults);

        android.widget.LinearLayout llEmptyState = findViewById(R.id.llEmptyState);
        Button btnEditPreferences = findViewById(R.id.btnEditPreferences);
        lvPsychologists.setEmptyView(llEmptyState);

        btnEditPreferences.setOnClickListener(v -> {
            finish();
        });

        psychologistsList = new ArrayList<>();
        adapter = new PsychologistAdapter(this, psychologistsList);
        lvPsychologists.setAdapter(adapter);

        if (getIntent() != null) {
            recordId = getIntent().getStringExtra("RECORD_ID_KEY");
        }

        // Giriş Animasyonu
        AlphaAnimation fadeIn = new AlphaAnimation(0.0f, 1.0f);
        fadeIn.setDuration(900);
        findViewById(R.id.tvResultTitle).startAnimation(fadeIn);
        findViewById(R.id.lvPsychologists).startAnimation(fadeIn);

        if (recordId != null && !recordId.isEmpty()) {
            // HTTP/GET: Eşleşme sonuçlarını backend'den çek
            fetchMatchResults();
        } else {
            Toast.makeText(this, "Eşleşme kaydı bulunamadı.", Toast.LENGTH_SHORT).show();
        }

        // Karta tıklandığında profili tarayıcıda aç
        lvPsychologists.setOnItemClickListener((parent, view, position, id) -> {
            MatchedPsychologist clickedItem = psychologistsList.get(position);
            if (clickedItem != null && clickedItem.getPsychologist() != null) {
                String slug = clickedItem.getPsychologist().getSlug();
                if (slug != null && !slug.isEmpty()) {
                    Intent profileIntent = new Intent(MatchResultActivity.this, PsychologistProfileActivity.class);
                    profileIntent.putExtra("PROFILE_SLUG", slug);
                    startActivity(profileIntent);
                } else {
                    Toast.makeText(this, "Bu uzmanın profil linki henüz mevcut değil.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnBackToHome.setOnClickListener(v -> {
            Intent intent = new Intent(MatchResultActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_helpline) {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:08502220222"));
            startActivity(intent);
            return true;
        } else if (id == R.id.menu_website) {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse("https://psikolojiagi.com"));
            startActivity(intent);
            return true;
        } else if (id == R.id.menu_clear_data) {
            Toast.makeText(this, "Lütfen bilgileri temizlemek için ana ekrana dönünüz.", Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void fetchMatchResults() {
        progressBar.setVisibility(View.VISIBLE);
        ApiInterface apiService = ApiClient.getApiInterface();
        Call<MatchResultResponse> call = apiService.getMatchResult(recordId);

        call.enqueue(new Callback<MatchResultResponse>() {
            @Override
            public void onResponse(Call<MatchResultResponse> call, Response<MatchResultResponse> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    List<MatchedPsychologist> list = response.body().getData().getRecord().getMatchedPsychologists();
                    if (list != null && !list.isEmpty()) {
                        psychologistsList.clear();
                        psychologistsList.addAll(list);
                        adapter.notifyDataSetChanged();

                        // En iyi eşleşen uzmanı bulup bildirim tetikle (Broadcast)
                        MatchedPsychologist bestMatch = list.get(0);
                        if (bestMatch != null && bestMatch.getPsychologist() != null) {
                            triggerBestMatchNotification(bestMatch.getPsychologist().getFullName(), bestMatch.getScore());
                        }
                    } else {
                        Toast.makeText(MatchResultActivity.this, "Sonuç listesi boş geldi.", Toast.LENGTH_LONG).show();
                    }
                } else {
                    String errMsg = "Sonuç yüklenemedi";
                    if (response.errorBody() != null) {
                        try {
                            errMsg += " (" + response.code() + "): " + response.errorBody().string();
                        } catch (Exception e) {
                            errMsg += " (" + response.code() + ")";
                        }
                    } else {
                        errMsg += " (Kod: " + response.code() + ")";
                    }
                    Toast.makeText(MatchResultActivity.this, errMsg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<MatchResultResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(MatchResultActivity.this, "Bağlantı hatası (Sonuçlar): " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Broadcast Receiver aracılığıyla yerel durum bildirimini tetikler.
     */
    private void triggerBestMatchNotification(String name, double score) {
        Intent intent = new Intent(this, AppointmentReminderReceiver.class);
        intent.setAction("com.psikolojiagi.asistan.ACTION_REMINDER_NOTIFICATION");
        intent.putExtra("NOTIFICATION_TITLE", "Eşleşmeniz Hazır! \uD83C\uDF89");
        intent.putExtra("NOTIFICATION_TEXT", "Size en uygun uzman: " + name + ". Hemen profilini inceleyin!");
        sendBroadcast(intent);
    }

    /**
     * MatchedPsychologist listesini liste elemanına dönüştüren Custom BaseAdapter sınıfı.
     * OOP kapsülleme ve View tutucu (ViewHolder) şablonunu kullanır.
     */
    private static class PsychologistAdapter extends BaseAdapter {

        private final Context context;
        private final List<MatchedPsychologist> list;

        public PsychologistAdapter(Context context, List<MatchedPsychologist> list) {
            this.context = context;
            this.list = list;
        }

        @Override
        public int getCount() {
            return list.size();
        }

        @Override
        public Object getItem(int position) {
            return list.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            ViewHolder holder;
            if (convertView == null) {
                convertView = LayoutInflater.from(context).inflate(R.layout.item_psychologist, parent, false);
                holder = new ViewHolder();
                holder.card = (com.google.android.material.card.MaterialCardView) convertView;
                holder.tvInitials = convertView.findViewById(R.id.tvAvatarInitials);
                holder.tvPsyName  = convertView.findViewById(R.id.tvPsychName);
                holder.tvScore    = convertView.findViewById(R.id.tvMatchScore);
                holder.tvExpertise = convertView.findViewById(R.id.tvPsychExpertise);
                holder.tvTitle     = convertView.findViewById(R.id.tvPsychTitle);
                holder.photoCard   = convertView.findViewById(R.id.photoCard);
                holder.ivAvatar    = convertView.findViewById(R.id.ivAvatar);
                convertView.setTag(holder);
            } else {
                holder = (ViewHolder) convertView.getTag();
            }

            MatchedPsychologist item = list.get(position);
            if (item.getPsychologist() == null) {
                holder.tvPsyName.setText("Bilinmeyen Uzman");
                return convertView;
            }
            String fullName = item.getPsychologist().getFullName();

            holder.tvPsyName.setText(fullName);
            
            // Puanları tamamen sil, en üsttekini "En İyi Eşleşen" yap ve yeşil çerçeve ekle
            if (position == 0) {
                holder.tvScore.setVisibility(View.VISIBLE);
                holder.tvScore.setText("En İyi Eşleşen");
                holder.card.setStrokeColor(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#1B8A5A")));
                holder.card.setStrokeWidth(6); // 6px green border
            } else {
                holder.tvScore.setVisibility(View.GONE);
                holder.card.setStrokeColor(android.content.res.ColorStateList.valueOf(android.graphics.Color.TRANSPARENT));
                holder.card.setStrokeWidth(0);
            }

            // Uzmanlık ve unvan
            if (holder.tvExpertise != null) {
                String exp = item.getPsychologist().getExpertise();
                holder.tvExpertise.setText(exp != null ? exp : "Psikolog");
            }
            if (holder.tvTitle != null) {
                String title = item.getPsychologist().getTitle();
                holder.tvTitle.setText(title != null ? title : "Uzman");
            }

            // Fotoğraf yükleme (Glide) ve Avatar yönetimi
            String imageUrl = item.getPsychologist().getImage();
            if (imageUrl != null && !imageUrl.isEmpty()) {
                // Eğer URL tam değilse, sunucu adresini ekle (Backend yapısına göre gerekirse)
                if (!imageUrl.startsWith("http")) {
                    String baseUrl = ApiClient.BASE_URL;
                    if (baseUrl.endsWith("/")) {
                        baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
                    }
                    imageUrl = baseUrl + imageUrl;
                }
                holder.photoCard.setVisibility(View.VISIBLE);
                Glide.with(context)
                     .load(imageUrl)
                     .diskCacheStrategy(com.bumptech.glide.load.engine.DiskCacheStrategy.NONE)
                     .skipMemoryCache(true)
                     .centerCrop()
                     .into(holder.ivAvatar);
            } else {
                holder.photoCard.setVisibility(View.GONE);
                // Baş harflerini avatar yap (Sadece fotoğraf yoksa görünür olacak)
                if (fullName != null && !fullName.isEmpty()) {
                    String[] parts = fullName.split(" ");
                    StringBuilder initials = new StringBuilder();
                    for (String part : parts) {
                        if (part.matches("^[a-zA-ZĞÜŞİÖÇğüşiöç].*")) {
                            initials.append(part.charAt(0));
                            if (initials.length() == 2) break;
                        }
                    }
                    holder.tvInitials.setText(initials.toString().toUpperCase());
                }
            }

            return convertView;
        }

        private static class ViewHolder {
            com.google.android.material.card.MaterialCardView card;
            TextView tvInitials;
            TextView tvPsyName;
            TextView tvScore;
            TextView tvExpertise;
            TextView tvTitle;
            CardView photoCard;
            ImageView ivAvatar;
        }
    }
}
