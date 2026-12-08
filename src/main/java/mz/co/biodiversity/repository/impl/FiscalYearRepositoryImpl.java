package mz.co.biodiversity.repository.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;
import mz.co.biodiversity.model.entity.FiscalYearEntity;
import mz.co.biodiversity.repository.IFiscalYearRepository;
import org.springframework.stereotype.Repository;

@Repository
public class FiscalYearRepositoryImpl implements IFiscalYearRepository
{

	@PersistenceContext
	private EntityManager entityManager;

	@Override
	public List<FiscalYearEntity> findAll()
	{
		return entityManager.createNamedQuery("FiscalYearEntity.findAll", FiscalYearEntity.class).getResultList();
	}

	@Override
	public List<FiscalYearEntity> findAllOrdered()
	{
		return entityManager.createNamedQuery("FiscalYearEntity.findAllOrdered", FiscalYearEntity.class).getResultList();
	}

	@Override
	public long countAll()
	{
		return entityManager.createNamedQuery("FiscalYearEntity.countAll", Long.class).getSingleResult();
	}

	@Override
	public Optional<FiscalYearEntity> findById(Long id)
	{
		return Optional.ofNullable(entityManager.find(FiscalYearEntity.class, id));
	}

	@Override
	public Optional<FiscalYearEntity> findByYear(Integer year)
	{
		List<FiscalYearEntity> result = entityManager.createNamedQuery("FiscalYearEntity.findByYear", FiscalYearEntity.class).setParameter("year", year)
				.getResultList();
		return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
	}

	@Override
	public List<FiscalYearEntity> findByActive(Boolean active)
	{
		return entityManager.createNamedQuery("FiscalYearEntity.findByActive", FiscalYearEntity.class).setParameter("active", active).getResultList();
	}

	@Override
	public FiscalYearEntity save(FiscalYearEntity entity)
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
		FiscalYearEntity entity = entityManager.find(FiscalYearEntity.class, id);
		if (entity != null)
		{
			entityManager.remove(entity);
		}
	}
}