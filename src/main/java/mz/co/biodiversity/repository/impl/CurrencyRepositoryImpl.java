package mz.co.biodiversity.repository.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;
import mz.co.biodiversity.model.entity.CurrencyEntity;
import mz.co.biodiversity.repository.ICurrencyRepository;
import org.springframework.stereotype.Repository;

@Repository
public class CurrencyRepositoryImpl implements ICurrencyRepository
{

	@PersistenceContext
	private EntityManager entityManager;

	@Override
	public List<CurrencyEntity> findAll()
	{
		return entityManager.createNamedQuery("CurrencyEntity.findAll", CurrencyEntity.class).getResultList();
	}

	@Override
	public List<CurrencyEntity> findAllOrdered()
	{
		return entityManager.createNamedQuery("CurrencyEntity.findAllOrdered", CurrencyEntity.class).getResultList();
	}

	@Override
	public long countAll()
	{
		return entityManager.createNamedQuery("CurrencyEntity.countAll", Long.class).getSingleResult();
	}

	@Override
	public Optional<CurrencyEntity> findById(Long id)
	{
		return Optional.ofNullable(entityManager.find(CurrencyEntity.class, id));
	}

	@Override
	public Optional<CurrencyEntity> findByCountry(String country)
	{
		List<CurrencyEntity> result = entityManager.createNamedQuery("CurrencyEntity.findByCountry", CurrencyEntity.class).setParameter("country", country)
				.getResultList();
		return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
	}

	@Override
	public Optional<CurrencyEntity> findBySymbol(String symbol)
	{
		List<CurrencyEntity> result = entityManager.createNamedQuery("CurrencyEntity.findBySymbol", CurrencyEntity.class).setParameter("symbol", symbol)
				.getResultList();
		return result.isEmpty() ? Optional.empty() : Optional.of(result.get(0));
	}

	@Override
	public CurrencyEntity save(CurrencyEntity entity)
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
		CurrencyEntity entity = entityManager.find(CurrencyEntity.class, id);
		if (entity != null)
		{
			entityManager.remove(entity);
		}
	}
}