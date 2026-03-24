package com.example.project.repository;

import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.example.project.entity.OrderEntity;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Repository
public class OrderRepository {

    @PersistenceContext
    private EntityManager em;

    public OrderEntity findById(Long id) {
        List<OrderEntity> results = em.createQuery(
                "SELECT o FROM OrderEntity o JOIN FETCH o.customer WHERE o.id = :id", OrderEntity.class)
                .setParameter("id", id)
                .getResultList();
        return results.isEmpty() ? null : results.get(0);
    }

    public List<OrderEntity> findByCustomerId(Long customerId, int page, int size) {
        return em.createQuery("SELECT o FROM OrderEntity o WHERE o.customer.id = :cid ORDER BY o.createdAt DESC", OrderEntity.class)
                .setParameter("cid", customerId)
                .setFirstResult(page * size)
                .setMaxResults(size)
                .getResultList();
    }

    public long countByCustomerId(Long customerId) {
        return em.createQuery("SELECT COUNT(o) FROM OrderEntity o WHERE o.customer.id = :cid", Long.class)
                .setParameter("cid", customerId)
                .getSingleResult();
    }

    public List<OrderEntity> findAllPaged(int page, int size) {
        return em.createQuery("SELECT o FROM OrderEntity o ORDER BY o.createdAt DESC", OrderEntity.class)
                .setFirstResult(page * size)
                .setMaxResults(size)
                .getResultList();
    }

    public long countAll() {
        return em.createQuery("SELECT COUNT(o) FROM OrderEntity o", Long.class)
                .getSingleResult();
    }

    @Transactional
    public OrderEntity save(OrderEntity order) {
        if (order.getId() == null) {
            em.persist(order);
            return order;
        } else {
            return em.merge(order);
        }
    }
}
