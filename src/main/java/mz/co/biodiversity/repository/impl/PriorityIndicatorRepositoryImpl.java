package mz.co.biodiversity.repository.impl;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import mz.co.biodiversity.model.entity.PriorityIndicatorEntity;
import mz.co.biodiversity.repository.IPriorityIndicatorRepository;

@Repository
@Transactional
public class PriorityIndicatorRepositoryImpl implements IPriorityIndicatorRepository
{

	@PersistenceContext
	private EntityManager entityManager;

	@Override
	public List<PriorityIndicatorEntity> findAll()
	{
		return entityManager.createNamedQuery("PriorityIndicatorEntity.findAll", PriorityIndicatorEntity.class).getResultList();
	}

	@Override
	public List<PriorityIndicatorEntity> findAllActive()
	{
		return entityManager.createNamedQuery("PriorityIndicatorEntity.findAllActive", PriorityIndicatorEntity.class).getResultList();
	}

	@Override
	public Optional<PriorityIndicatorEntity> findById(Long id)
	{
		return Optional.ofNullable(entityManager.find(PriorityIndicatorEntity.class, id));
	}

	@Override
	public PriorityIndicatorEntity save(PriorityIndicatorEntity entity)
	{
		if (entity.getId() == null)
		{
			entityManager.persist(entity);
			return entity;
		}
		return entityManager.merge(entity);
	}

	@Override
	public void deleteById(Long id)
	{
		PriorityIndicatorEntity entity = entityManager.find(PriorityIndicatorEntity.class, id);
		if (entity != null)
		{
			entityManager.remove(entity);
		}
	}
}