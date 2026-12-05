package mz.co.biodiversity.repository.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import mz.co.biodiversity.model.entity.ActionTargetEntity;
import mz.co.biodiversity.repository.IActionTargetRepository;

@Repository
public class ActionTargetRepositoryImpl implements IActionTargetRepository
{
	@PersistenceContext
	private EntityManager entityManager;

	@Override
	public List<ActionTargetEntity> findAll()
	{
		return entityManager.createNamedQuery("ActionTargetEntity.findAll", ActionTargetEntity.class).getResultList();
	}

	@Override
	public List<ActionTargetEntity> findAllOrdered()
	{
		return entityManager.createNamedQuery("ActionTargetEntity.findAllOrdered", ActionTargetEntity.class).getResultList();
	}

	@Override
	public long countAll()
	{
		return entityManager.createNamedQuery("ActionTargetEntity.countAll", Long.class).getSingleResult();
	}

	@Override
	public List<ActionTargetEntity> findByActionId(Long actionId)
	{
		return entityManager.createNamedQuery("ActionTargetEntity.findByActionId", ActionTargetEntity.class).setParameter("actionId", actionId).getResultList();
	}

	@Override
	public List<ActionTargetEntity> findByTargetId(Long targetId)
	{
		return entityManager.createNamedQuery("ActionTargetEntity.findByTargetId", ActionTargetEntity.class).setParameter("targetId", targetId).getResultList();
	}

	@Override
	public Optional<ActionTargetEntity> findById(Long id)
	{
		return Optional.ofNullable(entityManager.find(ActionTargetEntity.class, id));
	}

	@Override
	public ActionTargetEntity save(ActionTargetEntity entity)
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
		ActionTargetEntity entity = entityManager.find(ActionTargetEntity.class, id);
		if (entity != null)
		{
			entityManager.remove(entity);
		}
	}

	@Override
	public List<ActionTargetEntity> findByAction(Long actionId)
	{
		return entityManager.createNamedQuery("ActionTargetEntity.findByAction", ActionTargetEntity.class).setParameter("actionId", actionId).getResultList();
	}
}