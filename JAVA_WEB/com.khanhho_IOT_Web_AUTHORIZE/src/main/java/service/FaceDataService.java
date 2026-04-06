package service;

import dao.FaceDataDAO;
import entity.FaceData;
import entity.IPAddress;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

public class FaceDataService {

    private static String FLASK_IP = IPAddress.getFLASK_IP();
    private static String NGROKK_TOMCAT_SERVER = IPAddress.getNGROK_TOMCAT_SERVER();
    private static String NGROKK_FLASK_SERVER = IPAddress.getNGROK_FLASK_SERVER();

    public List<FaceData> getFaceDataList() {
        List<FaceData> list = new ArrayList<>();
        try {
            URL url = new URL("http://" + FLASK_IP + "/get_face_data_list");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder json = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null) {
                json.append(line);
            }
            in.close();

            JSONArray arr = new JSONArray(json.toString());
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                FaceData fd = new FaceData();
                fd.setFaceId(o.optInt("faceId"));
                fd.setDoorId(o.optInt("doorId"));
                fd.setFaceName(o.optString("faceName"));
                fd.setEncoding(o.optString("encoding"));
                try {
                    String dateStr = o.optString("registerDate");
                    DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
                    DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy");

                    LocalDateTime dateTime = LocalDateTime.parse(dateStr.substring(0, 19), inputFormatter);
                    String formattedDate = dateTime.format(outputFormatter);

                    fd.setRegisterDate(formattedDate);
                } catch (Exception ex) {
                    fd.setRegisterDate(o.optString("registerDate"));
                }
                list.add(fd);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean isExistedFaceId(int faceId) {
        try {
            String urlStr = "http://" + IPAddress.getFLASK_IP() + "/check_face_id?id=" + faceId;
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

    public String deleteFaceData(int faceId) {
        if (!isExistedFaceId(faceId)) {
            return "Không tìm thấy ID của khuôn mặt";
        }

        try {
            String urlStr = "http://" + IPAddress.getFLASK_IP() + "/delete_face?id=" + faceId;
            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("DELETE");

            int responseCode = conn.getResponseCode();
            BufferedReader in = new BufferedReader(new InputStreamReader(
                    responseCode >= 200 && responseCode < 300
                            ? conn.getInputStream()
                            : conn.getErrorStream(),
                    "UTF-8"));

            StringBuilder result = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null) {
                result.append(line);
            }
            in.close();
            conn.disconnect();

            String response = result.toString();
            if (response.contains("xóa khỏi hệ thống")) {
                return "FaceId đã được xóa khỏi hệ thống";
            }

            return "Đã có lỗi hệ thống xảy ra";
        } catch (Exception e) {
            e.printStackTrace();
            return "Đã có lỗi hệ thống xảy ra";
        }
    }

    public String deleteAllFaceDate() {
        try {
            String urlStr = "http://" + IPAddress.getFLASK_IP() + "/delete_all_faces";
            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("DELETE");

            int responseCode = conn.getResponseCode();
            BufferedReader in = new BufferedReader(new InputStreamReader(
                    responseCode >= 200 && responseCode < 300
                            ? conn.getInputStream()
                            : conn.getErrorStream(),
                    "UTF-8"));

            StringBuilder result = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null) {
                result.append(line);
            }
            in.close();
            conn.disconnect();

            String response = result.toString();
            if (response.contains("Toàn bộ FaceID đã xóa khỏi hệ thống")) {
                return "Toàn bộ FaceID đã xóa khỏi hệ thống";
            }

            return "Đã có lỗi hệ thống xảy ra";
        } catch (Exception e) {
            e.printStackTrace();
            return "Đã có lỗi hệ thống xảy ra";
        }
    }

}
