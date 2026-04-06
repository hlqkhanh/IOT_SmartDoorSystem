
package entity;

public class SmartDoor {
    private int doorId;
    private String name;
    private String location;
    private String espId;
    private String ipAddress;
    private String securityKey;

    // Getters & Setters

    public SmartDoor() {
    }

    public SmartDoor(int doorId, String name, String location, String espId, String ipAddress, String securityKey) {
        this.doorId = doorId;
        this.name = name;
        this.location = location;
        this.espId = espId;
        this.ipAddress = ipAddress;
        this.securityKey = securityKey;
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

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getEspId() {
        return espId;
    }

    public void setEspId(String espId) {
        this.espId = espId;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getSecurityKey() {
        return securityKey;
    }

    public void setSecurityKey(String securityKey) {
        this.securityKey = securityKey;
    }

    
    
    
}
