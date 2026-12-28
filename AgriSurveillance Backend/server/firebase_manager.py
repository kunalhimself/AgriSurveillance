
import os
import firebase_admin
from firebase_admin import credentials, firestore
from datetime import datetime

BASE_DIR = os.path.dirname(os.path.abspath(__file__))
CREDENTIALS_PATH = os.path.join(BASE_DIR, "serviceAccountKey.json")

SERVER_BASE_URL = os.getenv(
    "SERVER_BASE_URL",
    "http://192.168.43.201:5000"
)

cred = credentials.Certificate(CREDENTIALS_PATH)
firebase_admin.initialize_app(cred)
db = firestore.client()


def is_any_user_armed():
    """Check if at least one user has system armed"""
    users = db.collection("users").stream()

    for user in users:
        data = user.to_dict()
        armed = data.get("armed", True)

        if armed:
            return True

    return False


def save_alert(detection_type, snapshot_filename):
    """Save alert ONLY if at least one user is armed"""

    if not is_any_user_armed():
        print("[Firebase] System DISARMED — alert NOT saved")
        return False

    now = datetime.now()
    time_str = now.strftime("%I:%M %p")
    date_str = now.strftime("%d %b %Y")
    timestamp = int(now.timestamp())

    filename_only = os.path.basename(snapshot_filename)
    snapshot_url = f"{SERVER_BASE_URL}/snapshots/{filename_only}"

    alert_data = {
        "type": detection_type,
        "time": time_str,
        "date": date_str,
        "timestamp": timestamp,
        "snapshotUrl": snapshot_url
    }

    print(f"[Firebase] Snapshot URL: {snapshot_url}")

    users = db.collection("users").stream()
    count = 0

    for user in users:
        data = user.to_dict()

        if data.get("armed", True):
            db.collection("users").document(user.id)\
                .collection("alerts").add(alert_data)
            count += 1

    print(f"[Firebase] Alert saved for {count} armed user(s): {detection_type}")
    return True


def get_arm_state(uid):
    doc = db.collection("users").document(uid).get()

    if doc.exists:
        return doc.to_dict().get("armed", True)

    return True
