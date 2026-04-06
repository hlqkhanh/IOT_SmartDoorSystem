package dao;

import entity.AccessLog;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import utils.JPAUtil;

public class AccessLogDAO {

    public List<AccessLog> getAll() {
        EntityManager em = JPAUtil.getEntityManager();

        List<AccessLog> list = em.createQuery(
                "SELECT c FROM AccessLog c ORDER BY c.time DESC", AccessLog.class
        ).getResultList();

        em.close();
        return list;
    }

    public List<AccessLog> getByDateRange(LocalDate from, LocalDate to) {
        EntityManager em = JPAUtil.getEntityManager();
        String jpql = "SELECT a FROM AccessLog a WHERE a.time BETWEEN :from AND :to ORDER BY a.time DESC";

        // Convert LocalDate -> java.util.Date
        Date fromDate = java.sql.Timestamp.valueOf(from.atStartOfDay());
        Date toDate = java.sql.Timestamp.valueOf(to.atTime(23, 59, 59));

        List<AccessLog> list = em.createQuery(jpql, AccessLog.class)
                .setParameter("from", fromDate)
                .setParameter("to", toDate)
                .getResultList();

        em.close();
        return list;
    }
}
