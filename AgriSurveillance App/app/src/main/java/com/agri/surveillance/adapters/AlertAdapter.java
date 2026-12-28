package com.agri.surveillance.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.agri.surveillance.R;
import com.agri.surveillance.models.Alert;
import java.util.List;

public class AlertAdapter extends RecyclerView.Adapter<AlertAdapter.AlertViewHolder> {

    Context context;
    List<Alert> alertList;
    OnAlertClickListener listener;

    public interface OnAlertClickListener {
        void onAlertClick(Alert alert);
    }

    public AlertAdapter(Context context, List<Alert> alertList,
                        OnAlertClickListener listener) {
        this.context = context;
        this.alertList = alertList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AlertViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_alert, parent, false);
        return new AlertViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AlertViewHolder holder, int position) {
        Alert alert = alertList.get(position);

        holder.tvAlertType.setText(alert.getType());
        holder.tvAlertTime.setText(alert.getTime());

        if ("Human".equals(alert.getType())) {
            holder.tvDot.setTextColor(
                    context.getResources().getColor(R.color.alert_human));
        } else if ("Animal".equals(alert.getType())) {
            holder.tvDot.setTextColor(
                    context.getResources().getColor(R.color.alert_animal));
        } else {
            holder.tvDot.setTextColor(
                    context.getResources().getColor(R.color.alert_clear));
        }

        holder.itemView.setOnClickListener(v -> listener.onAlertClick(alert));
    }

    @Override
    public int getItemCount() { return alertList.size(); }

    public static class AlertViewHolder extends RecyclerView.ViewHolder {
        TextView tvDot, tvAlertType, tvAlertTime;

        public AlertViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDot = itemView.findViewById(R.id.tvDot);
            tvAlertType = itemView.findViewById(R.id.tvAlertType);
            tvAlertTime = itemView.findViewById(R.id.tvAlertTime);
        }
    }
}