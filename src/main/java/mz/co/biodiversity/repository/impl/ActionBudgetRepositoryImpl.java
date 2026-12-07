package mz.co.biodiversity.repository.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;
import mz.co.biodiversity.model.entity.ActionBudgetEntity;
import mz.co.biodiversity.repository.IActionBudgetRepository;
import org.springframework.stereotype.Repository;

@Repository
public class ActionBudgetRepositoryImpl implements IActionBudgetRepository
{

	@PersistenceContext
	private EntityManager entityManager;

	@Override
	public List<ActionBudgetEntity> findAll()
	{
		return entityManager.createNamedQuery("ActionBudgetEntity.findAll", ActionBudgetEntity.class).getResultList();
	}

	@Override
	public long countAll()
	{
		return entityManager.createNamedQuery("ActionBudgetEntity.countAll", Long.class).getSingleResult();
	}

	@Override
	public Optional<ActionBudgetEntity> findById(Long id)
	{
		List<ActionBudgetEntity> result = entityManager.createNamedQuery("ActionBudgetEntity.findById", ActionBudgetEntity.class).setParameter("id", id)
				.getResultList();
		return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
	}

	@Override
	public List<ActionBudgetEntity> findByActionId(Long actionId)
	{
		return entityManager.createNamedQuery("ActionBudgetEntity.findByActionId", ActionBudgetEntity.class).setParameter("actionId", actionId).getResultList();
	}

	@Override
	public List<ActionBudgetEntity> findByFundingSourceId(Long fundingSourceId)
	{
		return entityManager.createNamedQuery("ActionBudgetEntity.findByFundingSourceId", ActionBudgetEntity.class)
				.setParameter("fundingSourceId", fundingSourceId).getResultList();
	}

	@Override
	public ActionBudgetEntity save(ActionBudgetEntity entity)
	{
		if (entity.getId() == null)
		{
			entityManager.persist(entity);
			return entity;
		}
		return entityManager.merge(entity);
	}

	@Override
	public void delete(Long id)
	{
		ActionBudgetEntity entity = entityManager.find(ActionBudgetEntity.class, id);
		if (entity != null)
		{
			entityManager.remove(entity);
		}
	}
}