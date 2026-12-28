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

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {

    Context context;
    List<Alert> alertList;
    OnHistoryClickListener listener;

    public interface OnHistoryClickListener {
        void onHistoryClick(Alert alert);
    }

    public HistoryAdapter(Context context, List<Alert> alertList,
                          OnHistoryClickListener listener) {
        this.context = context;
        this.alertList = alertList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_history, parent, false);
        return new HistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        Alert alert = alertList.get(position);

        holder.tvHistoryType.setText(alert.getType());
        holder.tvHistoryTime.setText(alert.getTime() + " — " + alert.getDate());

        if ("Human".equals(alert.getType())) {
            holder.tvHistoryDot.setTextColor(
                    context.getResources().getColor(R.color.alert_human));
        } else if ("Animal".equals(alert.getType())) {
            holder.tvHistoryDot.setTextColor(
                    context.getResources().getColor(R.color.alert_animal));
        } else {
            holder.tvHistoryDot.setTextColor(
                    context.getResources().getColor(R.color.alert_clear));
        }

        holder.itemView.setOnClickListener(v -> listener.onHistoryClick(alert));
    }

    @Override
    public int getItemCount() { return alertList.size(); }

    public static class HistoryViewHolder extends RecyclerView.ViewHolder {
        TextView tvHistoryDot, tvHistoryType, tvHistoryTime;

        public HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvHistoryDot = itemView.findViewById(R.id.tvHistoryDot);
            tvHistoryType = itemView.findViewById(R.id.tvHistoryType);
            tvHistoryTime = itemView.findViewById(R.id.tvHistoryTime);
        }
    }
}