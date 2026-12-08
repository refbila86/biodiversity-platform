package mz.co.biodiversity.repository.impl;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import mz.co.biodiversity.model.entity.ActionExecutionEntity;
import mz.co.biodiversity.repository.IActionExecutionRepository;

@Repository
public class ActionExecutionRepositoryImpl implements IActionExecutionRepository
{

	@PersistenceContext
	private EntityManager em;

	@Override
	public List<ActionExecutionEntity> findAll()
	{
		return em.createNamedQuery("ActionExecutionEntity.findAll", ActionExecutionEntity.class).getResultList();
	}

	@Override
	public Optional<ActionExecutionEntity> findById(Long id)
	{
		return Optional.ofNullable(em.createNamedQuery("ActionExecutionEntity.findById", ActionExecutionEntity.class).setParameter("id", id).getResultStream()
				.findFirst().orElse(null));
	}

	@Override
	public long countAll()
	{
		return em.createNamedQuery("ActionExecutionEntity.countAll", Long.class).getSingleResult();
	}

	@Override
	public List<ActionExecutionEntity> findByActionId(Long actionId)
	{
		return em.createNamedQuery("ActionExecutionEntity.findByActionId", ActionExecutionEntity.class).setParameter("actionId", actionId).getResultList();
	}

	@Override
	public List<ActionExecutionEntity> findByFundingSourceId(Long fundingSourceId)
	{
		return em.createNamedQuery("ActionExecutionEntity.findByFundingSourceId", ActionExecutionEntity.class).setParameter("fundingSourceId", fundingSourceId)
				.getResultList();
	}

	@Override
	public List<ActionExecutionEntity> findByValidationStatusId(Long validationStatusId)
	{
		return em.createNamedQuery("ActionExecutionEntity.findByValidationStatusId", ActionExecutionEntity.class)
				.setParameter("validationStatusId", validationStatusId).getResultList();
	}

	@Override
	public List<ActionExecutionEntity> findByRecordedById(Long recordedById)
	{
		return em.createNamedQuery("ActionExecutionEntity.findByRecordedById", ActionExecutionEntity.class).setParameter("recordedById", recordedById)
				.getResultList();
	}

	@Override
	public List<ActionExecutionEntity> findByValidatedById(Long validatedById)
	{
		return em.createNamedQuery("ActionExecutionEntity.findByValidatedById", ActionExecutionEntity.class).setParameter("validatedById", validatedById)
				.getResultList();
	}

	@Override
	public ActionExecutionEntity save(ActionExecutionEntity entity)
	{
		if (entity.getId() == null)
		{
			em.persist(entity);
			return entity;
		}
		return em.merge(entity);
	}

	@Override
	public void deleteById(Long id)
	{
		findById(id).ifPresent(em::remove);
	}
}