package entity;

import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.Date;

public class AccessLog {
    private int logId;
    private int doorId;
    private String type;
    private String method;
    private String name;
    private String imagePath;
    private Date accessTime;

    public AccessLog() {
    }

    public AccessLog(int logId, int doorId, String type, String method, String name, String imagePath, Date accessTime) {
        this.logId = logId;
        this.doorId = doorId;
        this.type = type;
        this.method = method;
        this.name = name;
        this.imagePath = imagePath;
        this.accessTime = accessTime;
    }
    
    

    public AccessLog(String type, String method, String name, Date time, String imagePath) {
        this.type = type;
        this.method = method;
        this.name = name;
        this.accessTime = time;
        this.imagePath = imagePath;
    }

    
    // Getters & Setters

    public int getLogId() {
        return logId;
    }

    public void setLogId(int logId) {
        this.logId = logId;
    }

    public int getDoorId() {
        return doorId;
    }

    public void setDoorId(int doorId) {
        this.doorId = doorId;
    }
    
    
    
    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Date getTime() {
        return accessTime;
    }

    public void setTime(Date time) {
        this.accessTime = time;
    }

    public void setTimeFromISOString(String isoString) {
        this.accessTime = Date.from(Instant.parse(isoString));
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public String getFormatedDate() {
        if (accessTime == null) return "";
        SimpleDateFormat sdf = new SimpleDateFormat("H:mm dd/MM/yyyy");
        return sdf.format(accessTime);
    }
}
