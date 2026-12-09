package mz.co.biodiversity.repository.impl;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import mz.co.biodiversity.model.entity.RoleEntity;
import mz.co.biodiversity.repository.IRoleRepository;

@Repository
public class RoleRepositoryImpl implements IRoleRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<RoleEntity> findAll() {
        return entityManager.createNamedQuery("RoleEntity.findAll", RoleEntity.class)
                .getResultList();
    }

    @Override
    public Optional<RoleEntity> findById(Long id) {
        return entityManager.createNamedQuery("RoleEntity.findById", RoleEntity.class)
                .setParameter("id", id)
                .getResultStream()
                .findFirst();
    }

    @Override
    public long countAll() {
        return entityManager.createNamedQuery("RoleEntity.countAll", Long.class)
                .getSingleResult();
    }

    @Override
    public Optional<RoleEntity> findByCode(String code) {
        return entityManager.createNamedQuery("RoleEntity.findByCode", RoleEntity.class)
                .setParameter("code", code)
                .getResultStream()
                .findFirst();
    }

    @Override
    public RoleEntity save(RoleEntity entity) {
        entityManager.persist(entity);
        return entity;
    }

    @Override
    public RoleEntity update(RoleEntity entity) {
        return entityManager.merge(entity);
    }

    @Override
    public void delete(RoleEntity entity) {
        RoleEntity managed = entityManager.contains(entity) ? entity : entityManager.merge(entity);
        entityManager.remove(managed);
    }
}