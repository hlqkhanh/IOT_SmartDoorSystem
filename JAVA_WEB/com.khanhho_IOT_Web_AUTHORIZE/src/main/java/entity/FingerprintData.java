package entity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class FingerprintData {
    private int fingerId;           // được gửi từ ESP
    private int doorId;
    private String name;
    private LocalDateTime registerDate;

    public FingerprintData() {
    }

    public FingerprintData(int fingerId, int doorId, String name, LocalDateTime registerDate) {
        this.fingerId = fingerId;
        this.doorId = doorId;
        this.name = name;
        this.registerDate = registerDate;
    }

    public int getFingerId() {
        return fingerId;
    }

    public void setFingerId(int fingerId) {
        this.fingerId = fingerId;
    }

    public int getDoorId() {
        return doorId;
    }

    public void setDoorId(int doorId) {
        this.doorId = doorId;
    }

    

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDateTime getRegisterDate() {
        return registerDate;
    }

    public void setRegisterDate(LocalDateTime registerDate) {
        this.registerDate = registerDate;
    }

    // Format date as string
    public String getFormatedDate() {
        if (registerDate == null)
            return "";
        return registerDate.format(DateTimeFormatter.ofPattern("HH:mm dd/MM/yy"));
    }

    public void setRegisterDateStr(String str) {
        try {
            this.registerDate = LocalDateTime.parse(str, DateTimeFormatter.ISO_DATE_TIME);
        } catch (DateTimeParseException e) {
            System.err.println("Lỗi khi parse registerDate từ chuỗi: " + str);
            this.registerDate = null;
        }
    }
}
