from ultralytics import YOLO
import cv2
import os
from datetime import datetime

# Load YOLOv5 model — downloads automatically first time
BASE_DIR = os.path.dirname(os.path.abspath(__file__))
MODEL_PATH = os.path.join(BASE_DIR, "yolov8n.pt")

model = YOLO(MODEL_PATH)

# Classes we care about
HUMAN_CLASSES = ["person"]
ANIMAL_CLASSES = ["cat", "dog", "cow", "horse", "sheep",
                  "elephant", "bear", "zebra", "giraffe", "bird"]

def detect_from_frame(frame):
    """
    Run detection on a single frame
    Returns: 'Human', 'Animal', or 'Clear'
    """
    results = model(frame, verbose=False)

    detected_humans = []
    detected_animals = []

    for result in results:
        for box in result.boxes:
            class_id = int(box.cls[0])
            class_name = model.names[class_id]
            confidence = float(box.conf[0])

            if confidence < 0.5:
                continue

            if class_name in HUMAN_CLASSES:
                detected_humans.append(class_name)
            elif class_name in ANIMAL_CLASSES:
                detected_animals.append(class_name)

    if detected_humans:
        return "Human"
    elif detected_animals:
        return "Animal"
    else:
        return "Clear"

def save_snapshot(frame, detection_type):
    """Save frame as snapshot image"""
    os.makedirs("snapshots", exist_ok=True)
    timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")
    filename = f"snapshots/{detection_type}_{timestamp}.jpg"
    cv2.imwrite(filename, frame)
    print(f"[Detector] Snapshot saved: {filename}")
    return filename