package mz.co.biodiversity.repository.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import mz.co.biodiversity.model.entity.PillarSpecificObjectiveEntity;
import mz.co.biodiversity.repository.IPillarSpecificObjectiveRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class PillarSpecificObjectiveRepositoryImpl implements IPillarSpecificObjectiveRepository
{
    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public PillarSpecificObjectiveEntity save(PillarSpecificObjectiveEntity entity)
    {
        if (entity.getId() == null)
        {
            entityManager.persist(entity);
            return entity;
        }
        return entityManager.merge(entity);
    }

    @Override
    public PillarSpecificObjectiveEntity findById(Long id)
    {
        return entityManager.createNamedQuery("PillarSpecificObjective.findById", PillarSpecificObjectiveEntity.class)
            .setParameter("id", id)
            .getResultStream()
            .findFirst()
            .orElse(null);
    }

    @Override
    public List<PillarSpecificObjectiveEntity> findAll()
    {
        return entityManager.createNamedQuery("PillarSpecificObjective.findAll", PillarSpecificObjectiveEntity.class)
            .getResultList();
    }

    @Override
    public List<PillarSpecificObjectiveEntity> findByPillarId(Long pillarId)
    {
        return entityManager.createNamedQuery("PillarSpecificObjective.findByPillarId", PillarSpecificObjectiveEntity.class)
            .setParameter("pillarId", pillarId)
            .getResultList();
    }

    @Override
    public List<PillarSpecificObjectiveEntity> findActiveByPillarId(Long pillarId)
    {
        return entityManager.createNamedQuery("PillarSpecificObjective.findActiveByPillarId", PillarSpecificObjectiveEntity.class)
            .setParameter("pillarId", pillarId)
            .getResultList();
    }

    @Override
    public long countByPillarId(Long pillarId)
    {
        return entityManager.createNamedQuery("PillarSpecificObjective.countByPillarId", Long.class)
            .setParameter("pillarId", pillarId)
            .getSingleResult();
    }

    @Override
    public void delete(Long id)
    {
        PillarSpecificObjectiveEntity entity = findById(id);
        if (entity != null)
        {
            entityManager.remove(entity);
        }
    }
}