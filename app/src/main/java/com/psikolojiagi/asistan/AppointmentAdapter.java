package com.psikolojiagi.asistan;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.psikolojiagi.asistan.api.models.AppointmentListResponse.AppointmentItem;

import java.util.ArrayList;
import java.util.List;

public class AppointmentAdapter extends RecyclerView.Adapter<AppointmentAdapter.ViewHolder> {

    private final Context context;
    private final List<AppointmentItem> items = new ArrayList<>();

    public AppointmentAdapter(Context context) {
        this.context = context;
    }

    public void setItems(List<AppointmentItem> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_appointment, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AppointmentItem item = items.get(position);

        // Name
        if (item.patientInfo != null) {
            String name = item.patientInfo.firstName + " " + item.patientInfo.lastName;
            holder.tvPatientName.setText(name);
        } else {
            holder.tvPatientName.setText("Danışan");
        }

        // Status
        String status = item.status;
        holder.tvStatus.setText(getStatusText(status));
        holder.tvStatus.setBackgroundResource(getStatusBg(status));
        holder.tvStatus.setTextColor(getStatusColor(status));

        // Session type
        if (item.sessionPreferences != null) {
            String details = item.sessionPreferences.sessionType + " • " + item.sessionPreferences.consultationType;
            holder.tvSessionType.setText(details);
        } else {
            holder.tvSessionType.setText("Bireysel Terapi");
        }

        // Dates
        StringBuilder dateBuilder = new StringBuilder("📅 ");
        if (item.timeManagement != null) {
            if ("confirmed".equals(status) || "completed".equals(status)) {
                if (item.timeManagement.scheduledDate != null) {
                    dateBuilder.append(formatIsoDate(item.timeManagement.scheduledDate));
                } else {
                    dateBuilder.append("Tarih Belirlenmedi");
                }
            } else if (item.timeManagement.requestedDates != null && !item.timeManagement.requestedDates.isEmpty()) {
                for (int i = 0; i < item.timeManagement.requestedDates.size(); i++) {
                    String dateStr = item.timeManagement.requestedDates.get(i);
                    dateBuilder.append(formatIsoDate(dateStr));
                    if (i < item.timeManagement.requestedDates.size() - 1) {
                        dateBuilder.append(" • ");
                    }
                }
            } else {
                dateBuilder.append("Tarih seçimi yok");
            }
        }
        holder.tvDates.setText(dateBuilder.toString());

        // Button action text
        if ("pending".equals(status)) {
            holder.btnAction.setText("İncele ve Yanıtla");
        } else if ("confirmed".equals(status)) {
            holder.btnAction.setText("Görüntüle & Transkribe Et");
        } else {
            holder.btnAction.setText("Detayları Gör");
        }

        holder.btnAction.setOnClickListener(v -> {
            Intent intent = new Intent(context, AppointmentDetailActivity.class);
            intent.putExtra("appointmentId", item._id);
            context.startActivity(intent);
        });
    }

    private String formatIsoDate(String isoDate) {
        if (isoDate == null || isoDate.isEmpty()) return "-";
        try {
            // ISO-8601 string parser (removes timezone parts for simple parse fallback)
            String clean = isoDate.replace("Z", "+0000");
            java.text.SimpleDateFormat parser;
            if (clean.contains(".")) {
                parser = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ", java.util.Locale.US);
            } else {
                parser = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ", java.util.Locale.US);
            }
            java.util.Date date = parser.parse(clean);
            java.text.SimpleDateFormat formatter = new java.text.SimpleDateFormat("d MMM HH:mm", new java.util.Locale("tr"));
            return formatter.format(date);
        } catch (Exception e) {
            return isoDate;
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    private String getStatusText(String status) {
        if ("pending".equals(status)) return "Bekliyor";
        if ("confirmed".equals(status)) return "Onaylandı";
        if ("rejected".equals(status)) return "Reddedildi";
        if ("completed".equals(status)) return "Tamamlandı";
        return status;
    }

    private int getStatusBg(String status) {
        if ("pending".equals(status)) return R.drawable.bg_status_pending;
        if ("confirmed".equals(status)) return R.drawable.bg_status_confirmed;
        if ("rejected".equals(status)) return R.drawable.bg_status_rejected;
        return R.drawable.bg_status_completed;
    }

    private int getStatusColor(String status) {
        if ("pending".equals(status)) return Color.parseColor("#FB8C00");
        if ("confirmed".equals(status)) return Color.parseColor("#1B8A5A");
        if ("rejected".equals(status)) return Color.parseColor("#D32F2F");
        return Color.parseColor("#008C8C");
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvPatientName, tvStatus, tvSessionType, tvDates;
        MaterialButton btnAction;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPatientName = itemView.findViewById(R.id.tvPatientName);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvSessionType = itemView.findViewById(R.id.tvSessionType);
            tvDates = itemView.findViewById(R.id.tvDates);
            btnAction = itemView.findViewById(R.id.btnAction);
        }
    }
}
