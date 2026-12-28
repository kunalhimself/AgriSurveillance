package com.agri.surveillance.activities;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.agri.surveillance.R;
import com.agri.surveillance.adapters.TeamAdapter;
import com.agri.surveillance.models.TeamMember;
import java.util.ArrayList;
import java.util.List;
import androidx.recyclerview.widget.LinearLayoutManager;

public class OurTeamActivity extends AppCompatActivity {

    RecyclerView rvTeam;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_our_team);

        Toolbar toolbar = findViewById(R.id.toolbarTeam);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Our Team");
        toolbar.setNavigationOnClickListener(v -> finish());

        rvTeam = findViewById(R.id.rvTeam);
        rvTeam.setLayoutManager(new LinearLayoutManager(this));

        List<TeamMember> team = new ArrayList<>();

        team.add(new TeamMember(
                "Project Guide",
                "Ms. Pooja Pondkule",
                "Project Guide — Computer Science",
                "Ms. Pondkule provided exceptional academic guidance throughout the development of this project. Her expertise in AI and IoT-based systems helped shape the core architecture of our surveillance solution. She consistently encouraged the team to explore practical implementations of machine learning in real-world agricultural scenarios. Her constructive feedback on system design, algorithm selection, and prototype testing was invaluable. She ensured the project remained aligned with current industry standards while maintaining academic rigor.",
                R.drawable.photo_pooja
        ));

        team.add(new TeamMember(
                "AI & ML Developer",
                "Mr. Vighnesh Nawadkar",
                "Python & Machine Learning Engineer",
                "Developed the AI detection pipeline using YOLOv5 and Python. Built the Flask-based backend server that processes camera frames in real time. Integrated OpenCV for image preprocessing and implemented the human vs animal classification logic. Responsible for model training, optimization and server-side alert management.",
                R.drawable.photo_vighnesh
        ));

        team.add(new TeamMember(
                "Database Engineer",
                "Ms. Shreya Ingawale",
                "Firebase & Database Architect",
                "Designed and managed the Firebase Firestore database structure for the project. Handled all data modeling including alert logs, user profiles and system settings. Implemented real-time data sync between the server and Android app. Ensured data security rules and optimized database queries for fast response.",
                R.drawable.photo_shreya
        ));

        team.add(new TeamMember(
                "IoT & Hardware Lead",
                "Ms. Krupa Vinchu",
                "Embedded Systems & IoT Engineer",
                "Led the hardware integration of the prototype including ESP32-CAM setup, wiring of the active buzzer and ultrasonic sensor on breadboard. Programmed the ESP32 firmware in Arduino C++ to communicate with the Flask server. Built the cardboard farm model and ensured all hardware components functioned reliably during demo.",
                R.drawable.photo_krupa
        ));

        team.add(new TeamMember(
                "Android Developer",
                "Mr. Kunal Molawade",
                "Android Application Developer",
                "Designed and developed the complete Android application in Java using Android Studio. Built all screens including Login, Register, Dashboard, Alerts, History, Profile, Settings and Our Team. Integrated Firebase Authentication and Firestore for real-time data. Implemented the siren toggle logic, alert notification flow and live snapshot display.",
                R.drawable.photo_kunal
        ));

        TeamAdapter adapter = new TeamAdapter(this, team);
        rvTeam.setAdapter(adapter);
    }
}