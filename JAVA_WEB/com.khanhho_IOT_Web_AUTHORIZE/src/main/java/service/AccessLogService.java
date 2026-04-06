package service;

import com.fasterxml.jackson.core.JsonParser;
import dao.AccessLogDAO;
import entity.AccessLog;
import entity.IPAddress;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonValue;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

public class AccessLogService {

    private static String FLASK_IP = IPAddress.getFLASK_IP();
    private static String NGROKK_TOMCAT_SERVER = IPAddress.getNGROK_TOMCAT_SERVER();
    private static String NGROKK_FLASK_SERVER = IPAddress.getNGROK_FLASK_SERVER();

    public static List<AccessLog> getAccessLogList() {
        return getLogsFromUrl("http://" + FLASK_IP + "/get_access_logs");
    }

    public static List<AccessLog> getByDateRange(LocalDate from, LocalDate to) {
        String url = String.format("http://%s/get_access_logs?from=%s&to=%s", FLASK_IP, from, to);
        return getLogsFromUrl(url);
    }

    private static List<AccessLog> getLogsFromUrl(String urlStr) {
        List<AccessLog> logs = new ArrayList<>();
        try {
            URL url = new URL(urlStr);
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
                AccessLog log = new AccessLog();

                log.setType(o.optString("type", null));
                log.setMethod(o.optString("method", null));
                log.setName(o.optString("name", null));
                log.setImagePath(o.optString("imagePath", null));

                // 🔁 Mới: nếu bạn có thêm doorId trong AccessLog
                if (o.has("doorId")) {
                    log.setDoorId(o.getInt("doorId"));
                }

                try {
                    String timeStr = o.getString("accessTime");

                    // Bỏ phần micro giây (giữ lại tối đa 3 chữ số phần thập phân)
                    if (timeStr.contains(".")) {
                        int dotIndex = timeStr.indexOf(".");
                        int endIndex = dotIndex + 4; // giữ lại 3 chữ số sau dấu chấm
                        if (endIndex > timeStr.length()) {
                            endIndex = timeStr.length();
                        }
                        timeStr = timeStr.substring(0, endIndex);
                    }

                    // Parse chuỗi dạng "2025-07-16T19:38:11.761"
                    LocalDateTime ldt = LocalDateTime.parse(timeStr);
                    log.setTime(Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant()));

                } catch (Exception e) {
                    System.err.println("❌ Lỗi parse accessTime: " + e.getMessage());
                    log.setTime(null);
                }

                logs.add(log);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return logs;
    }
}
