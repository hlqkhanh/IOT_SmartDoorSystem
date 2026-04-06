
package entity;

public class SecurityKey {
    private static String SECURITY_KEY = "12345678";
    
    private SecurityKey(){
        
    }

    public static String getSECURITY_KEY() {
        return SECURITY_KEY;
    }
    
    public static void setSECURITY_KEY(String key) {
        SECURITY_KEY = key;
    }

    
}
