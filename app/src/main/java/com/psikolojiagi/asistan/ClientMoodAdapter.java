package com.psikolojiagi.asistan;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.psikolojiagi.asistan.api.models.MoodEntryResponse.MoodEntryData;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ClientMoodAdapter extends RecyclerView.Adapter<ClientMoodAdapter.ViewHolder> {

    private final Context context;
    private final List<MoodEntryData> items = new ArrayList<>();

    public ClientMoodAdapter(Context context) {
        this.context = context;
    }

    public void setItems(List<MoodEntryData> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_mood_entry, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MoodEntryData entry = items.get(position);

        holder.tvMoodScore.setText(String.valueOf(entry.mood));
        holder.moodColorBadge.setCardBackgroundColor(ColorStateList.valueOf(getMoodColor(entry.mood)));

        // Date
        holder.tvDate.setText(formatDate(entry.date));
        holder.tvMoodLabel.setText(getMoodLabel(entry.mood));

        // Details
        StringBuilder details = new StringBuilder();
        if (entry.emotions != null && !entry.emotions.isEmpty()) {
            details.append("Duygular: ").append(String.join(", ", entry.emotions));
        }
        if (entry.activities != null && !entry.activities.isEmpty()) {
            if (details.length() > 0) details.append("\n");
            details.append("Aktiviteler: ").append(String.join(", ", entry.activities));
        }
        if (entry.triggers != null && !entry.triggers.isEmpty()) {
            if (details.length() > 0) details.append("\n");
            details.append("Tetikleyiciler: ").append(String.join(", ", entry.triggers));
        }
        holder.tvDetails.setText(details.toString());

        // Note
        if (entry.note != null && !entry.note.trim().isEmpty()) {
            holder.tvNote.setText(entry.note);
            holder.tvNote.setVisibility(View.VISIBLE);
        } else {
            holder.tvNote.setVisibility(View.GONE);
        }

        // Sleep
        double sleepHours = entry.sleepHours != null ? entry.sleepHours : 0.0;
        int sleepQuality = entry.sleepQuality != null ? entry.sleepQuality : 0;
        holder.tvSleepInfo.setText(String.format(Locale.getDefault(), "💤 %.1fs (K: %d/5)", sleepHours, sleepQuality));

        // Energy
        int energy = entry.energyLevel != null ? entry.energyLevel : 0;
        holder.tvEnergyInfo.setText(String.format(Locale.getDefault(), "⚡ Enerji: %d/5", energy));

        // Hide Delete & Share icon (this is psychologist view)
        holder.btnDelete.setVisibility(View.GONE);
        holder.ivShared.setVisibility(View.GONE);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    private int getMoodColor(int mood) {
        String[] colors = {
                "#E57373", "#FF8A65", "#FFB74D", "#FFD54F", "#FFF176",
                "#D4E157", "#9CCC65", "#80CBC4", "#4DB6AC", "#008C8C"
        };
        int index = Math.max(1, Math.min(10, mood)) - 1;
        return Color.parseColor(colors[index]);
    }

    private String getMoodLabel(int mood) {
        if (mood <= 2) return "Çok Kötü";
        if (mood <= 4) return "Kötü";
        if (mood <= 6) return "Kararsız / Normal";
        if (mood <= 8) return "İyi";
        return "Çok İyi";
    }

    private String formatDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) return "";
        try {
            String clean = dateStr.replace("Z", "+0000");
            java.text.SimpleDateFormat parser;
            if (clean.contains(".")) {
                parser = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ", java.util.Locale.US);
            } else {
                parser = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ", java.util.Locale.US);
            }
            Date date = parser.parse(clean);
            SimpleDateFormat formatter = new SimpleDateFormat("d MMMM yyyy - EEEE", new Locale("tr"));
            return formatter.format(date);
        } catch (Exception e) {
            return dateStr;
        }
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CardView moodColorBadge;
        TextView tvMoodScore, tvDate, tvMoodLabel, tvDetails, tvNote, tvSleepInfo, tvEnergyInfo;
        ImageView btnDelete, ivShared;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            moodColorBadge = itemView.findViewById(R.id.moodColorBadge);
            tvMoodScore = itemView.findViewById(R.id.tvItemMoodScore);
            tvDate = itemView.findViewById(R.id.tvItemDate);
            tvMoodLabel = itemView.findViewById(R.id.tvItemMoodLabel);
            tvDetails = itemView.findViewById(R.id.tvItemDetails);
            tvNote = itemView.findViewById(R.id.tvItemNote);
            tvSleepInfo = itemView.findViewById(R.id.tvItemSleepInfo);
            tvEnergyInfo = itemView.findViewById(R.id.tvItemEnergyInfo);
            btnDelete = itemView.findViewById(R.id.btnItemDelete);
            ivShared = itemView.findViewById(R.id.ivItemShared);
        }
    }
}
