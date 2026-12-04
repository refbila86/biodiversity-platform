package mz.co.biodiversity.repository.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import mz.co.biodiversity.model.entity.ActionEntity;
import mz.co.biodiversity.repository.IActionRepository;

@Repository
public class ActionRepositoryImpl implements IActionRepository
{
	@PersistenceContext
	private EntityManager em;

	@Override
	public List<ActionEntity> findAll()
	{
		return em.createNamedQuery("ActionEntity.findAll", ActionEntity.class).getResultList();
	}

	@Override
	public List<ActionEntity> findAllOrdered()
	{
		return em.createNamedQuery("ActionEntity.findAllOrdered", ActionEntity.class).getResultList();
	}

	@Override
	public List<ActionEntity> findOnlyActive()
	{
		return em.createNamedQuery("ActionEntity.findOnlyActive", ActionEntity.class).getResultList();
	}

	@Override
	public Optional<ActionEntity> findById(Long id)
	{
		return Optional.ofNullable(em.find(ActionEntity.class, id));
	}

	@Override
	public Optional<ActionEntity> findByCode(String code)
	{
		List<ActionEntity> list = em.createNamedQuery("ActionEntity.findByCode", ActionEntity.class).setParameter("code", code).getResultList();
		return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
	}

	@Override
	public List<ActionEntity> findBySubprogramId(Long subprogramId)
	{
		return em.createNamedQuery("ActionEntity.findBySubprogramId", ActionEntity.class).setParameter("subprogramId", subprogramId).getResultList();
	}

	@Override
	public List<ActionEntity> findByUgbId(Long ugbId)
	{
		return em.createNamedQuery("ActionEntity.findByUgbId", ActionEntity.class).setParameter("ugbId", ugbId).getResultList();
	}

	@Override
	public long countAll()
	{
		return em.createNamedQuery("ActionEntity.countAll", Long.class).getSingleResult();
	}

	@Override
	public ActionEntity save(ActionEntity entity)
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

	// ActionRepositoryImpl
	@Override
	public List<ActionEntity> findByInstitutionId(Long institutionId)
	{
		return em.createNamedQuery("Action.findByInstitutionId", ActionEntity.class).setParameter("institutionId", institutionId).getResultList();
	}
}