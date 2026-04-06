
package utils;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;


public class JPAUtil {
    public static final EntityManagerFactory emf = Persistence.createEntityManagerFactory("com.khanhho.IOT_Web");;
   

    private JPAUtil() {
    }
    
    public static EntityManager getEntityManager(){
        return emf.createEntityManager();
    }
    
    public static void shutdown(){
        emf.close();
    }
}
