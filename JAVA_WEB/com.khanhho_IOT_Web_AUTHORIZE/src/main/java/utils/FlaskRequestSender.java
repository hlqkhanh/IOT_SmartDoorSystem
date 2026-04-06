
package utils;

import entity.AccessLog;
import entity.IPAddress;
import entity.User;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.json.JSONArray;
import org.json.JSONObject;

public class FlaskRequestSender {
    private static String FLASK_IP = IPAddress.getFLASK_IP();
    private static String NGROKK_TOMCAT_SERVER = IPAddress.getNGROK_TOMCAT_SERVER();
    private static String NGROKK_FLASK_SERVER = IPAddress.getNGROK_FLASK_SERVER();

    public static int sendStart_Camera() {
        try {
            String fullUrl = String.format("https://%s/start_camera", NGROKK_FLASK_SERVER);

            URL url = new URL(fullUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(3000); // 3 giây
            connection.setReadTimeout(3000);

            int responseCode = connection.getResponseCode();
            connection.disconnect();

            return responseCode;
        } catch (IOException e) {
            System.err.println("Lỗi khi gửi GET: " + e.getMessage());

        }
        return -1;
    }

    public static int sendStop_Camera() {
        try {
            String fullUrl = String.format("https://%s/stop_camera", NGROKK_FLASK_SERVER);

            URL url = new URL(fullUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(3000); // 3 giây
            connection.setReadTimeout(3000);

            int responseCode = connection.getResponseCode();
            connection.disconnect();

            return responseCode;
        } catch (IOException e) {
            System.err.println("Lỗi khi gửi GET: " + e.getMessage());

        }
        return -1;
    }

    public static String sendRegister_Face(int doorId, String name) {
        String encodedName = "";
        try {
            encodedName = URLEncoder.encode(name, "UTF-8");
        } catch (UnsupportedEncodingException ex) {
            Logger.getLogger(FlaskRequestSender.class.getName()).log(Level.SEVERE, null, ex);
            return "Lỗi encode tên";
        }
        

        try {
            String fullUrl = "http://" + FLASK_IP + "/register_face?doorId="+doorId+"&name=" + encodedName;
            URL url = new URL(fullUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            int responseCode = connection.getResponseCode();
            InputStream stream = (responseCode >= 200 && responseCode < 300)
                    ? connection.getInputStream()
                    : connection.getErrorStream();
            BufferedReader in = new BufferedReader(new InputStreamReader(stream, "UTF-8"));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null) {
                response.append(line);
            }
            in.close();
            connection.disconnect();
            return response.toString();
        } catch (IOException e) {
            System.err.println("Lỗi khi gửi GET: " + e.getMessage());
            return "Không thể kết nối server";
        }
    }

    public static boolean sendRegisterUser(String username, String fullname, String email, String phone,
            String password, String doorId) {
        try {
            String json = String.format("""
                    {
                        \"username\": \"%s\",
                        \"fullname\": \"%s\",
                        \"email\": \"%s\",
                        \"phone\": \"%s\",
                        \"password\": \"%s\",
                        \"doorId\": \"%s\"
                    }
                    """, username, fullname, email, phone, password, doorId);

            String flaskURL = "http://" + FLASK_IP + "/register_user";
            URL url = new URL(flaskURL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);
            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = json.getBytes("utf-8");
                os.write(input, 0, input.length);
            }
            int responseCode = conn.getResponseCode();
            conn.disconnect();
            return responseCode == 200;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static User sendLoginUser(String username, String password) {
        try {
            String json = String.format("""
                    {
                        \"username\": \"%s\",
                        \"password\": \"%s\"
                    }
                    """, username, password);

            String flaskURL = "http://" + FLASK_IP + "/login_user";
            URL url = new URL(flaskURL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = json.getBytes("utf-8");
                os.write(input, 0, input.length);
            }

            int responseCode = conn.getResponseCode();
            System.out.println("Flask response code: " + responseCode); // 🔍 In ra mã phản hồi

            if (responseCode == 200) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), "utf-8"));
                StringBuilder result = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) {
                    System.out.println("Flask response line: " + line); 
                    result.append(line);
                }
                in.close();
                conn.disconnect();

                // ✅ Parse JSON
                org.json.JSONObject obj = new org.json.JSONObject(result.toString());
                User user = new User(
                        obj.getString("username"),
                        obj.getString("fullname"),
                        obj.getString("email"),
                        obj.getString("phone"),
                        obj.getString("password"));

                // ✅ Parse danh sách cửa nếu có
                if (obj.has("doors")) {
                    JSONArray doorArray = obj.getJSONArray("doors");
                    List<Integer> doorList = new ArrayList<>();
                    for (int i = 0; i < doorArray.length(); i++) {
                        doorList.add(doorArray.getInt(i));
                    }
                    user.setDoors(doorList); // ← yêu cầu class User có setDoors()
                }

                return user;
            } else {
                conn.disconnect();
                return null;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static boolean checkUsernameExist(String username) {
        try {
            String url = "http://" + FLASK_IP + "/check_username?username=" + username;
            HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setRequestMethod("GET");

            int code = conn.getResponseCode();
            conn.disconnect();
            return code == 200;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

}
