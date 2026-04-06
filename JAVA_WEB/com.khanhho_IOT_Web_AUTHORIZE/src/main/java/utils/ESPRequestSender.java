package utils;

import entity.IPAddress;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class ESPRequestSender {

    private static String ESP_IP = IPAddress.getESP_IP();
    private static String FLASK_IP = IPAddress.getFLASK_IP();
    private static String NGROKK_TOMCAT_SERVER = IPAddress.getNGROK_TOMCAT_SERVER();
    private static String NGROKK_FLASK_SERVER = IPAddress.getNGROK_FLASK_SERVER();
    private static String NGROKK_ESP_SERVER = IPAddress.getNGROK_ESP_SERVER();

    public static String sendWarning(String method) {
        try {
            String fullUrl = String.format("http://%s/warning?method=%s", ESP_IP, method);

            URL url = new URL(fullUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(3000);
            connection.setReadTimeout(8000);

            int responseCode = connection.getResponseCode();

            if (responseCode == 200) {
                // Đọc phản hồi nội dung từ ESP
                BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                String response = in.lines().collect(Collectors.joining("\n"));
                in.close();
                connection.disconnect();
                return response; // Trả phản hồi từ ESP
            } else {
                connection.disconnect();
                return "ESP trả về mã lỗi: " + responseCode;
            }
        } catch (IOException e) {
            return "Lỗi khi gửi GET đến ESP: " + e.getMessage();
        }
    }

    public static String sendUnlock(String method, String name) {
        try {
            String fullUrl = String.format("http://%s/unlock?method=%s&name=%s", ESP_IP, method, name);

            URL url = new URL(fullUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(3000);
            connection.setReadTimeout(8000);

            int responseCode = connection.getResponseCode();

            if (responseCode == 200) {
                // Đọc phản hồi nội dung từ ESP
                BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                String response = in.lines().collect(Collectors.joining("\n"));
                in.close();
                connection.disconnect();
                return response; // Trả phản hồi từ ESP
            } else {
                connection.disconnect();
                return "ESP trả về mã lỗi: " + responseCode;
            }
        } catch (IOException e) {
            return "Lỗi khi gửi GET đến ESP: " + e.getMessage();
        }
    }

    

    

    public static String sendEditProtectMode(String method, String value) {
        try {
            String fullUrl = String.format("http://%s/edit?method=%s&value=%s", ESP_IP, method, value);

            URL url = new URL(fullUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(3000);
            connection.setReadTimeout(3000);

            int responseCode = connection.getResponseCode();

            if (responseCode == 200) {
                // Đọc phản hồi nội dung từ ESP
                BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                String response = in.lines().collect(Collectors.joining("\n"));
                in.close();
                connection.disconnect();
                return response; // Trả phản hồi từ ESP
            } else {
                connection.disconnect();
                return "ESP trả về mã lỗi: " + responseCode;
            }
        } catch (IOException e) {
            return "Lỗi khi gửi GET đến ESP: " + e.getMessage();
        }
    }

    public static String sendEdit(String method, int value, int id) {
        try {
            String fullUrl = String.format(
                    "http://%s/edit?method=%s&value=%s&id=%s",
                    ESP_IP, method, value, id);

            URL url = new URL(fullUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(3000);
            connection.setReadTimeout(3000);

            int responseCode = connection.getResponseCode();

            if (responseCode == 200) {
                // Đọc phản hồi nội dung từ ESP
                BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                String response = in.lines().collect(Collectors.joining("\n"));
                in.close();
                connection.disconnect();
                return response; // Trả phản hồi từ ESP
            } else {
                connection.disconnect();
                return "ESP trả về mã lỗi: " + responseCode;
            }
        } catch (IOException e) {
            return "Lỗi khi gửi GET đến ESP: " + e.getMessage();
        }
    }

    public static String sendEdit(String method, int value) {
        try {
            String fullUrl = String.format(
                    "http://%s/edit?method=%s&value=%s",
                    ESP_IP, method, value);

            URL url = new URL(fullUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(3000);
            connection.setReadTimeout(8000);

            int responseCode = connection.getResponseCode();

            if (responseCode == 200) {
                // Đọc phản hồi nội dung từ ESP
                BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                String response = in.lines().collect(Collectors.joining("\n"));
                in.close();
                connection.disconnect();
                return response; // Trả phản hồi từ ESP
            } else {
                connection.disconnect();
                return "ESP trả về mã lỗi: " + responseCode;
            }
        } catch (IOException e) {
            return "Lỗi khi gửi GET đến ESP: " + e.getMessage();
        }
    }

    public static String sendEdit(String method, String oldpass, String newpass) {
        try {
            String fullUrl = String.format(
                    "http://%s/edit?method=%s&oldpass=%s&newpass=%s",
                    ESP_IP, method, oldpass, newpass);

            URL url = new URL(fullUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(3000);
            connection.setReadTimeout(3000);

            int responseCode = connection.getResponseCode();

            if (responseCode == 200) {
                // Đọc phản hồi nội dung từ ESP (ESP nhận từ Arduino rồi forward lại)
                BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                String response = in.lines().collect(Collectors.joining("\n"));
                in.close();
                connection.disconnect();
                return response; // Trả phản hồi từ Arduino (qua ESP)
            } else {
                connection.disconnect();
                return "ESP trả về mã lỗi: " + responseCode;
            }
        } catch (IOException e) {
            return "Lỗi khi gửi GET đến ESP: " + e.getMessage();
        }
    }

   
}
