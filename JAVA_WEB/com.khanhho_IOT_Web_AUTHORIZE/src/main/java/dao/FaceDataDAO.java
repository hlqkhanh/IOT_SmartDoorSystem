package dao;

import entity.FaceData;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import java.util.List;
import utils.JPAUtil;

public class FaceDataDAO {

    public List<FaceData> getAll() {
        EntityManager em = JPAUtil.getEntityManager();

        List<FaceData> list = em.createQuery("SELECT c FROM FaceData c", FaceData.class).getResultList();
        em.close();
        return list;

    }
    
    public FaceData getFaceData(int id){
        EntityManager em = JPAUtil.getEntityManager();
        FaceData faceData = em.find(FaceData.class, id);
        em.close();
        return faceData;
    }

    public boolean delete(int id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            FaceData faceData = em.find(FaceData.class, id);
            if (faceData != null) {
                em.remove(faceData);
                em.getTransaction().commit();
                return true;
            } else {
                em.getTransaction().rollback();
                return false;
            }

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
            return false;
        } finally {
            em.close();
        }
    }

    
    public boolean deleteAll() {
    EntityManager em = JPAUtil.getEntityManager();
    try {
        em.getTransaction().begin();

        // Nếu bạn dùng SQL Server: cần tắt FK hoặc dùng TRUNCATE trong lệnh phù hợp
        em.createNativeQuery("TRUNCATE TABLE FaceData").executeUpdate();

        em.getTransaction().commit();
        return true;

    } catch (Exception e) {
        if (em.getTransaction().isActive())
            em.getTransaction().rollback();
        e.printStackTrace();
        return false;
    } finally {
        em.close();
    }
}
}
