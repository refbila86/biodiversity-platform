package mz.co.biodiversity.repository.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import mz.co.biodiversity.model.entity.ActionPlannedEntity;
import mz.co.biodiversity.repository.IActionPlannedRepository;

@Repository
public class ActionPlannedRepositoryImpl implements IActionPlannedRepository
{
	@PersistenceContext
	private EntityManager em;

	@Override
	public List<ActionPlannedEntity> findAll()
	{
		TypedQuery<ActionPlannedEntity> q = em.createNamedQuery("ActionPlanned.findAll", ActionPlannedEntity.class);
		return q.getResultList();
	}

	@Override
	public Optional<ActionPlannedEntity> findById(Long id)
	{
		return Optional.ofNullable(em.find(ActionPlannedEntity.class, id));
	}

	@Override
	public List<ActionPlannedEntity> findByAction(Long actionId)
	{
		TypedQuery<ActionPlannedEntity> q = em.createNamedQuery("ActionPlanned.findByAction", ActionPlannedEntity.class);
		q.setParameter("actionId", actionId);
		return q.getResultList();
	}

	@Override
	public Optional<ActionPlannedEntity> findByActionAndTarget(Long actionId, Long targetId)
	{
		List<ActionPlannedEntity> list = em
				.createQuery("SELECT a FROM ActionPlannedEntity a WHERE a.action.id = :actionId AND a.target.id = :targetId", ActionPlannedEntity.class)
				.setParameter("actionId", actionId).setParameter("targetId", targetId).getResultList();
		return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
	}

	@Override
	public ActionPlannedEntity save(ActionPlannedEntity entity)
	{
		if (entity.getId() == null)
		{
			em.persist(entity);
			return entity;
		}
		return em.merge(entity);
	}

	@Override
	public void delete(Long id)
	{
		ActionPlannedEntity e = em.find(ActionPlannedEntity.class, id);
		if (e != null)
		{
			em.remove(e);
		}
	}

	@Override
	public long countAll()
	{
		return em.createQuery("SELECT COUNT(a) FROM ActionPlannedEntity a", Long.class).getSingleResult();
	}

	@Override
	public List<ActionPlannedEntity> findByActionId(Long actionId)
	{
		return em.createNamedQuery("ActionPlannedEntity.findByActionId", ActionPlannedEntity.class).setParameter("actionId", actionId).getResultList();
	}
}