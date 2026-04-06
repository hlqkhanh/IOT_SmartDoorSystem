from flask import Flask, request, Response, jsonify
from flask_cors import CORS
import cv2, smtplib, ssl, os
import face_recognition
import numpy as np
import json
from email.message import EmailMessage
import firebase_admin
from firebase_admin import credentials, firestore
import threading
import time
import requests
from datetime import datetime, timezone 
import subprocess
import face_recognition

# Initialize Firebase
cred = credentials.Certificate("FIREBASE_DATABASE_AUTHORIZE.json")
firebase_admin.initialize_app(cred)
db = firestore.client()

app = Flask(__name__)
CORS(app)

EMAIL_SENDER = 'khanhho2901@gmail.com'
EMAIL_PASSWORD = 'omzj vvbt ccdg nwxf'
EMAIL_RECEIVER = 'hlqkhanh@gmail.com'

camera = None

shared_key = {"value": None}
unlock_thread = None

ESP_IP = "192.168.95.19"

esp_status = {}  # Lưu trạng thái hiện tại của các ESP: { espId: {"online": True, "fail_count": 0} }

def monitor_esp_connectivity():
    while True:
        try:
            # 🔁 Lặp qua từng cửa thông minh để kiểm tra
            smart_doors = db.collection("SmartDoor").stream()
            for doc in smart_doors:
                door = doc.to_dict()
                esp_id = door.get("espId")
                ip_address = door.get("ipAddress")

                if not esp_id or not ip_address:
                    continue

                try:
                    resp = requests.get(f"http://{ip_address}/ping", timeout=2)
                    if resp.status_code == 200:
                        esp_status[esp_id] = {"online": True, "fail_count": 0}
                        continue
                except:
                    pass

                # Nếu không phản hồi
                prev = esp_status.get(esp_id, {"online": True, "fail_count": 0})
                fail_count = prev["fail_count"] + 1
                esp_status[esp_id] = {"online": False, "fail_count": fail_count}
                #print(f"⚠️ {esp_id} offline ({fail_count} lần)")

                # 🔥 Nếu lỗi quá 3 lần, gửi email cảnh báo
                if fail_count == 3:
                    print(f"🚨 Gửi cảnh báo vì {esp_id} mất kết nối")
                    send_email(esp_id, None, "Mất kết nối ESP")

        except Exception as e:
            print("❌ Lỗi khi kiểm tra ESP:", e)

        time.sleep(10)  # Kiểm tra mỗi 10 giây


# -------------------CAMERA--------------------------------

def start_camera_logic():
    global camera
    if camera is None or not camera.isOpened():
        camera = cv2.VideoCapture(0)
        if camera.isOpened():
            print("🎥 Camera đã bật")
            return True, "Camera started"
        else:
            return False, "Không thể bật camera"
    return True, "Camera đã mở rồi"

def stop_camera_logic():
    global camera
    if camera is not None and camera.isOpened():
        camera.release()
        camera = None
        print("🛑 Camera đã tắt")
        return True, "Camera stopped"
    return True, "Camera đã tắt rồi"

def capture_image(method="Unknown"):
    global camera
    opened_here = False

    if camera is None or not camera.isOpened():
        camera = cv2.VideoCapture(0)
        if not camera.isOpened():
            print("❌ Không thể mở camera để chụp")
            return None
        opened_here = True

    ret, frame = camera.read()
    if not ret:
        print("❌ Không thể chụp ảnh")
        if opened_here:
            camera.release()
            camera = None
        return None

    if opened_here:
        camera.release()
        camera = None

    folder = "warning"
    os.makedirs(folder, exist_ok=True)
    timestamp = datetime.now().strftime('%Y%m%d_%H%M%S')
    filename = f"warning_{method}_{timestamp}.jpg"
    filepath = os.path.join(folder, filename)
    cv2.imwrite(filepath, frame)

    try:
        dest_dir = r"C:\Users\84702\OneDrive\Máy tính\IOT102\Final_Project\com.khanhho_IOT_Web_AUTHORIZE\src\main\webapp\warning"
        os.makedirs(dest_dir, exist_ok=True)
        dest_path = os.path.join(dest_dir, filename)
        import shutil
        shutil.copy(filepath, dest_path)
    except Exception as e:
        print("❌ Lỗi khi copy ảnh sang thư mục web:", e)

    return filepath


def send_email(esp_id, image_path, method):
    try:
        # 🔍 B1: Lấy doorId từ espId
        door_docs = db.collection("SmartDoor").where("espId", "==", esp_id).stream()
        door_id = None
        for doc in door_docs:
            door_id = int(doc.id)
            break
        if door_id is None:
            print("❌ Không tìm thấy doorId với espId:", esp_id)
            return False

        # 🔍 B2: Lấy danh sách email từ UserDoor + users
        userdoor_docs = db.collection("UserDoor").where("doorId", "==", door_id).stream()
        usernames = [doc.to_dict().get("username") for doc in userdoor_docs]

        emails = []
        for username in usernames:
            user_doc = db.collection("users").document(username).get()
            if user_doc.exists:
                email = user_doc.to_dict().get("email")
                if email:
                    emails.append(email)

        if not emails:
            print("❌ Không có email nào để gửi.")
            return False

        # ✅ B3: Soạn HTML email
        img_tag = """
            <p><strong>Ảnh chụp:</strong></p>
            <img src="cid:image1" style="max-width: 500px; border: 1px solid #ccc; padding: 5px;" />
        """ if image_path else "<p><strong>Ảnh chụp:</strong> ❌ Không chụp được ảnh</p>"

        html_content = f"""
        <html>
        <body style="font-family: Arial, sans-serif; padding: 20px; background-color: #f9f9f9;">
            <h2 style="color: #d9534f;">🚨 CẢNH BÁO TRUY CẬP TRÁI PHÉP</h2>
            <p><strong>Phương pháp truy cập:</strong> {method}</p>
            <p><strong>Thời gian:</strong> {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}</p>
            <p>Hệ thống đã phát hiện một hành vi truy cập bất thường. Vui lòng kiểm tra lại ngay!</p>
            {img_tag}
            <p style="color: gray; font-size: 12px;">Email tự động từ hệ thống SmartDoor</p>
        </body>
        </html>
        """

        msg = EmailMessage()
        msg['Subject'] = f'🚨 CẢNH BÁO: Phát hiện truy cập từ {method}'
        msg['From'] = EMAIL_SENDER
        msg['To'] = ', '.join(emails)
        msg.set_content("SmartDoor Alert Notification")
        msg.add_alternative(html_content, subtype='html')

        # ✅ Đính kèm ảnh nếu có
        if image_path:
            with open(image_path, 'rb') as img:
                msg.get_payload()[1].add_related(
                    img.read(), maintype='image', subtype='jpeg', cid='image1'
                )

        # ✅ Gửi mail
        context = ssl.create_default_context()
        with smtplib.SMTP_SSL('smtp.gmail.com', 465, context=context) as smtp:
            smtp.login(EMAIL_SENDER, EMAIL_PASSWORD)
            smtp.send_message(msg)

        print("✅ Email đã gửi đến:", emails)
        return True

    except Exception as e:
        print("❌ Lỗi khi gửi email:", e)
        return False


        
def generate_frames():
    global camera
    opened_here = False

    if camera is None or not camera.isOpened():
        camera = cv2.VideoCapture(0)
        if not camera.isOpened():
            return
        opened_here = True

    try:
        while True:
            success, frame = camera.read()
            if not success:
                break
            frame = cv2.resize(frame, (640, 480))
            ret, buffer = cv2.imencode('.jpg', frame, [int(cv2.IMWRITE_JPEG_QUALITY), 50])
            frame = buffer.tobytes()
            yield (b'--frame\r\nContent-Type: image/jpeg\r\n\r\n' + frame + b'\r\n')
    except GeneratorExit:
        pass
    finally:
        if opened_here and camera is not None:
            camera.release()
            camera = None

        
@app.route('/warning')
def receive_warning():
    esp_id = request.args.get('espId', '')
    method = request.args.get('method', 'Unknown')
    name = request.args.get('name', '')

    image_path = capture_image(method)
    try:
        send_email(esp_id, image_path, method)
    except Exception as e:
        print("❌ Gửi mail thất bại:", e)

    success = write_access_log(esp_id, "WARNING", method, name, image_path)
    return (f"✅ Đã xử lý WARNING - method={method}, name={name}", 200) if success else (f"❌ Ghi log thất bại - method={method}, name={name}", 500)

@app.route('/video_feed')
def video_feed():
    return Response(generate_frames(), mimetype='multipart/x-mixed-replace; boundary=frame')

@app.route('/start_camera')
def start_camera():
    ok, msg = start_camera_logic()
    return msg, 200 if ok else 500

@app.route('/stop_camera')
def stop_camera():
    ok, msg = stop_camera_logic()
    return msg, 200 if ok else 500
        
        
        
# -----------------------------------------FACE-----------------------------------------------------------

def save_face_to_db(door_id, facename, encoding):
    try:
        face_id = get_next_id("FaceData")
        db.collection("FaceData").document(str(face_id)).set({
            "faceId": face_id,
            "doorId": door_id,
            "faceName": facename,
            "encoding": encoding.tolist(),
            "registerDate": datetime.now().isoformat()
        })
        return True, face_id
    except Exception as e:
        print("❌ Firebase error:", e)
        return False, None
    


def get_next_id(collection_name):
    counter_ref = db.collection("Counters").document(collection_name)

    @firestore.transactional
    def update_counter(transaction):
        snapshot = counter_ref.get(transaction=transaction)
        last_id = snapshot.get("lastId") if snapshot.exists else 0
        new_id = last_id + 1
        transaction.set(counter_ref, {"lastId": new_id})
        return new_id

    transaction = db.transaction()
    return update_counter(transaction)



@app.route('/register_face', methods=['GET'])
def register_face():
    name = request.args.get("name")
    door_id = request.args.get("doorId")
    if not name or not door_id:
        return "Thiếu name hoặc doorId (?name=...&doorId=...)", 400

    global camera
    opened_here = False

    if camera is None or not camera.isOpened():
        camera = cv2.VideoCapture(0)
        if not camera.isOpened():
            return "Không thể mở camera", 500
        opened_here = True

    ret, frame = camera.read()
    if not ret:
        if opened_here:
            camera.release()
            camera = None
        return "Không thể chụp ảnh", 500

    rgb = cv2.cvtColor(frame, cv2.COLOR_BGR2RGB)
    faces = face_recognition.face_locations(rgb)
    if len(faces) != 1:
        if opened_here:
            camera.release()
            camera = None
        return "Không phát hiện được khuôn mặt", 400

    encoding = face_recognition.face_encodings(rgb, faces)[0]
    if opened_here:
        camera.release()
        camera = None

    ok, new_id = save_face_to_db(int(door_id), name, encoding)
    return (f"FaceID đã được thêm vào hệ thống với ID = {new_id}", 200) if ok else ("Lỗi khi lưu DB", 500)



@app.route('/get_face_data_list', methods=['GET'])
def get_face_data_list():
    try:
        door_id = request.args.get('doorId')
        query = db.collection("FaceData")
        if door_id:
            query = query.where("doorId", "==", int(door_id))
        docs = query.stream()
        data = []
        for doc in docs:
            item = doc.to_dict()
            item['id'] = doc.id
            data.append(item)
        return jsonify(data), 200
    except Exception as e:
        return jsonify({"error": str(e)}), 500
    
    
    
@app.route('/check_face_id')
def check_face_id():
    try:
        face_id = request.args.get('id')
        if not face_id:
            return "Thiếu ID", 400

        doc_ref = db.collection("FaceData").document(face_id)
        doc = doc_ref.get()
        if doc.exists:
            return "✅ ID tồn tại", 200
        else:
            return "❌ Không tồn tại", 404
    except Exception as e:
        return f"Lỗi server: {str(e)}", 500
    
    
@app.route('/delete_face', methods=['DELETE'])
def delete_face():
    try:
        face_id = request.args.get('id')
        if not face_id:
            return "Thiếu ID", 400

        doc_ref = db.collection("FaceData").document(face_id)
        doc = doc_ref.get()
        if not doc.exists:
            return "Không tìm thấy ID của khuôn mặt", 404

        doc_ref.delete()
        return f"FaceId {face_id} đã được xóa khỏi hệ thống", 200
    except Exception as e:
        return f"Đã có lỗi hệ thống xảy ra: {str(e)}", 500
    
    
@app.route('/delete_all_faces', methods=['DELETE'])
def delete_all_faces():
    try:
        # Xóa tất cả document trong FaceData
        docs = db.collection("FaceData").stream()
        for doc in docs:
            doc.reference.delete()

        # Reset lại counter
        db.collection("Counters").document("FaceData").set({"lastId": 0})

        return "Toàn bộ FaceID đã xóa khỏi hệ thống và counter đã được reset", 200
    except Exception as e:
        return f"Đã có lỗi hệ thống xảy ra: {str(e)}", 500

def load_faces_from_db():
    faces = db.collection("FaceData").stream()
    known_encodings = []
    known_names = []
    for doc in faces:
        data = doc.to_dict()
        known_names.append(data['faceName'])
        known_encodings.append(np.array(data['encoding']))
    return known_encodings, known_names
    
def run_face_unlock_loop():
    global camera
    global shared_key

    known_encodings, known_names = load_faces_from_db()
    if not known_encodings:
        print("❌ Không có khuôn mặt nào trong DB")
        return

    if camera is None or not camera.isOpened():
        camera = cv2.VideoCapture(0)

    fail_count = 0
    print("🎯 Đang chạy chế độ nhận diện. Gửi key='x' để unlock, key='q' để thoát")

    while True:
        ret, frame = camera.read()
        rgb = cv2.cvtColor(frame, cv2.COLOR_BGR2RGB)
        face_locations = face_recognition.face_locations(rgb)
        face_encodings = face_recognition.face_encodings(rgb, face_locations)

        names = []
        for encoding in face_encodings:
            matches = face_recognition.compare_faces(known_encodings, encoding, tolerance=0.4)
            if True in matches:
                match_index = matches.index(True)
                names.append(known_names[match_index])

        for (top, right, bottom, left), name in zip(face_locations, names):
            cv2.rectangle(frame, (left, top), (right, bottom), (0, 255, 0), 2)
            cv2.putText(frame, name, (left, top - 10), cv2.FONT_HERSHEY_SIMPLEX, 0.9, (255, 255, 255), 2)

        cv2.imshow("Face Recognition", frame)

        key = shared_key["value"]
        shared_key["value"] = None  # reset sau mỗi lần

        if key == "x":
            if names:
                try:
                    name_param = ",".join(set(names))
                    requests.get(f"http://{ESP_IP}/unlock?method=Face&name={name_param}", timeout=5)
                    print("✅ Mở khóa bằng khuôn mặt:", name_param)
                except Exception as e:
                    print("❌ Gửi lệnh mở khóa thất bại:", e)
                break
            else:
                fail_count += 1
                print(f"⚠️ Không nhận diện được mặt ({fail_count}/5)")
                if fail_count >= 5:
                    try:
                        requests.get(f"http://{ESP_IP}/warning?method=Face", timeout=5)
                    except:
                        pass
                    break

        elif key == "q":
            print("🛑 Người dùng yêu cầu thoát nhận diện")
            break

        if cv2.waitKey(1) & 0xFF == ord('e'):
            break

    cv2.destroyAllWindows()
    if camera is not None and camera.isOpened():
        camera.release()
        camera = None
        
@app.route('/start_face_unlock', methods=['GET'])
def start_face_unlock():
    global unlock_thread
    if unlock_thread is None or not unlock_thread.is_alive():
        unlock_thread = threading.Thread(target=run_face_unlock_loop)
        unlock_thread.start()
        return "✅ Đã bắt đầu nhận diện khuôn mặt", 200
    else:
        return "⚠️ Đang chạy rồi", 409

@app.route('/simulate_key', methods=['GET'])
def simulate_key():
    global shared_key
    keypad_key = request.args.get("key")  # A, B, C, D...

    key_map = {
        "B": "x",  # B giả lập nhấn 'x'
        "C": "q"   # C giả lập nhấn 'q'
    }

    key = key_map.get(keypad_key)
    if key is None:
        return "❌ Chỉ hỗ trợ key = B hoặc C", 400

    shared_key["value"] = key
    return f"✅ Nhận phím keypad {keypad_key} → mô phỏng nhấn '{key}'", 200


# ---------------------------------------------FINGERPRINT---------------------------------------------------------
@app.route('/add_fingerprint', methods=['POST'])
def add_fingerprint():
    try:
        data = request.get_json()

        if 'doorId' not in data or 'fingerId' not in data or 'name' not in data:
            return "❌ Thiếu thông tin doorId, fingerId hoặc name", 400

        data['registerDate'] = datetime.now().isoformat()

        # ✅ Ghép doorId và fingerId làm document ID để đảm bảo duy nhất
        doc_id = f"{data['doorId']}_{data['fingerId']}"

        db.collection("FingerprintData").document(doc_id).set(data)

        return "✅ Thêm vân tay thành công", 200
    except Exception as e:
        return f"❌ Thêm thất bại: {str(e)}", 500


@app.route('/add_all_fingerprints', methods=['POST'])
def add_all_fingerprints():
    try:
        fingerprints = request.get_json()
        batch = db.batch()
        for fp in fingerprints:
            doc_id = str(fp['id'])
            fp['registerDate'] = datetime.now().isoformat()
            ref = db.collection("FingerprintData").document(doc_id)
            batch.set(ref, fp)
        batch.commit()
        return "✅ Thêm tất cả vân tay thành công", 200
    except Exception as e:
        return f"❌ Thêm thất bại: {str(e)}", 500


@app.route('/get_all_fingerprints', methods=['GET'])
def get_all_fingerprints():
    try:
        docs = db.collection("FingerprintData").stream()
        result = []
        for doc in docs:
            data = doc.to_dict()
            data['id'] = doc.id
            result.append(data)
        return jsonify(result), 200
    except Exception as e:
        return f"❌ Lỗi khi lấy danh sách: {str(e)}", 500


@app.route('/get_fingerprint', methods=['GET'])
def get_fingerprint():
    try:
        fp_id = request.args.get("id")
        if not fp_id:
            return "Thiếu ID", 400
        doc = db.collection("FingerprintData").document(str(fp_id)).get()
        if not doc.exists:
            return "Không tìm thấy ID", 404
        data = doc.to_dict()
        data["id"] = doc.id
        return jsonify(data), 200
    except Exception as e:
        return f"Lỗi server: {str(e)}", 500
    



@app.route('/check_fingerprint_id', methods=['GET'])
def check_fingerprint_id():
    try:
        door_id = request.args.get("doorId")
        finger_id = request.args.get("fingerId")
        if not door_id or not finger_id:
            return "Thiếu doorId hoặc fingerId", 400

        doc_id = f"{door_id}_{finger_id}"
        doc = db.collection("FingerprintData").document(doc_id).get()
        if doc.exists:
            return "✅ ID tồn tại", 200
        else:
            return "❌ Không tồn tại", 404
    except Exception as e:
        return f"Lỗi server: {str(e)}", 500
    
    

@app.route('/delete_fingerprint', methods=['DELETE'])
def delete_fingerprint():
    try:
        door_id = request.args.get("doorId")
        finger_id = request.args.get("fingerId")
        if not door_id or not finger_id:
            return "Thiếu doorId hoặc fingerId", 400

        doc_id = f"{door_id}_{finger_id}"
        ref = db.collection("FingerprintData").document(doc_id)
        if not ref.get().exists:
            return "Không tìm thấy ID của vân tay", 404

        ref.delete()
        return "Vân tay đã được xóa khỏi hệ thống", 200
    except Exception as e:
        return f"Đã có lỗi hệ thống xảy ra: {str(e)}", 500


@app.route('/delete_all_fingerprints', methods=['DELETE'])
def delete_all_fingerprints():
    try:
        docs = db.collection("FingerprintData").stream()
        for doc in docs:
            doc.reference.delete()
        return "Toàn bộ vân tay đã xóa khỏi hệ thống", 200
    except Exception as e:
        return f"Đã có lỗi hệ thống xảy ra: {str(e)}", 500   
    
    
    
    
# ---------------------------------------------------ACCESS LOG----------------------------------------------------
def write_access_log(esp_id, log_type, method, name=None, image_path=None):
    try:
        # 🔍 Truy vấn SmartDoor để lấy doorId từ espId
        door_docs = db.collection("SmartDoor").where("espId", "==", esp_id).stream()
        door_id = None
        for doc in door_docs:
            door_id = int(doc.id)
            break  # Lấy document đầu tiên tìm được

        if door_id is None:
            print("❌ Không tìm thấy cửa với espId:", esp_id)
            return False

        # ✅ Ghi log bình thường với doorId
        log_id = get_next_id("AccessLogs")
        db.collection("AccessLogs").document(str(log_id)).set({
            "logId": log_id,
            "doorId": door_id,
            "type": log_type,
            "method": method,
            "name": name if name else None,
            "imagePath": image_path,
            "accessTime": datetime.now().isoformat()
        })
        return True

    except Exception as e:
        print("❌ Firebase log error:", e)
        return False


@app.route('/writeAccessLog', methods=['GET'])
def write_access_log_route():
    try:
        esp_id = request.args.get("espId")
        log_type = request.args.get("type")
        method = request.args.get("method")
        name = request.args.get("name", "")
        image = request.args.get("image")

        if not esp_id or not log_type or not method:
            return "❌ Thiếu espId, type hoặc method", 400

        success = write_access_log(esp_id, log_type, method, name, image)
        return ("✅ Ghi log thành công", 200) if success else ("❌ Ghi log thất bại", 500)
    except Exception as e:
        return f"❌ Lỗi server: {str(e)}", 500
    
    

@app.route('/get_access_logs', methods=['GET'])
def get_access_logs():
    from_date = request.args.get("from")
    to_date = request.args.get("to")

    try:
        query = db.collection("AccessLogs")

        if from_date and to_date:
            # Chuyển đổi thành UTC để so sánh đúng
            from_dt = datetime.fromisoformat(from_date).replace(tzinfo=timezone.utc)
            to_dt = datetime.fromisoformat(to_date).replace(tzinfo=timezone.utc)

            query = query.where("accessTime", ">=", from_dt.isoformat()).where("accessTime", "<=", to_dt.isoformat())

        results = query.order_by("accessTime", direction=firestore.Query.DESCENDING).stream()
        logs = []
        for doc in results:
            data = doc.to_dict()
            data["id"] = doc.id
            logs.append(data)

        return jsonify(logs), 200
    except Exception as e:
        return f"❌ Lỗi khi truy vấn Firebase: {str(e)}", 500

    
    
    
    
# -------------------------------------------------------USER-----------------------------------------------------------
def get_next_id(counter_name):
    counter_ref = db.collection("Counters").document(counter_name)

    @firestore.transactional
    def update_counter(transaction):
        snapshot = counter_ref.get(transaction=transaction)
        last_id = snapshot.get("lastId") if snapshot.exists else 0
        new_id = last_id + 1
        transaction.set(counter_ref, {"lastId": new_id})
        return new_id

    transaction = db.transaction()
    return update_counter(transaction)




@app.route('/register_user', methods=['POST'])
def register_user():
    try:
        data = request.get_json()
        username = data.get('username')
        door_id = data.get('doorId')  # <-- Nhận doorId từ form

        if not username or door_id is None:
            return "Thiếu username hoặc doorId", 400

        # Kiểm tra user đã tồn tại
        doc_ref = db.collection('users').document(username)
        if doc_ref.get().exists:
            return "Username đã tồn tại", 409

        # Thêm user mới
        doc_ref.set({
            'fullname': data.get('fullname'),
            'email': data.get('email'),
            'phone': data.get('phone'),
            'password': data.get('password')
        })

        # Gán cửa cho user bằng collection UserDoor
        user_door_doc_id = f"{username}_{door_id}"
        db.collection("UserDoor").document(user_door_doc_id).set({
            "username": username,
            "doorId": int(door_id)
        })

        return "✅ Đăng ký và gán cửa thành công", 200

    except Exception as e:
        return f"❌ Lỗi server: {str(e)}", 500

    
    
@app.route('/login_user', methods=['POST'])
def login_user():
    try:
        data = request.get_json()
        username = data.get('username')
        password = data.get('password')

        if not username or not password:
            return "❌ Thiếu username hoặc password", 400

        user_ref = db.collection('users').document(username).get()
        if not user_ref.exists:
            return "❌ Không tìm thấy user", 404

        user_data = user_ref.to_dict()
        if user_data['password'] != password:
            return "❌ Mật khẩu không đúng", 401

        # ✅ Thêm username
        user_data["username"] = username

        # ✅ Thêm danh sách cửa
        doors_ref = db.collection("UserDoor").where("username", "==", username).stream()
        door_ids = [doc.to_dict().get("doorId") for doc in doors_ref]
        user_data["doors"] = door_ids

        return jsonify(user_data), 200

    except Exception as e:
        return f"❌ Lỗi server: {str(e)}", 500
    
    
# --------------------------------------------------DOOR----------------------------------------------------
@app.route('/api/update_ip', methods=['POST'])
def update_ip():
    esp_id = request.form.get('espId')
    ip = request.form.get('ip')

    if not esp_id or not ip:
        return "❌ Thiếu espId hoặc ip", 400

    try:
        # Tìm document có field espId == ESP001
        query = db.collection("SmartDoor").where("espId", "==", esp_id).limit(1).stream()
        door_doc = next(query, None)

        if not door_doc:
            return f"❌ Không tìm thấy cửa với espId = {esp_id}", 404

        # Cập nhật IP
        door_doc.reference.update({"ipAddress": ip})
        ESP_IP = ip
        return f"✅ Đã cập nhật IP {ip} cho espId = {esp_id}", 200

    except Exception as e:
        print("❌ Lỗi hệ thống:", e)
        return f"❌ Lỗi hệ thống: {str(e)}", 500


@app.route('/add_door', methods=['POST'])
def add_door():
    try:
        data = request.get_json()
        door_id = get_next_id("SmartDoor")
        db.collection("SmartDoor").document(str(door_id)).set({
            "doorId": door_id,
            "name": data.get("name"),
            "location": data.get("location"),
            "espId": data.get("espId"),
            "ipAddress": data.get("ipAddress"),
            "securityKey": data.get("securityKey") 
        })
        return "✅ Thêm cửa thành công", 200
    except Exception as e:
        return f"❌ Thêm thất bại: {str(e)}", 500
    

@app.route('/add_user_door', methods=['POST'])
def add_user_door():
    try:
        data = request.get_json()
        username = data.get("username")
        door_id = data.get("doorId")
        role = data.get("role", "member")

        if not username or door_id is None:
            return "❌ Thiếu username hoặc doorId", 400

        doc_id = f"{username}_{door_id}"
        db.collection("UserDoor").document(doc_id).set({
            "username": username,
            "doorId": door_id,
            "role": role
        })
        return "✅ Gán quyền cửa cho user thành công", 200
    except Exception as e:
        return f"❌ Thêm thất bại: {str(e)}", 500
    
@app.route('/get_all_doors', methods=['GET'])
def get_all_doors():
    try:
        docs = db.collection("SmartDoor").stream()
        result = []
        for doc in docs:
            data = doc.to_dict()
            data["id"] = doc.id
            result.append(data)
        return jsonify(result), 200
    except Exception as e:
        return f"❌ Lỗi khi lấy danh sách cửa: {str(e)}", 500   
    

@app.route('/get_door_by_id', methods=['GET'])
def get_door_by_id():
    try:
        door_id = request.args.get('id', type=int)
        if door_id is None:
            return "❌ Thiếu doorId", 400

        doc_ref = db.collection("SmartDoor").document(str(door_id))
        doc = doc_ref.get()

        if not doc.exists:
            return "❌ Không tìm thấy cửa", 404

        door_data = doc.to_dict()
        door_data['doorId'] = int(doc.id)  # Thêm ID nếu chưa có
        return jsonify(door_data), 200

    except Exception as e:
        return f"❌ Lỗi server: {str(e)}", 500


@app.route('/get_doors_by_user', methods=['GET'])
def get_doors_by_user():
    try:
        username = request.args.get("username")
        if not username:
            return "Thiếu username", 400

        # Lấy danh sách UserDoor
        user_doors = db.collection("UserDoor").where("username", "==", username).stream()
        door_ids = [doc.to_dict()["doorId"] for doc in user_doors]

        # Truy vấn các cửa tương ứng
        doors = []
        for door_id in door_ids:
            door_doc = db.collection("SmartDoor").document(str(door_id)).get()
            if door_doc.exists:
                data = door_doc.to_dict()
                data["id"] = door_doc.id
                doors.append(data)

        return jsonify(doors), 200
    except Exception as e:
        return f"❌ Lỗi khi truy vấn cửa của user: {str(e)}", 500
    
    
@app.route('/get_door_by_espid', methods=['GET'])
def get_door_by_esp():
    esp_id = request.args.get("espId")
    if not esp_id:
        return "Thiếu espId", 400

    try:
        docs = db.collection("SmartDoor").where("espId", "==", esp_id).stream()
        for doc in docs:
            data = doc.to_dict()
            data["doorId"] = int(doc.id)
            return jsonify(data), 200

        return "Không tìm thấy ESP", 404
    except Exception as e:
        return f"Lỗi server: {str(e)}", 500



@app.route('/delete_door', methods=['DELETE'])
def delete_door():
    try:
        door_id = request.args.get("id")
        if not door_id:
            return "Thiếu id", 400

        door_ref = db.collection("SmartDoor").document(str(door_id))
        if not door_ref.get().exists:
            return "Không tìm thấy cửa", 404

        door_ref.delete()

        # Gỡ liên kết user-door
        userdoor_docs = db.collection("UserDoor").where("doorId", "==", int(door_id)).stream()
        for doc in userdoor_docs:
            doc.reference.delete()

        return "✅ Cửa đã được xóa cùng với liên kết người dùng", 200
    except Exception as e:
        return f"❌ Lỗi khi xóa cửa: {str(e)}", 500


@app.route('/remove_user_door', methods=['DELETE'])
def remove_user_door():
    try:
        username = request.args.get("username")
        door_id = request.args.get("doorId")

        if not username or not door_id:
            return "Thiếu username hoặc doorId", 400

        doc_id = f"{username}_{door_id}"
        doc_ref = db.collection("UserDoor").document(doc_id)

        if not doc_ref.get().exists:
            return "Không tìm thấy liên kết user-door", 404

        doc_ref.delete()
        return "✅ Gỡ user khỏi cửa thành công", 200
    except Exception as e:
        return f"❌ Lỗi khi gỡ user khỏi cửa: {str(e)}", 500


# ---------------------------------------------------------------------------------------------------------



if __name__ == '__main__':
    # 🔁 Bắt đầu thread giám sát ESP
    threading.Thread(target=monitor_esp_connectivity, daemon=True).start()

    app.run(host='0.0.0.0', port=5000, debug=False, threaded=True)