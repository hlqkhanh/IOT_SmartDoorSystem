#include <ESP8266WiFi.h>
#include <WiFiManager.h>
#include <ESP8266WebServer.h>
#include <Adafruit_Fingerprint.h>
#include <SoftwareSerial.h>
#include <ESP8266HTTPClient.h>

// UART mềm cho AS608 (cảm biến vân tay)
SoftwareSerial fingerSerial(D5, D6);  // D5 = RX từ AS608, D6 = TX tới AS608
Adafruit_Fingerprint finger(&fingerSerial);
int failCount = 0;

// UART mềm để gửi lệnh tới Arduino
SoftwareSerial arduinoSerial(D8, D7);  // D8 = RX từ Arduino, D7 = TX tới Arduino

// Web server tại cổng 80
ESP8266WebServer server(80);

const char* FLASK_IP = "192.168.95.26";  // IP máy tính chạy Python server
String espId = "ESP001";

bool protectMode = false;

void setProtectMode(bool mode) {
  protectMode = mode;
}


// 🧠 Hàm gửi lệnh mở khóa đến Arduino
void sendUnlock(String method, String name = "") {
  if (protectMode == true) {
    sendWarning(method);
    return;
  }

  String data = "UNLOCK:" + method;
  if (name.length()) {
    data += " " + name;
  }

  arduinoSerial.println(data);  // Gửi sang Arduino qua UART mềm
  Serial.print("[ESP --> Arduino] ");
  Serial.println(data);  // Ghi log để kiểm tra

  sendWriteLogHTTP("UNLOCK", method, name);
}

// 🧠 Hàm gửi lệnh Warning đến Arduino
void sendWarning(String method) {
  String data = "WARNING:" + method;
  arduinoSerial.println(data);                  // Gửi Arduino
  Serial.println("[ESP --> Arduino] " + data);  // Gửi luôn cho PC (USB Serial)
  sendWarningHTTP(method);
}

void sendCurrentIP() {
  if (WiFi.status() == WL_CONNECTED) {
    HTTPClient http;
    String url = "http://" + String(FLASK_IP) + ":5000/api/update_ip";
    String payload = "espId=" + espId + "&ip=" + WiFi.localIP().toString();

    WiFiClient client;
    http.begin(client, url);
    http.addHeader("Content-Type", "application/x-www-form-urlencoded");
    int httpCode = http.POST(payload);
    Serial.println("[ESP --> FLASK_SERVER] UPDATE_ESPIP:" + payload + " " + httpCode);
    http.end();
  }
}

// 🧠 Hàm gửi lệnh Warning đến FLASK
void sendWarningHTTP(String method) {
  if (WiFi.status() == WL_CONNECTED) {
    HTTPClient http;
    String url = "http://" + String(FLASK_IP) + ":5000/warning?espId=" + espId + "&method=" + method;


    WiFiClient client;
    http.begin(client, url);

    Serial.print("[ESP --> FLASK_SERVER] WARNING:" + method);
    int code = http.GET();
    http.end();
    Serial.printf(" %d\n", code);
  }
}




void sendWriteLogHTTP(String type, String method, String name) {
  if (WiFi.status() == WL_CONNECTED) {
    HTTPClient http;
    String encodedName = urlencode(name);
    String url = "http://" + String(FLASK_IP) + ":5000/writeAccessLog?espId=" + espId + "&type=" + type + "&method=" + method + "&name=" + encodedName;


    WiFiClient client;
    http.begin(client, url);

    Serial.print("[ESP --> FLASK_SERVER] WRITE_LOG:" + espId + " " + type + " " + method + " " + name);
    int code = http.GET();
    http.end();
    Serial.printf(" %d\n", code);
  }
}

void sendFlaskRequest(const String& endpoint) {
  if (WiFi.status() == WL_CONNECTED) {
    WiFiClient client;
    HTTPClient http;

    String url = "http://" + String(FLASK_IP) + ":5000" + endpoint;
    http.begin(client, url);
    int code = http.GET();
    http.end();

    Serial.println("[ESP --> Flask] Gửi: " + endpoint + " | Mã phản hồi: " + String(code));
  } else {
    Serial.println("❌ Không thể kết nối WiFi để gửi yêu cầu Flask.");
  }
}


void sendEdit(String method, String value) {
  String data = "EDIT:" + method;
  if (value.length()) {
    data += " " + value;
  }

  arduinoSerial.println(data);  // Gửi sang Arduino qua UART mềm
  Serial.print("[ESP --> Arduino] ");
  Serial.println(data);  // Ghi log để kiểm tra
}

void sendChangePass(String oldpass, String newpass) {
  String data = "EDIT:keypad " + oldpass + " " + newpass;

  arduinoSerial.println(data);  // Gửi sang Arduino qua UART mềm
  Serial.print("[ESP --> Arduino] ");
  Serial.println(data);  // Ghi log để kiểm tra
}

String urlencode(const String& str) {
  String encoded = "";
  char c;
  char bufHex[5];
  for (int i = 0; i < str.length(); i++) {
    c = str.charAt(i);
    if (isalnum(c)) {
      encoded += c;
    } else {
      sprintf(bufHex, "%%%02X", c);
      encoded += bufHex;
    }
  }
  return encoded;
}


void getBuzzer(String type) {
  String data = "BUZZER:" + type;
  arduinoSerial.println(data);  // Gửi sang Arduino qua UART mềm
  Serial.print("[ESP --> Arduino] ");
  Serial.println(data);
}

// =======================XỬ LÍ REQUEST TỪ WEB===============================

// 🌐 Hàm xử lý request từ web: /unlock?method=Face
void handleUnlock() {
  if (!server.hasArg("method")) {
    server.send(400, "text/plain", "Missing 'method' parameter");
    return;
  }

  String method = server.arg("method");
  String name = server.hasArg("name") ? server.arg("name") : "";
  Serial.println("[ESP <-- unlockFace.py] UNLOCK:" + method + ":" + name);
  sendUnlock(method, name);
  server.send(200, "text/plain", "Unlock signal sent: " + method);
}

void handleWarning() {
  if (!server.hasArg("method")) {
    server.send(400, "text/plain", "Missing 'method' parameter");
    return;
  }

  String method = server.arg("method");
  Serial.println("[ESP <-- unlockFace.py] WARNING:" + method);
  sendWarning(method);
  server.send(200, "text/plain", "Warning signal sent: " + method);
}

void handleEdit() {

  if (!server.hasArg("method")) {
    server.send(400, "text/plain", "Missing 'method' parameter");
    return;
  }

  String method = server.arg("method");

  if (method.equals("protectMode")) {
    String value = server.hasArg("value") ? server.arg("value") : "";
    if (value.equals("true")) {
      setProtectMode(true);
      sendEdit("protectMode", "true");
    } else {
      setProtectMode(false);
      sendEdit("protectMode", "false");
    }

    // Đợi phản hồi từ Arduino
    String response = "";
    unsigned long startTime = millis();
    while (millis() - startTime < 2000) {
      if (arduinoSerial.available()) {
        response = arduinoSerial.readStringUntil('\n');
        break;
      }
    }

    if (response.length() > 0) {
      server.send(200, "text/plain", response);  // Gửi phản hồi lại cho Java
    } else {
      server.send(500, "text/plain", "❌ Không có phản hồi từ Arduino.");
    }

  } else if (method.equals("keypad")) {
    String oldpass = server.hasArg("oldpass") ? server.arg("oldpass") : "";
    String newpass = server.hasArg("newpass") ? server.arg("newpass") : "";
    sendChangePass(oldpass, newpass);

    // Đợi phản hồi từ Arduino
    String response = "";
    unsigned long startTime = millis();
    while (millis() - startTime < 2000) {
      if (arduinoSerial.available()) {
        response = arduinoSerial.readStringUntil('\n');
        break;
      }
    }

    if (response.length() > 0) {
      server.send(200, "text/plain", response);  // Gửi phản hồi lại cho Java
    } else {
      server.send(500, "text/plain", "❌ Không có phản hồi từ Arduino.");
    }

  } else if (method.equals("fingerprint")) {
    int value = server.hasArg("value") ? server.arg("value").toInt() : -1;
    if (value < 0) {
      server.send(400, "text/plain", "value không hợp lệ");
      return;
    }

    if (value == 1) {
      handleEnrollFingerprintStream();

    } else if (value == 2) {

      if (!server.hasArg("id")) {
        server.send(400, "text/plain", "Thiếu tham số id");
        return;
      }

      int id = server.arg("id").toInt();
      if (id < 0) {
        server.send(400, "text/plain", "ID không hợp lệ");
        return;
      }

      String response = deleteFingerprint(id);
      server.send(200, "text/plain", response);

    } else if (value == 3) {
      String response = clearAllFingerprints();
      server.send(200, "text/plain", response);
    }
  }
}
//======================================================================




void handleEnrollFingerprintStream() {
  // 🔍 Tìm ID trống đầu tiên
  int id = -1;
  for (int i = 1; i < 128; i++) {
    if (finger.loadModel(i) != FINGERPRINT_OK) {
      id = i;
      break;
    }
  }

  if (id == -1) {
    server.send(500, "text/plain", "Không còn ID trống.");
    return;
  }

  Serial.print("📌 Sử dụng ID mới: ");
  Serial.println(id);

  // Bắt đầu gửi SSE
  WiFiClient client = server.client();
  client.println("HTTP/1.1 200 OK");
  client.println("Access-Control-Allow-Origin: *");
  client.println("Content-Type: text/event-stream");
  client.println("Cache-Control: no-cache");
  client.println("Connection: keep-alive");
  client.println();

  auto send = [&](String msg) {
    client.print("data: ");
    client.print(msg);
    client.print("\n\n");
  };

  send("place1");
  while (finger.getImage() != FINGERPRINT_OK)
    ;

  send("scanning");
  if (finger.image2Tz(1) != FINGERPRINT_OK) {
    send("fail1");
    return;
  }

  send("done1");
  send("remove");
  delay(2000);
  while (finger.getImage() != FINGERPRINT_NOFINGER)
    ;

  send("place2");
  while (finger.getImage() != FINGERPRINT_OK)
    ;

  send("scanning");
  if (finger.image2Tz(2) != FINGERPRINT_OK) {
    send("fail2");
    return;
  }

  send("done2");

  send("processing");
  if (finger.createModel() != FINGERPRINT_OK) {
    send("fail processing");
    return;
  }

  if (finger.storeModel(id) == FINGERPRINT_OK) {
    send("success");
    Serial.println("success");
    send("id:" + String(id));  // ✅ Gửi ID về client
    Serial.println("id:" + String(id));
  } else {
    send("fail enroll");
  }
}





// 🧠 Khởi tạo WiFi và các thiết bị
void setup() {
  Serial.begin(9600);         // Debug ra Serial Monitor
  arduinoSerial.begin(9600);  // UART mềm gửi dữ liệu sang Arduino
  fingerSerial.begin(57600);  // UART giao tiếp cảm biến AS608

  // 🌐 Tự động kết nối WiFi bằng WiFiManager
  WiFiManager wm;
  //wm.resetSettings();  // XÓA TOÀN BỘ WIFI ĐÃ LƯU
  bool res = wm.autoConnect("ESP_Config");  // Tên Access Point nếu chưa cấu hình

  if (!res) {
    Serial.println("❌ Không thể kết nối WiFi, khởi động lại ESP...");
    delay(2000);
    ESP.restart();
  }

  Serial.println("✅ WiFi đã kết nối");
  Serial.print("IP: ");
  Serial.println(WiFi.localIP());

  sendCurrentIP();

  // 🌐 Khởi tạo web server
  server.on("/unlock", HTTP_GET, handleUnlock);
  server.on("/warning", HTTP_GET, handleWarning);
  server.on("/edit", HTTP_GET, handleEdit);
  server.on("/ping", HTTP_GET, []() {
    server.send(200, "text/plain", "pong");
  });
  server.begin();

  // 🔍 Kiểm tra cảm biến AS608
  finger.begin(57600);
  delay(1000);
  if (finger.verifyPassword()) {
    Serial.println("✅ Đã kết nối cảm biến vân tay AS608.");
  } else {
    Serial.println("❌ Không tìm thấy cảm biến vân tay. Dừng hệ thống.");
    while (1)
      ;  // Dừng hệ thống nếu không có cảm biến
  }

  Serial.println("🚀 ESP8266 sẵn sàng.");
}


//Menu chức năng
void listFingerprints() {
  finger.getTemplateCount();
  int count = finger.templateCount;
  Serial.print("Tổng số vân tay đã lưu: ");
  Serial.println(count);

  Serial.println("Danh sách ID đã đăng ký:");
  for (int id = 1; id < 128; id++) {
    if (finger.loadModel(id) == FINGERPRINT_OK) {
      Serial.print(" - ID: ");
      Serial.println(id);
    }
  }
}

void enrollFingerprint(int id) {
  Serial.print("Starting enroll for ID #");
  Serial.println(id);
  finger.getTemplateCount();
  Serial.print("Templates in database: ");
  Serial.println(finger.templateCount);

  Serial.println("Place finger to enroll...");
  while (finger.getImage() != FINGERPRINT_OK)
    ;

  if (finger.image2Tz(1) != FINGERPRINT_OK) {
    Serial.println("Failed to convert image.");
    return;
  }

  Serial.println("Remove finger...");
  delay(2000);
  while (finger.getImage() != FINGERPRINT_NOFINGER)
    ;
  Serial.println("Place same finger again...");

  while (finger.getImage() != FINGERPRINT_OK)
    ;
  if (finger.image2Tz(2) != FINGERPRINT_OK) {
    Serial.println("Failed to convert second image.");
    return;
  }

  if (finger.createModel() != FINGERPRINT_OK) {
    Serial.println("Could not create model.");
    return;
  }

  if (finger.storeModel(id) == FINGERPRINT_OK) {
    Serial.println("Fingerprint enrolled successfully.");
  } else {
    Serial.println("Failed to store fingerprint.");
  }
}

String deleteFingerprint(int id) {
  Serial.print("Kiểm tra ID: ");
  Serial.println(id);

  // 1. Kiểm tra ID có tồn tại không
  if (finger.loadModel(id) != FINGERPRINT_OK) {
    return "ID không tồn tại hoặc chưa đăng ký.";
  }

  // 2. Thực hiện xóa nếu tồn tại
  uint8_t result = finger.deleteModel(id);

  Serial.print("Kết quả xóa: ");
  Serial.println(result);

  if (result == FINGERPRINT_OK) {
    return "Xóa vân tay thành công";

  } else if (result == FINGERPRINT_FLASHERR) {
    return "Lỗi ghi bộ nhớ khi xóa";
  } else {
    return "Xóa vân tay thất bại";
  }
}

String clearAllFingerprints() {
  for (int id = 0; id <= 127; id++) {
    finger.deleteModel(id);
  }
  return "Toàn bộ vân tay đã được xóa";
}

void printMenu() {
  Serial.println(F("\n====== MENU CHỨC NĂNG ======"));
  Serial.println(F("0 - Hiện lại menu"));
  Serial.println(F("1 - Đăng ký vân tay (Enroll)"));
  Serial.println(F("2 - Xóa vân tay theo ID"));
  Serial.println(F("3 - Xóa toàn bộ vân tay"));
  Serial.println(F("4 - Mở khóa"));
  Serial.println(F("5 - Xem danh sách vân tay đã đăng ký"));
  Serial.println(F("============================\n"));
}




// 🔁 Vòng lặp chính
void loop() {
  server.handleClient();  // Lắng nghe HTTP request

  //Đọc dữ liệu từ Arduino
  if (arduinoSerial.available()) {
    String line = arduinoSerial.readStringUntil('\n');
    line.trim();

    Serial.print("[ESP <-- Arduino] ");
    Serial.println(line);

    // ✅ Kiểm tra cảnh báo
    if (line.startsWith("WARNING:")) {
      String method = line.substring(8);  // Lấy nội dung sau "WARNING:"
      if (method.equalsIgnoreCase("SOS")) {
        Serial.println("⚠️ Cảnh báo từ Arduino: " + method);
        sendWarningHTTP("SOS");

      } else {
        Serial.println("⚠️ Cảnh báo từ Arduino: " + method);
        sendWarning(method);  // Gửi đến Python Server
      }

    } else if (line.startsWith("UNLOCK:")) {
      String method = line.substring(7);  // Lấy nội dung sau "UNLOCK:"
      sendUnlock(method);
    } else if (line == "A") {
      Serial.println("📷 Nhận A từ Arduino → Gửi yêu cầu mở camera (face unlock)");
      sendFlaskRequest("/start_face_unlock");  // Tùy bạn đặt route bên Flask

    } else if (line == "B") {
      Serial.println("🧠 Nhận B từ Arduino → Gửi yêu cầu giả lập nhấn 'x'");
      sendFlaskRequest("/simulate_key?key=B");

    } else if (line == "C") {
      Serial.println("🚪 Nhận C từ Arduino → Gửi yêu cầu giả lập nhấn 'q'");
      sendFlaskRequest("/simulate_key?key=C");
    }
  }

  // 🔐 Kiểm tra nếu có vân tay đặt lên
  if (finger.getImage() == FINGERPRINT_OK && finger.image2Tz() == FINGERPRINT_OK && finger.fingerFastSearch() == FINGERPRINT_OK) {

    int id = finger.fingerID;
    Serial.print("✅ Vân tay hợp lệ! ID: ");
    Serial.println(id);

    sendUnlock("Fingerprint", "ID" + String(id));
    failCount = 0;  // ✅ Reset sau khi thành công
    delay(3000);    // Tránh trùng lặp

  } else if (finger.getImage() == FINGERPRINT_OK) {
    if (protectMode == true) {
      sendWarning("Fingerprint");

    } else {
      // Có ngón tay, nhưng sai vân tay
      failCount++;
      Serial.print("❌ Vân tay không hợp lệ lần: ");
      Serial.println(failCount);
      getBuzzer("fail");


      if (failCount >= 5) {
        Serial.println("🚨 Cảnh báo: Vân tay sai quá nhiều");
        sendWarning("Fingerprint");
      }

      delay(1500);  // Chờ trước khi quét lại
    }
  }


  // Các lệnh khác từ Serial Monitor
  if (Serial.available()) {
    String line = Serial.readStringUntil('\n');

    if (line == "0") {
      printMenu();

    } else if (line == "1") {
      Serial.println("Nhập ID (1-127) để đăng ký:");
      while (!Serial.available())
        ;
      int id = Serial.readStringUntil('\n').toInt();
      enrollFingerprint(id);

    } else if (line == "2") {
      Serial.println("Nhập ID (1-127) để xóa:");
      while (!Serial.available())
        ;
      int id = Serial.readStringUntil('\n').toInt();
      deleteFingerprint(id);

    } else if (line == "3") {
      clearAllFingerprints();

    } else if (line == "4") {
      sendUnlock("Direct", "System");

    } else if (line == "5") {
      listFingerprints();

    } else {
      Serial.println("Lệnh không hợp lệ. Nhập 0 để hiện menu.");
    }
  }
}
