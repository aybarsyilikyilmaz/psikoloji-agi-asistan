package com.psikolojiagi.asistan;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.psikolojiagi.asistan.api.models.ClientListResponse.ClientLinkItem;

import java.util.ArrayList;
import java.util.List;

public class ClientAdapter extends RecyclerView.Adapter<ClientAdapter.ViewHolder> {

    private final Context context;
    private final List<ClientLinkItem> items = new ArrayList<>();

    public ClientAdapter(Context context) {
        this.context = context;
    }

    public void setItems(List<ClientLinkItem> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_client, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ClientLinkItem item = items.get(position);

        if (item.clientId != null) {
            String name = item.clientId.fname + " " + item.clientId.lname;
            holder.tvClientName.setText(name);
            if (item.clientId.fname != null && !item.clientId.fname.isEmpty()) {
                holder.tvInitial.setText(item.clientId.fname.substring(0, 1).toUpperCase());
            } else {
                holder.tvInitial.setText("D");
            }
        } else {
            holder.tvClientName.setText("Danışan");
            holder.tvInitial.setText("D");
        }

        String sharingText = item.moodSharingEnabled ? "Mod Paylaşımı Açık" : "Mod Paylaşımı Kapalı";
        holder.tvClientStatus.setText(sharingText);

        holder.itemView.setOnClickListener(v -> {
            if (item.clientId != null) {
                Intent intent = new Intent(context, ClientDetailActivity.class);
                intent.putExtra("clientId", item.clientId._id);
                intent.putExtra("clientName", item.clientId.fname + " " + item.clientId.lname);
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvInitial, tvClientName, tvClientStatus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvInitial = itemView.findViewById(R.id.tvInitial);
            tvClientName = itemView.findViewById(R.id.tvClientName);
            tvClientStatus = itemView.findViewById(R.id.tvClientStatus);
        }
    }
}
