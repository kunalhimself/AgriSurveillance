package com.agri.surveillance.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;
import com.agri.surveillance.R;
import com.agri.surveillance.activities.AlertCallActivity;
import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;

public class HomeFragment extends Fragment {

    TextView tvStatus, tvThreatLevel, tvLastAlertType,
            tvLastAlertTime, tvAlertDot, tvLastActivity, tvNoSnapshot;
    SwitchCompat switchArm;
    ImageView ivSnapshot;

    FirebaseFirestore db;
    FirebaseAuth mAuth;
    ListenerRegistration alertListener;
    ListenerRegistration armListener;

    // Set to current time when fragment starts
    // Only alerts AFTER this time will trigger popup
    private long fragmentStartTime = 0;
    private long lastTriggeredTimestamp = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        db = FirebaseFirestore.getInstance();
//        mAuth = FirebaseAuth.getInstance();
        mAuth = com.google.firebase.auth.FirebaseAuth.getInstance();

        // Record when this fragment started
        fragmentStartTime = System.currentTimeMillis() / 1000;

        tvStatus = view.findViewById(R.id.tvStatus);
        tvThreatLevel = view.findViewById(R.id.tvThreatLevel);
        tvLastAlertType = view.findViewById(R.id.tvLastAlertType);
        tvLastAlertTime = view.findViewById(R.id.tvLastAlertTime);
        tvAlertDot = view.findViewById(R.id.tvAlertDot);
        tvLastActivity = view.findViewById(R.id.tvLastActivity);
        tvNoSnapshot = view.findViewById(R.id.tvNoSnapshot);
        ivSnapshot = view.findViewById(R.id.ivSnapshot);
        switchArm = view.findViewById(R.id.switchArm);

        loadArmState();
        listenForAlerts();

        switchArm.setOnCheckedChangeListener((buttonView, isChecked) -> {
            saveArmState(isChecked);
            updateStatusUI(isChecked);
        });

        return view;
    }

    private void listenForAlerts() {
        alertListener = db.collection("users")
                .document(mAuth.getCurrentUser().getUid())
                .collection("alerts")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(1)
                .addSnapshotListener((snapshots, e) -> {
                    if (snapshots == null || snapshots.isEmpty()) return;

                    com.google.firebase.firestore.DocumentSnapshot doc =
                            snapshots.getDocuments().get(0);

                    String type = doc.getString("type");
                    String time = doc.getString("time");
                    String snapUrl = doc.getString("snapshotUrl");
                    Long timestamp = doc.getLong("timestamp");

                    if (timestamp == null) return;

                    // Update UI always
                    updateAlertUI(type, time, snapUrl);

                    // Only trigger popup for NEW alerts
                    // Alert must be after fragment start AND not already triggered
                    if (timestamp > fragmentStartTime
                            && timestamp > lastTriggeredTimestamp
                            && switchArm.isChecked()
                            && ("Human".equals(type) || "Animal".equals(type))) {

                        lastTriggeredTimestamp = timestamp;
                        Log.d("HomeFragment", "🚨 New alert triggering: " + type);

                        // Small delay to ensure UI is ready
                        new android.os.Handler().postDelayed(() -> {
                            Intent intent = new Intent(getContext(),
                                    AlertCallActivity.class);
                            intent.putExtra("type", type);
                            intent.putExtra("snapshotUrl", snapUrl);
                            intent.putExtra("time", time);
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                                    | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                            startActivity(intent);
                        }, 500);
                    }
                });
    }

    private void updateAlertUI(String type, String time, String snapUrl) {
        if (time != null) {
            tvLastActivity.setText("Last Activity: " + type + " - " + time);
            tvLastAlertTime.setText(time);
        }

        if (snapUrl != null && !snapUrl.isEmpty()) {
            tvNoSnapshot.setVisibility(View.GONE);
            Glide.with(this)
                    .load(snapUrl)
                    .placeholder(android.R.color.darker_gray)
                    .into(ivSnapshot);
        }

        if ("Human".equals(type)) {
            tvLastAlertType.setText("🔴 Human Detected");
            tvAlertDot.setTextColor(getResources().getColor(R.color.alert_human));
            tvThreatLevel.setText("● THREAT DETECTED");
            tvThreatLevel.setTextColor(getResources().getColor(R.color.alert_human));
        } else if ("Animal".equals(type)) {
            tvLastAlertType.setText("🟡 Animal Detected");
            tvAlertDot.setTextColor(getResources().getColor(R.color.alert_animal));
            tvThreatLevel.setText("● CAUTION");
            tvThreatLevel.setTextColor(getResources().getColor(R.color.alert_animal));
        }
    }

    private void loadArmState() {
        String uid = mAuth.getCurrentUser().getUid();
        DocumentReference ref = db.collection("users").document(uid);
        armListener = ref.addSnapshotListener((snapshot, e) -> {
            if (snapshot != null && snapshot.exists()) {
                Boolean armed = snapshot.getBoolean("armed");
                if (armed != null) {
                    switchArm.setOnCheckedChangeListener(null);
                    switchArm.setChecked(armed);
                    updateStatusUI(armed);
                    switchArm.setOnCheckedChangeListener((btn, isChecked) -> {
                        saveArmState(isChecked);
                        updateStatusUI(isChecked);
                    });
                }
            }
        });
    }

    private void saveArmState(boolean armed) {
        String uid = mAuth.getCurrentUser().getUid();
        db.collection("users").document(uid).update("armed", armed);
    }

    private void updateStatusUI(boolean armed) {
        if (armed) {
            tvStatus.setText("● ARMED");
            tvStatus.setTextColor(getResources().getColor(R.color.alert_clear));
        } else {
            tvStatus.setText("● DISARMED");
            tvStatus.setTextColor(getResources().getColor(R.color.alert_human));
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (alertListener != null) alertListener.remove();
        if (armListener != null) armListener.remove();
    }
}