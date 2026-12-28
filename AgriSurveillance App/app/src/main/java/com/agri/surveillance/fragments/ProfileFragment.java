package com.agri.surveillance.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.agri.surveillance.R;
import com.agri.surveillance.activities.LoginActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileFragment extends Fragment {

    TextView tvProfileName, tvProfileFarm, tvProfileEmail,
            tvProfileEmailRow, tvProfileFarmRow, tvTotalAlerts;
    Button btnLogout;
    FirebaseAuth mAuth;
    FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        tvProfileName = view.findViewById(R.id.tvProfileName);
        tvProfileFarm = view.findViewById(R.id.tvProfileFarm);
        tvProfileEmail = view.findViewById(R.id.tvProfileEmail);
        tvProfileEmailRow = view.findViewById(R.id.tvProfileEmailRow);
        tvProfileFarmRow = view.findViewById(R.id.tvProfileFarmRow);
        tvTotalAlerts = view.findViewById(R.id.tvTotalAlerts);
        btnLogout = view.findViewById(R.id.btnLogout);

        loadUserData();
        loadTotalAlerts();

        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            intent.putExtra("auto_login", false);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                    | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        return view;
    }

    private void loadUserData() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) return;

        String uid = user.getUid();
        String email = user.getEmail();

        tvProfileEmail.setText(email);
        tvProfileEmailRow.setText(email);

        db.collection("users").document(uid).get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        String name = snapshot.getString("name");
                        String farm = snapshot.getString("farmLocation");

                        tvProfileName.setText(name != null ? name : "Farmer");
                        tvProfileFarm.setText(farm != null ? farm : "Farm Location");
                        tvProfileFarmRow.setText(farm != null ? farm : "Farm Location");
                    }
                });
    }

    private void loadTotalAlerts() {
        String uid = mAuth.getCurrentUser().getUid();
        db.collection("users")
                .document(uid)
                .collection("alerts")
                .get()
                .addOnSuccessListener(snapshots -> {
                    int total = snapshots.size();
                    tvTotalAlerts.setText("Total Alerts: " + total);
                });
    }
}