package com.agri.surveillance.fragments;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.agri.surveillance.R;
import com.agri.surveillance.adapters.HistoryAdapter;
import com.agri.surveillance.models.Alert;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import java.util.ArrayList;
import java.util.List;
import com.bumptech.glide.Glide;
import android.widget.ImageView;

public class HistoryFragment extends Fragment {

    RecyclerView rvHistory;
    TextView tvEmptyHistory, btnFilterAll, btnFilterHuman, btnFilterAnimal;

    FirebaseFirestore db;
    ListenerRegistration historyListener;
    List<Alert> allAlerts = new ArrayList<>();
    List<Alert> filteredAlerts = new ArrayList<>();
    HistoryAdapter adapter;
    String currentFilter = "All";
    com.google.firebase.auth.FirebaseAuth mAuth;



    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_history, container, false);

        db = FirebaseFirestore.getInstance();
        mAuth = com.google.firebase.auth.FirebaseAuth.getInstance();

        rvHistory = view.findViewById(R.id.rvHistory);
        tvEmptyHistory = view.findViewById(R.id.tvEmptyHistory);
        btnFilterAll = view.findViewById(R.id.btnFilterAll);
        btnFilterHuman = view.findViewById(R.id.btnFilterHuman);
        btnFilterAnimal = view.findViewById(R.id.btnFilterAnimal);

        adapter = new HistoryAdapter(getContext(), filteredAlerts,
                this::showSnapshotDialog);

        TextView btnDeleteAll = view.findViewById(R.id.btnDeleteAll);
        btnDeleteAll.setOnClickListener(v -> showDeleteConfirmDialog());

        rvHistory.setLayoutManager(new LinearLayoutManager(getContext()));
        rvHistory.setAdapter(adapter);

        btnFilterAll.setOnClickListener(v -> applyFilter("All"));
        btnFilterHuman.setOnClickListener(v -> applyFilter("Human"));
        btnFilterAnimal.setOnClickListener(v -> applyFilter("Animal"));

        loadHistory();

        return view;
    }

    private void loadHistory() {
        historyListener = db.collection("users")
                .document(mAuth.getCurrentUser().getUid())
                .collection("alerts")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshots, e) -> {
                    if (snapshots == null) return;

                    allAlerts.clear();
                    for (com.google.firebase.firestore.DocumentSnapshot doc
                            : snapshots.getDocuments()) {
                        Alert alert = new Alert(
                                doc.getId(),
                                doc.getString("type"),
                                doc.getString("time"),
                                doc.getString("date"),
                                doc.getString("snapshotUrl"),
                                doc.getLong("timestamp") != null
                                        ? doc.getLong("timestamp") : 0
                        );
                        allAlerts.add(alert);
                    }
                    applyFilter(currentFilter);
                });
    }

    private void applyFilter(String filter) {
        currentFilter = filter;
        filteredAlerts.clear();

        for (Alert alert : allAlerts) {
            if (filter.equals("All") || filter.equals(alert.getType())) {
                filteredAlerts.add(alert);
            }
        }

        adapter.notifyDataSetChanged();

        if (filteredAlerts.isEmpty()) {
            tvEmptyHistory.setVisibility(View.VISIBLE);
            rvHistory.setVisibility(View.GONE);
        } else {
            tvEmptyHistory.setVisibility(View.GONE);
            rvHistory.setVisibility(View.VISIBLE);
        }

        // Reset all buttons first
        btnFilterAll.setBackgroundResource(R.drawable.card_background);
        btnFilterHuman.setBackgroundResource(R.drawable.card_background);
        btnFilterAnimal.setBackgroundResource(R.drawable.card_background);

        // Apply selected filter color — forced hex colors ignore dark theme
        if (filter.equals("All")) {
            btnFilterAll.setBackgroundResource(R.drawable.button_green);
        } else if (filter.equals("Human")) {
            btnFilterHuman.setBackgroundResource(R.drawable.button_red);
        } else if (filter.equals("Animal")) {
            // Force yellow directly — bypasses dark theme override
            android.graphics.drawable.GradientDrawable shape =
                    new android.graphics.drawable.GradientDrawable();
            shape.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
            shape.setColor(android.graphics.Color.parseColor("#FFC107"));
            shape.setCornerRadius(25f);
            btnFilterAnimal.setBackground(shape);
        }
    }

    private void showSnapshotDialog(Alert alert) {
        Dialog dialog = new Dialog(getContext());
        dialog.setContentView(R.layout.dialog_snapshot);
        dialog.getWindow().setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        TextView tvDialogTitle = dialog.findViewById(R.id.tvDialogTitle);
        TextView tvDialogTime = dialog.findViewById(R.id.tvDialogTime);
        Button btnClose = dialog.findViewById(R.id.btnDialogClose);

        ImageView ivDialogSnapshot = dialog.findViewById(R.id.ivDialogSnapshot);
        if (alert.getSnapshotUrl() != null && !alert.getSnapshotUrl().isEmpty()) {
            Glide.with(this)
                    .load(alert.getSnapshotUrl())
                    .placeholder(android.R.color.black)
                    .into(ivDialogSnapshot);
        }

        if ("Human".equals(alert.getType())) {
            tvDialogTitle.setText("🔴 Human Detected");
        } else {
            tvDialogTitle.setText("🟡 Animal Detected");
        }

        tvDialogTime.setText(alert.getTime() + " — " + alert.getDate());
        btnClose.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (historyListener != null) historyListener.remove();
    }

    private void showDeleteConfirmDialog() {
        new androidx.appcompat.app.AlertDialog.Builder(getContext())
                .setTitle("Delete All History")
                .setMessage("Are you sure you want to delete all alert history? This cannot be undone.")
                .setPositiveButton("Delete All", (dialog, which) -> deleteAllHistory())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteAllHistory() {
        db.collection("users")
                .document(mAuth.getCurrentUser().getUid())
                .collection("alerts").get()
                .addOnSuccessListener(snapshots -> {
                    com.google.firebase.firestore.WriteBatch batch =
                            db.batch();
                    for (com.google.firebase.firestore.DocumentSnapshot doc
                            : snapshots.getDocuments()) {
                        batch.delete(doc.getReference());
                    }
                    batch.commit()
                            .addOnSuccessListener(unused -> {
                                allAlerts.clear();
                                filteredAlerts.clear();
                                adapter.notifyDataSetChanged();
                                tvEmptyHistory.setVisibility(View.VISIBLE);
                                rvHistory.setVisibility(View.GONE);
                                android.widget.Toast.makeText(getContext(),
                                        "History deleted",
                                        android.widget.Toast.LENGTH_SHORT).show();
                            })
                            .addOnFailureListener(e ->
                                    android.widget.Toast.makeText(getContext(),
                                            "Failed to delete",
                                            android.widget.Toast.LENGTH_SHORT).show());
                });
    }
}