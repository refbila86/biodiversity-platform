package mz.co.biodiversity.repository.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import mz.co.biodiversity.model.entity.MainUnitEntity;
import mz.co.biodiversity.repository.IMainUnitRepository;

@Repository
@Transactional
public class MainUnitRepositoryImpl implements IMainUnitRepository
{

	@PersistenceContext
	private EntityManager em;

	@Override
	public MainUnitEntity save(MainUnitEntity entity)
	{
		em.persist(entity);
		return entity;
	}

	@Override
	public MainUnitEntity update(MainUnitEntity entity)
	{
		return em.merge(entity);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<MainUnitEntity> findById(Long id)
	{
		MainUnitEntity e = em.find(MainUnitEntity.class, id);
		return (e != null && e.getDeletedAt() == null) ? Optional.of(e) : Optional.empty();
	}

	@Override
	@Transactional(readOnly = true)
	public List<MainUnitEntity> findAllActive()
	{
		return em.createNamedQuery("MainUnitEntity.findAllActive", MainUnitEntity.class).getResultList();
	}

	@Override
	@Transactional(readOnly = true)
	public List<MainUnitEntity> findAllIncludingDeleted()
	{
		return em.createNamedQuery("MainUnitEntity.findAllIncludingDeleted", MainUnitEntity.class).getResultList();
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<MainUnitEntity> findByCode(String code)
	{
		TypedQuery<MainUnitEntity> q = em.createNamedQuery("MainUnitEntity.findByCode", MainUnitEntity.class);
		q.setParameter("code", code);
		return q.getResultList().stream().findFirst();
	}

	@Override
	@Transactional(readOnly = true)
	public List<MainUnitEntity> findBySector(Long sectorId)
	{
		return em.createNamedQuery("MainUnitEntity.findBySector", MainUnitEntity.class).setParameter("sectorId", sectorId).getResultList();
	}

	@Override
	@Transactional(readOnly = true)
	public List<MainUnitEntity> findByStatus(MainUnitEntity.Status status)
	{
		return em.createNamedQuery("MainUnitEntity.findByStatus", MainUnitEntity.class).setParameter("status", status).getResultList();
	}

	@Override
	@Transactional(readOnly = true)
	public List<MainUnitEntity> search(String term)
	{
		return em.createNamedQuery("MainUnitEntity.search", MainUnitEntity.class).setParameter("term", term == null ? "" : term).getResultList();
	}

	@Override
	@Transactional(readOnly = true)
	public long countActive()
	{
		return em.createNamedQuery("MainUnitEntity.countActive", Long.class).getSingleResult();
	}

	@Override
	@Transactional(readOnly = true)
	public boolean existsByCode(String code, Long excludeId)
	{
		return em.createNamedQuery("MainUnitEntity.existsByCode", Boolean.class).setParameter("code", code).setParameter("id", excludeId).getSingleResult();
	}

	@Override
	public void softDelete(Long id, String deletedBy, String reason)
	{
		MainUnitEntity e = em.find(MainUnitEntity.class, id);
		if (e != null && e.getDeletedAt() == null)
		{
			e.setDeletedAt(LocalDateTime.now());
			e.setDeletedBy(deletedBy);
			e.setDeletionReason(reason);
			e.setStatus(MainUnitEntity.Status.DELETED);
			e.setActive(false);
			em.merge(e);
		}
	}

	@Override
	public void hardDelete(Long id)
	{
		MainUnitEntity e = em.find(MainUnitEntity.class, id);
		if (e != null)
			em.remove(e);
	}
}
