package com.example.project.repository;

import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.example.project.entity.OrderItemEntity;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Repository
public class OrderItemRepository {

    @PersistenceContext
    private EntityManager em;

    public List<OrderItemEntity> findByOrderId(Long orderId) {
        return em.createQuery("SELECT oi FROM OrderItemEntity oi JOIN FETCH oi.product WHERE oi.order.id = :oid", OrderItemEntity.class)
                .setParameter("oid", orderId)
                .getResultList();
    }

    @Transactional
    public OrderItemEntity save(OrderItemEntity item) {
        if (item.getId() == null) {
            em.persist(item);
            return item;
        } else {
            return em.merge(item);
        }
    }
}
