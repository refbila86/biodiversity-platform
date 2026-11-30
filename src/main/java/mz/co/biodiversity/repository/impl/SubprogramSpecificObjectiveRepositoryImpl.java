package mz.co.biodiversity.repository.impl;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import mz.co.biodiversity.model.entity.SubprogramSpecificObjectiveEntity;
import mz.co.biodiversity.repository.ISubprogramSpecificObjectiveRepository;

@Repository
public class SubprogramSpecificObjectiveRepositoryImpl implements ISubprogramSpecificObjectiveRepository
{

	@PersistenceContext
	private EntityManager entityManager;

	@Override
	public List<SubprogramSpecificObjectiveEntity> findAll()
	{
		return entityManager.createNamedQuery("SubprogramSpecificObjectiveEntity.findAll", SubprogramSpecificObjectiveEntity.class)
				.getResultList();
	}

	@Override
	public Optional<SubprogramSpecificObjectiveEntity> findById(Long id)
	{
		return entityManager.createNamedQuery("SubprogramSpecificObjectiveEntity.findById", SubprogramSpecificObjectiveEntity.class)
				.setParameter("id", id)
				.getResultStream()
				.findFirst();
	}

	@Override
	public List<SubprogramSpecificObjectiveEntity> findBySubprogram(Long subprogramId)
	{
		return entityManager.createNamedQuery("SubprogramSpecificObjectiveEntity.findBySubprogram", SubprogramSpecificObjectiveEntity.class)
				.setParameter("subprogramId", subprogramId)
				.getResultList();
	}

	@Override
	public List<SubprogramSpecificObjectiveEntity> findOnlyActive()
	{
		return entityManager.createNamedQuery("SubprogramSpecificObjectiveEntity.findOnlyActive", SubprogramSpecificObjectiveEntity.class)
				.getResultList();
	}

	@Override
	public SubprogramSpecificObjectiveEntity save(SubprogramSpecificObjectiveEntity entity)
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
		findById(id).ifPresent(entityManager::remove);
	}
}