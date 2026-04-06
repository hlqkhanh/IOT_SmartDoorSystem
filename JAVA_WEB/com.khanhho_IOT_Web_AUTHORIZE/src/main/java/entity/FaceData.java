
package entity;




public class FaceData {
    private int faceId;
    private int doorId;
    private String faceName;
    private String encoding;
    private String registerDate; // ISO format

    public FaceData() {
    }

    public FaceData(int faceId, int doorId, String faceName, String encoding, String registerDate) {
        this.faceId = faceId;
        this.doorId = doorId;
        this.faceName = faceName;
        this.encoding = encoding;
        this.registerDate = registerDate;
    }

    public int getFaceId() {
        return faceId;
    }

    public void setFaceId(int faceId) {
        this.faceId = faceId;
    }

    public int getDoorId() {
        return doorId;
    }

    public void setDoorId(int doorId) {
        this.doorId = doorId;
    }

    public String getEncoding() {
        return encoding;
    }

    public void setEncoding(String encoding) {
        this.encoding = encoding;
    }

    

    public String getFaceName() {
        return faceName;
    }

    public void setFaceName(String faceName) {
        this.faceName = faceName;
    }

    public String getRegisterDate() {
        return registerDate;
    }

    public void setRegisterDate(String registerDate) {
        this.registerDate = registerDate;
    }
    
    
}
