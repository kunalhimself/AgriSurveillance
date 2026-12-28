# AgriSurveillance – Smart Farm Security System

AgriSurveillance is an Android-based smart farm surveillance system designed to protect agricultural fields from unauthorized human and animal intrusion.

The system monitors farm boundaries using camera-based surveillance and YOLO object detection. Whenever a human or animal enters the monitored farm area, the system detects the intrusion and immediately sends a real-time alert to the farmer's mobile application along with a captured snapshot of the detected activity.

Farmers can also create their profiles through the Android application.

## Key Features

- **Human & Animal Detection:** Detects humans and animals entering the farm boundary using YOLO object detection.
- **Real-Time Alerts:** Sends immediate intrusion notifications to the farmer's mobile application.
- **Snapshot Capture:** Captures and shares images of detected intrusions.
- **Farmer Profiles:** Allows farmers to create profiles within the Android application.
- **Smart Surveillance:** Combines camera monitoring, computer vision and mobile notifications.

## Project Structure

```text
AgriSurveillance/
│
├── AgriSurveillance App/
│   └── Android Application
│
├── AgriSurveillance Backend/
│   ├── server/
│   │   ├── app.py
│   │   ├── detector.py
│   │   ├── firebase_manager.py
│   │   └── ...
│   ├── yolov8n.pt
│   └── requirements.txt
│
├── README.md
└── .gitignore
```

## Technologies Used

**Mobile Application**
- Android Development

**Backend**
- Python
- Flask
- OpenCV
- YOLOv8 (Ultralytics)
- NumPy

**Cloud & Notifications**
- Firebase
- Firebase Admin SDK

## Project Workflow

1. The camera monitors the farm area.
2. YOLO detects humans and animals in the camera feed.
3. The system checks for intrusion into the monitored farm boundary.
4. When an intrusion is detected, the backend processes the event.
5. An alert and captured snapshot are sent to the farmer's mobile application through Firebase.

## Project Status

This repository contains the Android application and Python backend source code for the AgriSurveillance project. It is published for project demonstration, portfolio and code reference purposes.

## Security Note

Firebase service account credentials and other private configuration files are not included in this repository.

## Author

Developed as an agricultural security and smart surveillance project.