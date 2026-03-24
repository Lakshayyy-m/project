package com.example.project.repository;

import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.example.project.entity.UserEntity;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Repository
public class UserRepository {

    @PersistenceContext
    private EntityManager em;

    public List<UserEntity> findAll() {
        return em
                .createQuery("SELECT u FROM UserEntity u", UserEntity.class)
                .getResultList();
    }

    public UserEntity findById(Long id) {
        return em.find(UserEntity.class, id);
    }

    public UserEntity findByEmail(String email) {
        List<UserEntity> results = em
                .createQuery("SELECT u FROM UserEntity u WHERE u.email = :email", UserEntity.class)
                .setParameter("email", email)
                .getResultList();
        return results.isEmpty() ? null : results.get(0);
    }

    @Transactional
    public UserEntity save(UserEntity user) {
        if (user.getId() == null) {
            em.persist(user);
            return user;
        } else {
            return em.merge(user);
        }
    }

    @Transactional
    public void deleteById(Long id) {
        UserEntity user = em.find(UserEntity.class, id);
        if (user != null) {
            em.remove(user);
        }
    }
}
