package com.example.project.repository;

import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.example.project.entity.ProductEntity;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

@Repository
public class ProductRepository {

    @PersistenceContext
    private EntityManager em;

    public List<ProductEntity> findAllActive() {
        return em.createQuery("SELECT p FROM ProductEntity p WHERE p.isActive = true", ProductEntity.class)
                .getResultList();
    }

    public List<ProductEntity> findAll() {
        return em.createQuery("SELECT p FROM ProductEntity p", ProductEntity.class)
                .getResultList();
    }

    public ProductEntity findById(Long id) {
        return em.find(ProductEntity.class, id);
    }

    @Transactional
    public ProductEntity save(ProductEntity product) {
        if (product.getId() == null) {
            em.persist(product);
            return product;
        } else {
            return em.merge(product);
        }
    }

    public List<ProductEntity> findFiltered(String name, Long categoryId, Boolean inStock,
                                            String sortBy, String sortDir, int page, int size) {
        StringBuilder jpql = new StringBuilder("SELECT p FROM ProductEntity p WHERE p.isActive = true");

        if (name != null && !name.isBlank()) {
            jpql.append(" AND LOWER(p.name) LIKE :name");
        }
        if (categoryId != null) {
            jpql.append(" AND p.category.id = :categoryId");
        }
        if (inStock != null) {
            if (inStock) {
                jpql.append(" AND p.stockQty > 0");
            } else {
                jpql.append(" AND p.stockQty = 0");
            }
        }

        String col = "name".equals(sortBy) ? "p.name" : "p.price";
        String dir = "desc".equalsIgnoreCase(sortDir) ? "DESC" : "ASC";
        jpql.append(" ORDER BY ").append(col).append(" ").append(dir);

        TypedQuery<ProductEntity> query = em.createQuery(jpql.toString(), ProductEntity.class);

        if (name != null && !name.isBlank()) {
            query.setParameter("name", "%" + name.toLowerCase() + "%");
        }
        if (categoryId != null) {
            query.setParameter("categoryId", categoryId);
        }

        query.setFirstResult(page * size);
        query.setMaxResults(size);

        return query.getResultList();
    }

    public long countFiltered(String name, Long categoryId, Boolean inStock) {
        StringBuilder jpql = new StringBuilder("SELECT COUNT(p) FROM ProductEntity p WHERE p.isActive = true");

        if (name != null && !name.isBlank()) {
            jpql.append(" AND LOWER(p.name) LIKE :name");
        }
        if (categoryId != null) {
            jpql.append(" AND p.category.id = :categoryId");
        }
        if (inStock != null) {
            if (inStock) {
                jpql.append(" AND p.stockQty > 0");
            } else {
                jpql.append(" AND p.stockQty = 0");
            }
        }

        TypedQuery<Long> query = em.createQuery(jpql.toString(), Long.class);

        if (name != null && !name.isBlank()) {
            query.setParameter("name", "%" + name.toLowerCase() + "%");
        }
        if (categoryId != null) {
            query.setParameter("categoryId", categoryId);
        }

        return query.getSingleResult();
    }
}
