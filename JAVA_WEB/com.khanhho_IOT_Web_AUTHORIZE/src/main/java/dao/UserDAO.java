/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import entity.User;
import jakarta.persistence.EntityManager;
import utils.JPAUtil;


public class UserDAO {
    
    public boolean add(User user){
        EntityManager em = JPAUtil.getEntityManager();
        
        try {
            em.getTransaction().begin();
            em.persist(user);
            em.getTransaction().commit();
            return true;
        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace();
            return false;
        } finally {
            em.close();
        }
    }
    
    public User getUser(String username){
        EntityManager em = JPAUtil.getEntityManager();
        
        User user = em.find(User.class, username);
        
        em.close();
        return user;
    }
}
