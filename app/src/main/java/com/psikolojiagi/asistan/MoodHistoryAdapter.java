package com.psikolojiagi.asistan;

import android.content.Context;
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
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Mood Geçmişi Listesi için RecyclerView Adaptörü
 */
public class MoodHistoryAdapter extends RecyclerView.Adapter<MoodHistoryAdapter.ViewHolder> {

    private final Context context;
    private final List<MoodEntryData> entryList;
    private final OnDeleteClickListener deleteListener;

    public interface OnDeleteClickListener {
        void onDeleteClick(MoodEntryData entry, int position);
    }

    public MoodHistoryAdapter(Context context, List<MoodEntryData> entryList, OnDeleteClickListener deleteListener) {
        this.context = context;
        this.entryList = entryList;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_mood_entry, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MoodEntryData entry = entryList.get(position);

        // Mood Score Badge
        holder.tvItemMoodScore.setText(String.valueOf(entry.mood));
        holder.moodColorBadge.setCardBackgroundColor(Color.parseColor(getMoodHexColor(entry.mood)));
        holder.tvItemMoodLabel.setText(getMoodText(entry.mood));

        // Date formatting
        try {
            // ISO Date: 2026-06-06T12:00:00.000Z or date only: 2026-06-06
            String rawDate = entry.date;
            if (rawDate.contains("T")) {
                rawDate = rawDate.split("T")[0];
            }
            SimpleDateFormat parser = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date date = parser.parse(rawDate);
            SimpleDateFormat formatter = new SimpleDateFormat("dd MMMM yyyy, EEEE", new Locale("tr"));
            holder.tvItemDate.setText(formatter.format(date));
        } catch (Exception e) {
            holder.tvItemDate.setText(entry.date);
        }

        // Shared indicator
        if (entry.isSharedWithTherapist) {
            holder.ivItemShared.setVisibility(View.VISIBLE);
        } else {
            holder.ivItemShared.setVisibility(View.GONE);
        }

        // Notes
        if (entry.note != null && !entry.note.trim().isEmpty()) {
            holder.tvItemNote.setVisibility(View.VISIBLE);
            holder.tvItemNote.setText("\"" + entry.note + "\"");
        } else {
            holder.tvItemNote.setVisibility(View.GONE);
        }

        // Details (Emotions, Activities, Triggers)
        StringBuilder details = new StringBuilder();
        if (entry.emotions != null && !entry.emotions.isEmpty()) {
            details.append("Duygular: ");
            for (int i = 0; i < entry.emotions.size(); i++) {
                details.append(capitalize(entry.emotions.get(i)));
                if (i < entry.emotions.size() - 1) details.append(", ");
            }
            details.append("\n");
        }

        if (entry.activities != null && !entry.activities.isEmpty()) {
            details.append("Aktiviteler: ");
            for (int i = 0; i < entry.activities.size(); i++) {
                details.append(capitalize(entry.activities.get(i)));
                if (i < entry.activities.size() - 1) details.append(", ");
            }
            details.append("\n");
        }

        if (entry.triggers != null && !entry.triggers.isEmpty()) {
            details.append("Etkenler: ");
            for (int i = 0; i < entry.triggers.size(); i++) {
                details.append(capitalize(entry.triggers.get(i)));
                if (i < entry.triggers.size() - 1) details.append(", ");
            }
        }

        String detailsStr = details.toString().trim();
        if (detailsStr.isEmpty()) {
            holder.tvItemDetails.setVisibility(View.GONE);
        } else {
            holder.tvItemDetails.setVisibility(View.VISIBLE);
            holder.tvItemDetails.setText(detailsStr);
        }

        // Sleep Metrics
        if (entry.sleepHours != null) {
            int quality = entry.sleepQuality != null ? entry.sleepQuality : 0;
            holder.tvItemSleepInfo.setText(String.format(Locale.getDefault(), "💤 %.1f saat (K: %d/5)", entry.sleepHours, quality));
            holder.tvItemSleepInfo.setVisibility(View.VISIBLE);
        } else {
            holder.tvItemSleepInfo.setVisibility(View.GONE);
        }

        // Energy Metrics
        if (entry.energyLevel != null) {
            holder.tvItemEnergyInfo.setText(String.format(Locale.getDefault(), "⚡ Enerji: %d/5", entry.energyLevel));
            holder.tvItemEnergyInfo.setVisibility(View.VISIBLE);
        } else {
            holder.tvItemEnergyInfo.setVisibility(View.GONE);
        }

        // Delete Click Listener
        holder.btnItemDelete.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onDeleteClick(entry, position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return entryList.size();
    }

    private String getMoodText(int score) {
        if (score <= 2) return "Çok Kötü";
        if (score <= 4) return "Kötü";
        if (score <= 6) return "Nötr";
        if (score <= 8) return "İyi";
        return "Harika";
    }

    private String getMoodHexColor(int score) {
        switch (score) {
            case 1: return "#E57373";
            case 2: return "#FF8A65";
            case 3: return "#FFB74D";
            case 4: return "#FFD54F";
            case 5: return "#FFF176";
            case 6: return "#D4E157";
            case 7: return "#9CCC65";
            case 8: return "#80CBC4";
            case 9: return "#4DB6AC";
            case 10:
            default:
                return "#008C8C";
        }
    }

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) return "";
        return str.substring(0, 1).toUpperCase(new Locale("tr")) + str.substring(1);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        CardView moodColorBadge;
        TextView tvItemMoodScore, tvItemDate, tvItemMoodLabel, tvItemDetails, tvItemNote;
        TextView tvItemSleepInfo, tvItemEnergyInfo;
        ImageView ivItemShared, btnItemDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            moodColorBadge = itemView.findViewById(R.id.moodColorBadge);
            tvItemMoodScore = itemView.findViewById(R.id.tvItemMoodScore);
            tvItemDate = itemView.findViewById(R.id.tvItemDate);
            tvItemMoodLabel = itemView.findViewById(R.id.tvItemMoodLabel);
            tvItemDetails = itemView.findViewById(R.id.tvItemDetails);
            tvItemNote = itemView.findViewById(R.id.tvItemNote);
            tvItemSleepInfo = itemView.findViewById(R.id.tvItemSleepInfo);
            tvItemEnergyInfo = itemView.findViewById(R.id.tvItemEnergyInfo);
            ivItemShared = itemView.findViewById(R.id.ivItemShared);
            btnItemDelete = itemView.findViewById(R.id.btnItemDelete);
        }
    }
}
