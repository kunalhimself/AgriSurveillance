package com.agri.surveillance.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.appcompat.widget.Toolbar;
import com.agri.surveillance.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class SettingsActivity extends AppCompatActivity {

    SwitchCompat switchNotifications, switchAutoSiren, switchAlertSound;
    EditText etServerIp;
    Button btnSaveSettings;
    FirebaseFirestore db;
    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        // Back arrow
        Toolbar toolbar = findViewById(R.id.toolbarSettings);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Settings");
        toolbar.setNavigationOnClickListener(v -> finish());

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        switchNotifications = findViewById(R.id.switchNotifications);
        switchAutoSiren = findViewById(R.id.switchAutoSiren);
        switchAlertSound = findViewById(R.id.switchAlertSound);
        etServerIp = findViewById(R.id.etServerIp);
        btnSaveSettings = findViewById(R.id.btnSaveSettings);

        loadSettings();

        btnSaveSettings.setOnClickListener(v -> saveSettings());
    }

    private void loadSettings() {
        String uid = mAuth.getCurrentUser().getUid();
        db.collection("users").document(uid)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        Boolean notif = snapshot.getBoolean("notificationsEnabled");
                        Boolean siren = snapshot.getBoolean("autoSiren");
                        Boolean sound = snapshot.getBoolean("alertSound");
                        String ip = snapshot.getString("serverIp");

                        switchNotifications.setChecked(notif != null ? notif : true);
                        switchAutoSiren.setChecked(siren != null ? siren : true);
                        switchAlertSound.setChecked(sound != null ? sound : true);
                        etServerIp.setText(ip != null ? ip : "192.168.1.10");
                    }
                });
    }

    private void saveSettings() {
        String uid = mAuth.getCurrentUser().getUid();
        String serverIp = etServerIp.getText().toString().trim();

        if (serverIp.isEmpty()) {
            Toast.makeText(this, "Please enter server IP", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> settings = new HashMap<>();
        settings.put("notificationsEnabled", switchNotifications.isChecked());
        settings.put("autoSiren", switchAutoSiren.isChecked());
        settings.put("alertSound", switchAlertSound.isChecked());
        settings.put("serverIp", serverIp);

        db.collection("users").document(uid)
                .update(settings)
                .addOnSuccessListener(unused ->
                        Toast.makeText(this, "Settings saved ✅",
                                Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to save",
                                Toast.LENGTH_SHORT).show());
    }
}