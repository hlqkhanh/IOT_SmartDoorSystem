#include <Keypad.h>
#include <Servo.h>
#include <SoftwareSerial.h>

// UART mềm giao tiếp với ESP8266
SoftwareSerial espSerial(10, 11);  // RX, TX

// Keypad setup (D2–D9)
const byte ROWS = 4, COLS = 4;
char keys[ROWS][COLS] = {
  { '1', '2', '3', 'A' },
  { '4', '5', '6', 'B' },
  { '7', '8', '9', 'C' },
  { '*', '0', '#', '#' }
};
byte rowPins[ROWS] = { 2, 3, 4, 5 };
byte colPins[COLS] = { 6, 7, 8, 9 };
Keypad keypad = Keypad(makeKeymap(keys), rowPins, colPins, ROWS, COLS);

// Servo setup
Servo servo;
const int SERVO_PIN = 12;
const int BUZZER_PIN = 13;
const int LOCKED = 30;
const int UNLOCKED = 100;

// Mật khẩu
String passwordCode = "1234";
String reversedCode = "4321";
String inputCode = "";
bool changingPassword = false;
String newPassword = "";
int wrongAttempts = 0;  // Đếm số lần sai
const int MAX_WRONG_ATTEMPTS = 5;

bool protectMode = false;


// -----------------Hàm chức năng---------------------------

String reverseString(String str) {
  String result = "";
  for (int i = str.length() - 1; i >= 0; i--) {
    result += str.charAt(i);
  }
  return result;
}

void changePassword() {
  if (newPassword.length() >= 3) {
    passwordCode = newPassword;
    Serial.println("Password changed.");
  } else {
    Serial.println("Password too short.");
  }
}


void setProtectMode(bool mode) {
  protectMode = mode;
}

void unlock() {
  if (protectMode) {
    espSerial.println("WARNING:Unknown");
    return;
  }

  servo.write(UNLOCKED);
  successSound();
  Serial.println("🔓 UNLOCKED");
  delay(5000);
  servo.write(LOCKED);
  successSound();
  Serial.println("🔒 LOCKED");
}

void successSound() {
  for (int i = 0; i < 3; i++) {
    digitalWrite(BUZZER_PIN, HIGH);
    delay(75);
    digitalWrite(BUZZER_PIN, LOW);
    delay(75);
  }
}

void failSound() {
  int notes[] = { 300, 300, 300 };  // giảm dần
  int durations[] = { 100, 100, 100 };

  for (int i = 0; i < 3; i++) {
    tone(BUZZER_PIN, notes[i], durations[i]);
    delay(durations[i] + 50);
  }
  noTone(BUZZER_PIN);
}

void warningSound() {
  for (int i = 0; i < 50; i++) {
    // Lên tông (cao dần)
    for (int f = 1000; f <= 2000; f += 50) {
      tone(BUZZER_PIN, f);
      delay(5);
    }
    // Xuống tông (thấp dần)
    for (int f = 2000; f >= 1000; f -= 50) {
      tone(BUZZER_PIN, f);
      delay(5);
    }
  }
  noTone(BUZZER_PIN);
}

void printMenu() {
  Serial.println(F("\n====== MENU CHỨC NĂNG ======"));
  Serial.println(F("0 - Hiện lại menu"));
  Serial.println(F("1 - Đổi mật khẩu"));
  Serial.println(F("2 - Mở khóa"));
  Serial.println(F("============================\n"));
}


// -----------------Hàm setup và loop---------------------------

void setup() {
  Serial.begin(9600);     // Debug Monitor
  espSerial.begin(9600);  // UART nhận dữ liệu từ ESP
  servo.attach(SERVO_PIN);
  servo.write(LOCKED);

  pinMode(BUZZER_PIN, OUTPUT);

  Serial.println("🔧 Arduino sẵn sàng.");
}




void loop() {

  //==========================Xử lý lệnh từ ESP8266=========================
  if (espSerial.available()) {
    String line = espSerial.readStringUntil('\n');
    line.trim();

    //------------Xử lí UNLOCK-----------------
    if (line.startsWith("UNLOCK:")) {
      Serial.print("[Arduino <-- ESP] ");
      Serial.println(line);
      unlock();
    }
    //-----------------------------------------



    //------------Xử lí WARNING-----------------
    if (line.startsWith("WARNING:")) {
      Serial.print("[Arduino <-- ESP] ");
      Serial.println(line);
      warningSound();
    }
    //-----------------------------------------



    //------------Xử lí BUZZER-----------------
    if (line.startsWith("BUZZER:")) {
      Serial.print("[Arduino <-- ESP] ");
      Serial.println(line);

      String type = line.substring(7);  // Lấy phần sau "BUZZER:"
      type.trim();

      if (type.equalsIgnoreCase("warning")) {
        warningSound();
      } else if (type.equalsIgnoreCase("fail")) {
        failSound();
      } else {
        Serial.println("⚠️ Lệnh BUZZER không hợp lệ.");
      }
    }
    //-----------------------------------------



    //------------Xử lí EDIT-----------------
    if (line.startsWith("EDIT:")) {
      Serial.print("[Arduino <-- ESP] ");
      Serial.println(line);
      // Cắt phần sau "EDIT: "
      String data = line.substring(5);  // Bỏ "EDIT:"

      // Tìm vị trí các dấu cách
      int space1 = data.indexOf(' ');
      if (space1 == -1) return;

      String method = data.substring(0, space1);
      String rest = data.substring(space1 + 1);

      if (method == "protectMode") {
        String value = rest;

        if (value == "true") {
          setProtectMode(true);
          espSerial.println("ProtectMode đã được kích hoạt");
          Serial.print("[Arduino --> ESP] ");
          Serial.println("ProtectMode đã được kích hoạt");

        } else if (value == "false") {
          setProtectMode(false);
          espSerial.println("ProtectMode đã được tắt");
          Serial.print("[Arduino --> ESP] ");
          Serial.println("ProtectMode đã được tắt");
        }

      } else if (method == "keypad") {
        int space2 = rest.indexOf(' ');
        if (space2 == -1) return;

        String oldpass = rest.substring(0, space2);
        String newpass = rest.substring(space2 + 1);

        if (oldpass == passwordCode) {
          passwordCode = newpass;
          reversedCode = reverseString(passwordCode);
          espSerial.println("Đổi mật khẩu thành công");
          Serial.print("[Arduino --> ESP] ");
          Serial.println("Đổi mật khẩu thành công");
        } else {
          espSerial.println("Mật khẩu cũ sai");
          Serial.print("[Arduino --> ESP] ");
          Serial.println("Mật khẩu cũ sai");
        }
      }
    }
    //-----------------------------------------
  }
  //======================================================================


  //==========================Xử lý nhập mã từ Keypad=====================
  char key = keypad.getKey();
  if (key) {
    digitalWrite(BUZZER_PIN, HIGH);
    delay(75);
    digitalWrite(BUZZER_PIN, LOW);
    delay(75);
    Serial.print("Phím nhấn: ");
    Serial.println(key);

    if (protectMode) {
      espSerial.println("WARNING:Password");
      Serial.print("[Arduino --> ESP] ");
      Serial.println("WARNING:Password");
      return;
    }

    if (changingPassword) {
      if (key == '#') {
        changePassword();
        changingPassword = false;
        newPassword = "";
      } else if (key == '*') {
        newPassword = "";
        Serial.println("New password cleared.");
      } else {
        newPassword += key;
      }
      return;
    }

    if (key == 'A' || key == 'B' || key == 'C') {
      espSerial.println(key); // Gửi A hoặc B sang ESP
    }


    if (key == '#') {
      if (inputCode == passwordCode) {
        Serial.println("✅ Mật khẩu đúng.");

        espSerial.println("UNLOCK:Password");
        Serial.print("[Arduino --> ESP] ");
        Serial.println("WARNING:Password");

        wrongAttempts = 0;  // ✅ Reset số lần sai
      } else if (inputCode == reversedCode) {
        espSerial.println("WARNING:SOS");
        Serial.print("[Arduino --> ESP] ");
        Serial.println("WARNING:SOS");

        Serial.println("✅ Kích hoạt SOS.");
        unlock();

        wrongAttempts = 0;  // ✅ Reset số lần sai

      } else {
        wrongAttempts++;
        failSound();
        Serial.print("❌ Mật khẩu sai lần ");
        Serial.println(wrongAttempts);

        if (wrongAttempts >= MAX_WRONG_ATTEMPTS) {
          Serial.println("🚨 Cảnh báo: Nhập sai quá nhiều!");
          espSerial.println("WARNING:Password");
          Serial.print("[Arduino --> ESP] ");
          Serial.println("WARNING:Password");
        }
      }
      inputCode = "";
    } else if (key == '*') {
      inputCode = "";
      Serial.println("🔄 Đã xóa nhập.");
    } else {
      inputCode += key;
    }
  }
  //======================================================================



  //==========================Xử lý từ Serial Monitor=====================
  if (Serial.available()) {
    String line = Serial.readStringUntil('\n');

    if (line == "0") {

      printMenu();

    } else if (line == "1") {

      Serial.println("Nhập mật khẩu mới:");
      while (!Serial.available())
        ;
      String newPass = Serial.readStringUntil('\n');
      newPass.trim();
      if (newPass.length() >= 3) {
        passwordCode = newPass;
        reversedCode = reverseString(passwordCode);
        Serial.println("Đã đổi mật khẩu.");
      } else {
        Serial.println("Mật khẩu quá ngắn.");
      }

    } else if (line == "2") {
      unlock();

    } else {
      Serial.println("Lệnh không hợp lệ. Nhập 0 để hiện menu.");
    }
  }
  //======================================================================
}
