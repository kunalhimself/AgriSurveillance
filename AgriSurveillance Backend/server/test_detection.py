import os
import cv2
import requests

SERVER_URL = os.getenv("SERVER_BASE_URL", "http://localhost:5000") + "/detect"

print("Opening webcam for testing")
cap = cv2.VideoCapture(0)   

if not cap.isOpened():
    print("Could not open webcam")
    exit()

print("Webcam opened")
print("Press SPACE to capture and detect and Press Q to quit")

while True:
    ret, frame = cap.read()
    if not ret:
        break

    cv2.imshow("Agri Surveillance - Test Feed", frame)

    key = cv2.waitKey(1) & 0xFF

    if key == ord(' '):
        print("Capturing frame and sending to server")
        _, img_encoded = cv2.imencode('.jpg', frame)
        img_bytes = img_encoded.tobytes()

        try:
            response = requests.post(
                SERVER_URL,
                files={"image": ("frame.jpg", img_bytes, "image/jpeg")}
            )
            result = response.json()
            detection = result.get("detection", "Unknown")
            print(f"Detection: {detection}")

            # Show result on screen
            color = (0, 255, 0)
            if detection == "Human":
                color = (0, 0, 255)
            elif detection == "Animal":
                color = (0, 165, 255)

            cv2.putText(frame, f"Detected: {detection}",
                       (10, 30), cv2.FONT_HERSHEY_SIMPLEX,
                       1, color, 2)
            cv2.imshow("Agri Surveillance - Test Feed", frame)
            cv2.waitKey(2000)

        except Exception as e:
            print(f"Error: {e}")

    elif key == ord('q'):
        break

cap.release()
cv2.destroyAllWindows()