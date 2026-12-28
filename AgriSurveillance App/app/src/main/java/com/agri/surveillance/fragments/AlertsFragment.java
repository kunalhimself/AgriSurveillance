package com.agri.surveillance.fragments;


import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.agri.surveillance.R;
import com.agri.surveillance.adapters.AlertAdapter;
import com.agri.surveillance.models.Alert;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import java.util.ArrayList;
import java.util.List;
import com.bumptech.glide.Glide;

public class AlertsFragment extends Fragment {

    LinearLayout layoutSecured, layoutAlerts;
    TextView tvLastCheck, tvLatestAlertTitle, tvAlertTime, tvNoSnapshotAlert;
    ImageView ivAlertSnapshot;
    Button btnSiren;
    RecyclerView rvAlerts;

    FirebaseFirestore db;
    ListenerRegistration alertListener;
    List<Alert> alertList = new ArrayList<>();
    AlertAdapter adapter;

    boolean sirenOn = false;
    com.google.firebase.auth.FirebaseAuth mAuth;


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_alerts, container, false);

        db = FirebaseFirestore.getInstance();
        mAuth = com.google.firebase.auth.FirebaseAuth.getInstance();

        layoutSecured = view.findViewById(R.id.layoutSecured);
        layoutAlerts = view.findViewById(R.id.layoutAlerts);
        tvLastCheck = view.findViewById(R.id.tvLastCheck);
        tvLatestAlertTitle = view.findViewById(R.id.tvLatestAlertTitle);
        tvAlertTime = view.findViewById(R.id.tvAlertTime);
        tvNoSnapshotAlert = view.findViewById(R.id.tvNoSnapshotAlert);
        ivAlertSnapshot = view.findViewById(R.id.ivAlertSnapshot);
        btnSiren = view.findViewById(R.id.btnSiren);
        rvAlerts = view.findViewById(R.id.rvAlerts);

        adapter = new AlertAdapter(getContext(), alertList, alert ->
                Toast.makeText(getContext(),
                        "Alert: " + alert.getType() + " at " + alert.getTime(),
                        Toast.LENGTH_SHORT).show()
        );
        rvAlerts.setLayoutManager(new LinearLayoutManager(getContext()));
        rvAlerts.setAdapter(adapter);

        btnSiren.setOnClickListener(v -> toggleSiren());

        listenForAlerts();

        return view;
    }

    private void listenForAlerts() {
        alertListener = db.collection("users")
                .document(mAuth.getCurrentUser().getUid())
                .collection("alerts")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(10)
                .addSnapshotListener((snapshots, e) -> {
                    if (snapshots == null || snapshots.isEmpty()) {
                        showSecuredState();
                        return;
                    }

                    alertList.clear();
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
                        alertList.add(alert);
                    }
                    adapter.notifyDataSetChanged();

                    // Show latest alert
                    Alert latest = alertList.get(0);
                    showAlertState(latest);
                });
    }

    private void showSecuredState() {
        layoutSecured.setVisibility(View.VISIBLE);
        layoutAlerts.setVisibility(View.GONE);
        String time = new java.text.SimpleDateFormat("hh:mm a",
                java.util.Locale.getDefault())
                .format(new java.util.Date());
        tvLastCheck.setText("Last check: " + time);
    }

    private void showAlertState(Alert latest) {
        layoutSecured.setVisibility(View.GONE);
        layoutAlerts.setVisibility(View.VISIBLE);

        tvAlertTime.setText("Time: " + latest.getTime());

        // Load snapshot if URL exists
        if (latest.getSnapshotUrl() != null && !latest.getSnapshotUrl().isEmpty()) {
            tvNoSnapshotAlert.setVisibility(View.GONE);
            Glide.with(this)
                    .load(latest.getSnapshotUrl())
                    .placeholder(android.R.color.black)
                    .error(android.R.color.black)
                    .into(ivAlertSnapshot);
        } else {
            tvNoSnapshotAlert.setVisibility(View.VISIBLE);
        }

        if ("Human".equals(latest.getType())) {
            tvLatestAlertTitle.setText("👤 HUMAN DETECTED");
            sirenOn = false;
            btnSiren.setText("START SIREN");
            btnSiren.setBackgroundResource(R.drawable.button_green);
        } else if ("Animal".equals(latest.getType())) {
            tvLatestAlertTitle.setText("🐄 ANIMAL DETECTED");
            sirenOn = true;
            btnSiren.setText("STOP SIREN");
            btnSiren.setBackgroundResource(R.drawable.button_red);
        }
    }

    private void toggleSiren() {
        sirenOn = !sirenOn;
        if (sirenOn) {
            btnSiren.setText("STOP SIREN");
            btnSiren.setBackgroundResource(R.drawable.button_red);
            // TODO Phase 4: Send command to ESP32 to turn buzzer ON
            Toast.makeText(getContext(), "Siren ON", Toast.LENGTH_SHORT).show();
        } else {
            btnSiren.setText("START SIREN");
            btnSiren.setBackgroundResource(R.drawable.button_green);
            // TODO Phase 4: Send command to ESP32 to turn buzzer OFF
            Toast.makeText(getContext(), "Siren OFF", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (alertListener != null) alertListener.remove();
    }
}