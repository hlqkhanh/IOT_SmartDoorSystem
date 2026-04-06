
package service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;

import org.json.JSONObject;

import entity.IPAddress;
import entity.SmartDoor;
import java.net.URL;
import java.net.URLEncoder;

public class SmartDoorService {
    private final String BASE_URL = "http://" + IPAddress.getFLASK_IP();

    public static boolean checkValidESP(String espId, String securityKey) {
        try {
            String urlStr = String.format("http://%s/get_door_by_espid?espId=%s", IPAddress.getFLASK_IP(), espId);
            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            int responseCode = conn.getResponseCode();
            if (responseCode != 200) {
                conn.disconnect();
                return false; // Không tìm thấy ESP
            }

            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder json = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null) {
                json.append(line);
            }
            in.close();
            conn.disconnect();

            // Parse JSON để so sánh securityKey
            JSONObject obj = new JSONObject(json.toString());
            String dbKey = obj.optString("securityKey", "");

            return dbKey.equals(securityKey); // So sánh key từ client và server

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public SmartDoor getDoorByEspId(String espId) {
    try {
        URL url = new URL(BASE_URL + "/get_door_by_espid?espId=" + URLEncoder.encode(espId, "UTF-8"));
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        int responseCode = conn.getResponseCode();
        if (responseCode != 200)
            return null;

        BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
        StringBuilder json = new StringBuilder();
        String line;
        while ((line = in.readLine()) != null)
            json.append(line);
        in.close();
        conn.disconnect();

        JSONObject obj = new JSONObject(json.toString());
        SmartDoor door = new SmartDoor();
        door.setDoorId(obj.getInt("doorId"));
        door.setName(obj.optString("name", null));
        door.setLocation(obj.optString("location", null));
        door.setEspId(obj.optString("espId", null));
        door.setIpAddress(obj.optString("ipAddress", null));
        door.setSecurityKey(obj.optString("securityKey", null));
        return door;

    } catch (Exception e) {
        e.printStackTrace();
        return null;
    }
}

    public SmartDoor getDoorById(int doorId) {
        try {
            URL url = new URL(BASE_URL + "/get_door_by_id?id=" + doorId);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            int responseCode = conn.getResponseCode();
            if (responseCode != 200)
                return null;

            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
            StringBuilder json = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null)
                json.append(line);
            in.close();
            conn.disconnect();

            JSONObject obj = new JSONObject(json.toString());
            SmartDoor door = new SmartDoor();
            door.setDoorId(obj.getInt("doorId"));
            door.setName(obj.optString("name", null));
            door.setLocation(obj.optString("location", null));
            door.setEspId(obj.optString("espId", null));
            door.setIpAddress(obj.optString("ipAddress", null));
            door.setSecurityKey(obj.optString("securityKey", null)); // ✅ Cập nhật tên mới

            return door;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
