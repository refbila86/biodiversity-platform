package mz.co.biodiversity.repository.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.util.List;
import org.springframework.stereotype.Repository;
import mz.co.biodiversity.model.entity.PillarImpactIndicatorEntity;
import mz.co.biodiversity.repository.IPillarImpactIndicatorRepository;

@Repository
public class PillarImpactIndicatorRepositoryImpl implements IPillarImpactIndicatorRepository
{

	@PersistenceContext
	private EntityManager entityManager;

	@Override
	public PillarImpactIndicatorEntity save(PillarImpactIndicatorEntity entity)
	{
		entityManager.persist(entity);
		return entity;
	}

	@Override
	public PillarImpactIndicatorEntity update(PillarImpactIndicatorEntity entity)
	{
		return entityManager.merge(entity);
	}

	@Override
	public void delete(Long id)
	{
		PillarImpactIndicatorEntity entity = findById(id);
		if (entity != null)
		{
			entityManager.remove(entity);
		}
	}

	@Override
	public void deleteByPillarAndIndicator(Long pillarId, Long indicatorId)
	{
		entityManager.createNamedQuery("PillarImpactIndicatorEntity.deleteByPillarAndIndicator").setParameter("pillarId", pillarId)
				.setParameter("indicatorId", indicatorId).executeUpdate();
	}

	@Override
	public PillarImpactIndicatorEntity findById(Long id)
	{
		return entityManager.find(PillarImpactIndicatorEntity.class, id);
	}

	@Override
	public List<PillarImpactIndicatorEntity> findAll()
	{
		TypedQuery<PillarImpactIndicatorEntity> query = entityManager.createNamedQuery("PillarImpactIndicatorEntity.findAll",
				PillarImpactIndicatorEntity.class);
		return query.getResultList();
	}

	@Override
	public List<PillarImpactIndicatorEntity> findByPillarId(Long pillarId)
	{
		TypedQuery<PillarImpactIndicatorEntity> query = entityManager.createNamedQuery("PillarImpactIndicatorEntity.findByPillar",
				PillarImpactIndicatorEntity.class);
		query.setParameter("pillarId", pillarId);
		return query.getResultList();
	}

	@Override
	public List<PillarImpactIndicatorEntity> findByIndicatorId(Long indicatorId)
	{
		TypedQuery<PillarImpactIndicatorEntity> query = entityManager.createNamedQuery("PillarImpactIndicatorEntity.findByIndicator",
				PillarImpactIndicatorEntity.class);
		query.setParameter("indicatorId", indicatorId);
		return query.getResultList();
	}

	@Override
	public PillarImpactIndicatorEntity findByPillarIdAndIndicatorId(Long pillarId, Long indicatorId)
	{
		TypedQuery<PillarImpactIndicatorEntity> query = entityManager.createNamedQuery("PillarImpactIndicatorEntity.findByPillarAndIndicator",
				PillarImpactIndicatorEntity.class);
		query.setParameter("pillarId", pillarId);
		query.setParameter("indicatorId", indicatorId);
		List<PillarImpactIndicatorEntity> result = query.getResultList();
		return result.isEmpty() ? null : result.get(0);
	}

	@Override
	public boolean existsByPillarIdAndIndicatorId(Long pillarId, Long indicatorId)
	{
		return findByPillarIdAndIndicatorId(pillarId, indicatorId) != null;
	}

	@Override
	public long countByPillarId(Long pillarId)
	{
		TypedQuery<Long> query = entityManager.createNamedQuery("PillarImpactIndicatorEntity.countByPillar", Long.class);
		query.setParameter("pillarId", pillarId);
		return query.getSingleResult();
	}
}