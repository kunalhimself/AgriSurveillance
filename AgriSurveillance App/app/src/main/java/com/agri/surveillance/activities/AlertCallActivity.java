package com.agri.surveillance.activities;

import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.agri.surveillance.R;
import com.bumptech.glide.Glide;

public class AlertCallActivity extends AppCompatActivity {

    TextView tvAlertType, tvAlertTime, tvAlertEmoji;
    ImageView ivAlertSnapshot;
    Button btnStopSiren, btnDismiss;
    Vibrator vibrator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Show over lock screen
        getWindow().addFlags(
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON |
                        WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD |
                        WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED |
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
        );

        setContentView(R.layout.activity_alert_call);

        tvAlertType = findViewById(R.id.tvAlertType);
        tvAlertTime = findViewById(R.id.tvAlertTime);
        tvAlertEmoji = findViewById(R.id.tvAlertEmoji);
        ivAlertSnapshot = findViewById(R.id.ivAlertSnapshot);
        btnStopSiren = findViewById(R.id.btnStopSiren);
        btnDismiss = findViewById(R.id.btnDismiss);

//        String type = getIntent().getStringExtra("type");
//        String snapshotUrl = getIntent().getStringExtra("snapshotUrl");
//        String time = getIntent().getStringExtra("time");

        String type = getIntent().getStringExtra("type");
        String snapshotUrl = getIntent().getStringExtra("snapshotUrl");
        String time = getIntent().getStringExtra("time");

// Debug log
        android.util.Log.d("AlertCall", "Type: " + type);
        android.util.Log.d("AlertCall", "URL: " + snapshotUrl);
        android.util.Log.d("AlertCall", "Time: " + time);

        // Vibrate phone
        vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        if (vibrator != null) {
            long[] pattern = {0, 500, 200, 500, 200, 500};
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(pattern, 0));
            } else {
                vibrator.vibrate(pattern, 0);
            }
        }

        // Set UI based on detection type
        if ("Human".equals(type)) {
            tvAlertEmoji.setText("👤");
            tvAlertType.setText("HUMAN DETECTED");
            tvAlertType.setTextColor(getResources().getColor(R.color.alert_human));
            btnStopSiren.setText("START SIREN");
            btnStopSiren.setBackgroundResource(R.drawable.button_green);
        } else if ("Animal".equals(type)) {
            tvAlertEmoji.setText("🐄");
            tvAlertType.setText("ANIMAL DETECTED");
            tvAlertType.setTextColor(getResources().getColor(R.color.alert_animal));
            btnStopSiren.setText("STOP SIREN");
            btnStopSiren.setBackgroundResource(R.drawable.button_red);
        }

        tvAlertTime.setText("Detected at: " + time);

        // Load snapshot
        if (snapshotUrl != null && !snapshotUrl.isEmpty()) {
            android.util.Log.d("AlertCall", "Loading snapshot: " + snapshotUrl);
            Glide.with(this)
                    .load(snapshotUrl)
                    .timeout(10000)
                    .placeholder(android.R.color.black)
                    .error(android.R.color.darker_gray)
                    .into(ivAlertSnapshot);
        } else {
            android.util.Log.d("AlertCall", "No snapshot URL received");
        }

        // Siren toggle
        final boolean[] sirenOn = {"Animal".equals(type)};
        btnStopSiren.setOnClickListener(v -> {
            sirenOn[0] = !sirenOn[0];
            if (sirenOn[0]) {
                btnStopSiren.setText("STOP SIREN");
                btnStopSiren.setBackgroundResource(R.drawable.button_red);
                sendSirenCommand("BUZZER_ON");
            } else {
                btnStopSiren.setText("START SIREN");
                btnStopSiren.setBackgroundResource(R.drawable.button_green);
                sendSirenCommand("BUZZER_OFF");
            }
        });

        btnDismiss.setOnClickListener(v -> {
            stopVibration();
            finish();
        });
    }

    private void sendSirenCommand(String command) {
        com.agri.surveillance.network.ApiService apiService =
                com.agri.surveillance.network.ApiClient.getClient()
                        .create(com.agri.surveillance.network.ApiService.class);

        java.util.Map<String, String> body = new java.util.HashMap<>();
        body.put("command", command);

        apiService.sendCommand(body).enqueue(
                new retrofit2.Callback<java.util.Map<String, String>>() {
                    @Override
                    public void onResponse(retrofit2.Call<java.util.Map<String, String>> call,
                                           retrofit2.Response<java.util.Map<String, String>> response) {
                        android.util.Log.d("Siren", "Command sent: " + command);
                    }
                    @Override
                    public void onFailure(retrofit2.Call<java.util.Map<String, String>> call,
                                          Throwable t) {
                        android.util.Log.e("Siren", "Failed: " + t.getMessage());
                    }
                });
    }

    private void stopVibration() {
        if (vibrator != null) vibrator.cancel();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopVibration();
    }
}