
package service;

import entity.FingerprintData;
import entity.IPAddress;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

public class FingerprintDataService {
    private final String BASE_URL = "http://" + IPAddress.getFLASK_IP();

    public boolean add(FingerprintData fingerprintData) {
        try {
            JSONObject json = new JSONObject();
            json.put("doorId", fingerprintData.getDoorId());
            json.put("fingerId", fingerprintData.getFingerId());
            json.put("name", fingerprintData.getName());
            json.put("registerDate", fingerprintData.getRegisterDate().toString());

            URL url = new URL(BASE_URL + "/add_fingerprint");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(json.toString().getBytes(StandardCharsets.UTF_8));
            }

            return conn.getResponseCode() == 200;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean addAll(List<FingerprintData> list) {
        try {
            JSONArray arr = new JSONArray();
            for (FingerprintData f : list) {
                JSONObject json = new JSONObject();
                json.put("doorId", f.getDoorId());
                json.put("fingerId", f.getFingerId());
                json.put("name", f.getName());
                json.put("registerDate", f.getRegisterDate().toString());
                arr.put(json);
            }

            URL url = new URL(BASE_URL + "/add_all_fingerprints");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(arr.toString().getBytes(StandardCharsets.UTF_8));
            }

            return conn.getResponseCode() == 200;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<FingerprintData> getFingerprintList() {
        List<FingerprintData> list = new ArrayList<>();
        try {
            URL url = new URL(BASE_URL + "/get_all_fingerprints");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder json = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null)
                json.append(line);
            in.close();

            JSONArray arr = new JSONArray(json.toString());
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                FingerprintData data = new FingerprintData();
                data.setFingerId(o.getInt("fingerId")); // 🔁 Tên đúng là fingerId
                data.setDoorId(o.getInt("doorId"));
                data.setName(o.getString("name"));
                data.setRegisterDateStr(o.getString("registerDate"));
                list.add(data);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean isExistedFingerprintId(int doorId, int fingerId) {
        try {
            String urlStr = BASE_URL + "/check_fingerprint_id?doorId=" + doorId + "&fingerId=" + fingerId;
            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            int responseCode = conn.getResponseCode();
            conn.disconnect();
            return responseCode == 200;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public FingerprintData getFingerprintData(int doorId, int fingerId) {
        try {
            String urlStr = BASE_URL + "/get_fingerprint?id=" + doorId + "_" + fingerId;
            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder json = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null)
                json.append(line);
            in.close();

            JSONObject o = new JSONObject(json.toString());
            FingerprintData data = new FingerprintData();
            data.setFingerId(o.getInt("fingerId"));
            data.setDoorId(o.getInt("doorId"));
            data.setName(o.getString("name"));
            data.setRegisterDateStr(o.getString("registerDate"));
            return data;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public String deleteFingerprint(int doorId, int fingerId) {
        if (!isExistedFingerprintId(doorId, fingerId))
            return "Không tìm thấy ID của vân tay";

        try {
            String urlStr = BASE_URL + "/delete_fingerprint?doorId=" + doorId + "&fingerId=" + fingerId;
            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("DELETE");

            BufferedReader in = new BufferedReader(new InputStreamReader(
                    conn.getResponseCode() >= 200 && conn.getResponseCode() < 300
                            ? conn.getInputStream()
                            : conn.getErrorStream(),
                    StandardCharsets.UTF_8));
            StringBuilder result = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null)
                result.append(line);
            in.close();

            return result.toString().contains("xóa khỏi hệ thống")
                    ? "Vân tay đã được xóa khỏi hệ thống"
                    : "Đã có lỗi hệ thống xảy ra";
        } catch (Exception e) {
            e.printStackTrace();
            return "Đã có lỗi hệ thống xảy ra";
        }
    }

    public String deleteAllFingerprint() {
        try {
            URL url = new URL(BASE_URL + "/delete_all_fingerprints");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("DELETE");

            BufferedReader in = new BufferedReader(new InputStreamReader(
                    conn.getResponseCode() >= 200 && conn.getResponseCode() < 300
                            ? conn.getInputStream()
                            : conn.getErrorStream(),
                    StandardCharsets.UTF_8));
            StringBuilder result = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null)
                result.append(line);
            in.close();

            return result.toString().contains("Toàn bộ vân tay đã xóa khỏi hệ thống")
                    ? "Toàn bộ vân tay đã xóa khỏi hệ thống"
                    : "Đã có lỗi hệ thống xảy ra";
        } catch (Exception e) {
            e.printStackTrace();
            return "Đã có lỗi hệ thống xảy ra";
        }
    }

}
