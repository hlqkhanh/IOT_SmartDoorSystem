
package entity;

import service.SmartDoorService;


public class IPAddress {
    private static String ESP_IP = "";
    private static String FLASK_IP = "127.0.0.1:5000";
    private static String NGROK_FLASK_SERVER = "b8337038d250.ngrok-free.app"; //5000
    private static String NGROK_TOMCAT_SERVER = "a39039313f96.ngrok-free.app"; //8080
    private static String NGROK_ESP_SERVER = "94d61bae42a6.ngrok-free.app"; //80
    
    
    private IPAddress(){
        
    }

    public static String getESP_IP() {
        return ESP_IP;
    }

    public static void setESP_IP(String ESP_IP) {
        IPAddress.ESP_IP = ESP_IP;
    }

    public static String getFLASK_IP() {
        return FLASK_IP;
    }

    public static void setFLASK_IP(String FLASK_IP) {
        IPAddress.FLASK_IP = FLASK_IP;
    }

    public static String getNGROK_FLASK_SERVER() {
        return NGROK_FLASK_SERVER;
    }

    public static void setNGROK_FLASK_SERVER(String NGROK_FLASK_SERVER) {
        IPAddress.NGROK_FLASK_SERVER = NGROK_FLASK_SERVER;
    }

    public static String getNGROK_TOMCAT_SERVER() {
        return NGROK_TOMCAT_SERVER;
    }

    public static void setNGROK_TOMCAT_SERVER(String NGROK_TOMCAT_SERVER) {
        IPAddress.NGROK_TOMCAT_SERVER = NGROK_TOMCAT_SERVER;
    }

    public static String getNGROK_ESP_SERVER() {
        return NGROK_ESP_SERVER;
    }

    public static void setNGROK_ESP_SERVER(String NGROK_ESP_SERVER) {
        IPAddress.NGROK_ESP_SERVER = NGROK_ESP_SERVER;
    }
    
    
    
}
