package mz.co.biodiversity.repository.impl;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import mz.co.biodiversity.model.entity.ProductIndicatorEntity;
import mz.co.biodiversity.model.entity.SubprogramProductIndicatorEntity;
import mz.co.biodiversity.repository.ISubprogramProductIndicatorRepository;

@Repository
public class SubprogramProductIndicatorRepositoryImpl implements ISubprogramProductIndicatorRepository
{

	@PersistenceContext
	private EntityManager entityManager;

	@Override
	public List<SubprogramProductIndicatorEntity> findAll()
	{
		return entityManager.createNamedQuery("SubprogramProductIndicatorEntity.findAll", SubprogramProductIndicatorEntity.class).getResultList();
	}

	@Override
	public Optional<SubprogramProductIndicatorEntity> findById(Long id)
	{
		return entityManager.createNamedQuery("SubprogramProductIndicatorEntity.findById", SubprogramProductIndicatorEntity.class).setParameter("id", id)
				.getResultStream().findFirst();
	}

	@Override
	public List<SubprogramProductIndicatorEntity> findBySubprogram(Long subprogramId)
	{
		return entityManager.createNamedQuery("SubprogramProductIndicatorEntity.findBySubprogram", SubprogramProductIndicatorEntity.class)
				.setParameter("subprogramId", subprogramId).getResultList();
	}

	@Override
	public Optional<SubprogramProductIndicatorEntity> findBySubprogramAndIndicator(Long subprogramId, Long productIndicatorId)
	{
		return entityManager.createNamedQuery("SubprogramProductIndicatorEntity.findBySubprogramAndIndicator", SubprogramProductIndicatorEntity.class)
				.setParameter("subprogramId", subprogramId).setParameter("productIndicatorId", productIndicatorId).getResultStream().findFirst();
	}

	@Override
	public List<SubprogramProductIndicatorEntity> findOnlyActive()
	{
		return entityManager.createNamedQuery("SubprogramProductIndicatorEntity.findOnlyActive", SubprogramProductIndicatorEntity.class).getResultList();
	}

	@Override
	public SubprogramProductIndicatorEntity save(SubprogramProductIndicatorEntity entity)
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

	@Override
	public List<ProductIndicatorEntity> findOnlyActivePrograms()
	{
		return entityManager.createNamedQuery("ProductIndicatorEntity.findOnlyActive", ProductIndicatorEntity.class).getResultList();
	}
}