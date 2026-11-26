package mz.co.biodiversity.repository.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import mz.co.biodiversity.model.entity.ImpactIndicatorEntity;
import mz.co.biodiversity.repository.IImpactIndicatorRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
@Transactional
public class ImpactIndicatorRepositoryImpl implements IImpactIndicatorRepository {

    @PersistenceContext
    private EntityManager em;

    @Override
    public List<ImpactIndicatorEntity> findAll() {
        return em.createNamedQuery("ImpactIndicator.findAll", ImpactIndicatorEntity.class).getResultList();
    }

    @Override
    public ImpactIndicatorEntity findById(Long id) {
        List<ImpactIndicatorEntity> list = em.createNamedQuery("ImpactIndicator.findById", ImpactIndicatorEntity.class)
                .setParameter("id", id).getResultList();
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public long countAll() {
        return em.createNamedQuery("ImpactIndicator.countAll", Long.class).getSingleResult();
    }

    @Override
    public List<ImpactIndicatorEntity> findByName(String name) {
        return em.createNamedQuery("ImpactIndicator.findByName", ImpactIndicatorEntity.class)
                .setParameter("name", name).getResultList();
    }

    @Override
    public List<ImpactIndicatorEntity> findByActive(Boolean active) {
        return em.createNamedQuery("ImpactIndicator.findByActive", ImpactIndicatorEntity.class)
                .setParameter("active", active).getResultList();
    }

    @Override
    public List<ImpactIndicatorEntity> findByYear(Integer year) {
        return em.createNamedQuery("ImpactIndicator.findByYear", ImpactIndicatorEntity.class)
                .setParameter("year", year).getResultList();
    }

    @Override
    public List<ImpactIndicatorEntity> findByMeasureUnit(Long measureUnitId) {
        return em.createNamedQuery("ImpactIndicator.findByMeasureUnit", ImpactIndicatorEntity.class)
                .setParameter("measureUnitId", measureUnitId).getResultList();
    }

    @Override
    public ImpactIndicatorEntity save(ImpactIndicatorEntity entity) {
        if (entity.getId() == null) {
            em.persist(entity);
            return entity;
        }
        return em.merge(entity);
    }

    @Override
    public void deleteById(Long id) {
        ImpactIndicatorEntity e = em.find(ImpactIndicatorEntity.class, id);
        if (e != null) em.remove(e);
    }
}