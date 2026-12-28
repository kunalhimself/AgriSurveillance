import os
from flask import Flask, request, jsonify, send_from_directory
from detector import detect_from_frame, save_snapshot
from firebase_manager import save_alert, SERVER_BASE_URL
import cv2
import numpy as np
from datetime import datetime

SERVER_IP = SERVER_BASE_URL.split("://")[-1].split(":")[0]
SERVER_PORT = int(SERVER_BASE_URL.rsplit(":", 1)[-1])

app = Flask(__name__)

latest_alert = {
    "type": "Clear",
    "snapshotUrl": "",
    "time": "",
    "timestamp": "0"
}

@app.route("/")
def home():
    return jsonify({"status": "Agri Surveillance Server Running"})

@app.route("/latest_alert")
def get_latest_alert():
    return jsonify(latest_alert)

@app.route("/detect", methods=["POST"])
def detect():
    if "image" not in request.files:
        return jsonify({"error": "No image"}), 400

    file = request.files["image"]
    img_bytes = file.read()
    np_arr = np.frombuffer(img_bytes, np.uint8)
    frame = cv2.imdecode(np_arr, cv2.IMREAD_COLOR)

    if frame is None:
        return jsonify({"error": "Invalid image"}), 400

    detection = detect_from_frame(frame)
    print(f"[Server] Detection: {detection}")

    snap_url = ""

    if detection in ["Human", "Animal"]:
        snapshot_path = save_snapshot(frame, detection)
        alert_saved = save_alert(detection, snapshot_path)

        if alert_saved:
            filename_only = os.path.basename(snapshot_path)
            snap_url = f"{SERVER_BASE_URL}/snapshots/{filename_only}"
            now_str = datetime.now().strftime("%I:%M %p")

            latest_alert["type"] = detection
            latest_alert["snapshotUrl"] = snap_url
            latest_alert["time"] = now_str
            latest_alert["timestamp"] = str(int(datetime.now().timestamp()))

            print(f"[Server] Alert ready: {detection}")
        else:
            print("[Server] Alert skipped — system disarmed")

        filename_only = snapshot_path.replace(
            "snapshots/", "").replace("snapshots\\", "")
        snap_url = f"http://{SERVER_IP}:{SERVER_PORT}/snapshots/{filename_only}"
        now_str = datetime.now().strftime("%I:%M %p")

        latest_alert["type"] = detection
        latest_alert["snapshotUrl"] = snap_url
        latest_alert["time"] = now_str
        latest_alert["timestamp"] = str(int(datetime.now().timestamp()))

        print(f"[Server] Alert ready: {detection}")

    return jsonify({"detection": detection, "snapshot": snap_url})

@app.route("/snapshots/<filename>")
def get_snapshot(filename):
    return send_from_directory(
        os.path.join(os.path.dirname(os.path.abspath(__file__)), "snapshots"),
        filename
    )

@app.route("/status")
def status():
    return jsonify({"status": "online"})

@app.route("/command", methods=["POST"])
def command():
    data = request.get_json()
    cmd = data.get("command", "")
    print(f"[Server] Command: {cmd}")
    return jsonify({"status": "ok", "command": cmd})

if __name__ == "__main__":
    print("Agri Surveillance Server Starting...")
    print("http://0.0.0.0:5000")
    app.run(host="0.0.0.0", port=5000, debug=False)