package com.example.project.repository;

import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.example.project.entity.CategoryEntity;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Repository
public class CategoryRepository {

    @PersistenceContext
    private EntityManager em;

    public List<CategoryEntity> findAll() {
        return em.createQuery("SELECT c FROM CategoryEntity c ORDER BY c.name", CategoryEntity.class)
                .getResultList();
    }

    public CategoryEntity findById(Long id) {
        return em.find(CategoryEntity.class, id);
    }

    @Transactional
    public CategoryEntity save(CategoryEntity category) {
        if (category.getId() == null) {
            em.persist(category);
            return category;
        } else {
            return em.merge(category);
        }
    }
}
