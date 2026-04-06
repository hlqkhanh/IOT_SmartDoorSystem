package dao;

import entity.FingerprintData;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;
import utils.JPAUtil;

public class FingerprintDataDAO {

    public boolean add(FingerprintData data) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();
            em.persist(data);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            e.printStackTrace();
        } finally {
            em.close();
        }

        return false;
    }
    
    public boolean addAll(List<FingerprintData> list){
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            for (FingerprintData fingerprintData : list) {
                em.persist(fingerprintData);
            }
            em.getTransaction().commit();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            em.getTransaction().rollback();
        }finally{
            em.close();
        }
        return false;
    }

    public List<FingerprintData> getAll() {
        EntityManager em = JPAUtil.getEntityManager();

        String SQL = "SELECT c FROM FingerprintData c";
        List<FingerprintData> list = em.createQuery(SQL, FingerprintData.class).getResultList();

        return list;
    }

    public boolean delete(int id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            FingerprintData faceData = em.find(FingerprintData.class, id);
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

    public FingerprintData getFingerprint(int id) {
        EntityManager em = JPAUtil.getEntityManager();
        FingerprintData fingerprintData = em.find(FingerprintData.class, id);
        em.close();
        return fingerprintData;
    }

    public boolean deleteAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            // Nếu bạn dùng SQL Server: cần tắt FK hoặc dùng TRUNCATE trong lệnh phù hợp
            em.createNativeQuery("TRUNCATE TABLE FingerprintData").executeUpdate();

            em.getTransaction().commit();
            return true;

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
    
}
