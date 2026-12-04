package mz.co.biodiversity.repository.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import mz.co.biodiversity.model.entity.ProductIndicatorEntity;
import mz.co.biodiversity.repository.IProductIndicatorRepository;

@Repository
public class ProductIndicatorRepositoryImpl implements IProductIndicatorRepository
{
	@PersistenceContext
	private EntityManager em;

	@Override
	public List<ProductIndicatorEntity> findAll()
	{
		return em.createQuery("SELECT i FROM ProductIndicatorEntity i ORDER BY i.code", ProductIndicatorEntity.class).getResultList();
	}

	@Override
	public ProductIndicatorEntity findById(Long id)
	{
		return em.find(ProductIndicatorEntity.class, id);
	}

	@Override
	public long countAll()
	{
		return em.createQuery("SELECT COUNT(i) FROM ProductIndicatorEntity i", Long.class).getSingleResult();
	}

	@Override
	public List<ProductIndicatorEntity> findByName(String name)
	{
		return em.createQuery(
				"SELECT i FROM ProductIndicatorEntity i LEFT JOIN FETCH i.measureUnit WHERE LOWER(i.name) LIKE LOWER(CONCAT('%', :name, '%')) ORDER BY i.id DESC",
				ProductIndicatorEntity.class).setParameter("name", name).getResultList();
	}

	@Override
	public List<ProductIndicatorEntity> findByActive(Boolean active)
	{
		return em.createQuery("SELECT i FROM ProductIndicatorEntity i LEFT JOIN FETCH i.measureUnit WHERE i.active = :active ORDER BY i.id DESC",
				ProductIndicatorEntity.class).setParameter("active", active).getResultList();
	}

	@Override
	public List<ProductIndicatorEntity> findByYear(Integer year)
	{
		return em.createQuery("SELECT i FROM ProductIndicatorEntity i LEFT JOIN FETCH i.measureUnit WHERE i.year = :year ORDER BY i.id DESC",
				ProductIndicatorEntity.class).setParameter("year", year).getResultList();
	}

	@Override
	public List<ProductIndicatorEntity> findByMeasureUnit(Long measureUnitId)
	{
		return em.createQuery("SELECT i FROM ProductIndicatorEntity i LEFT JOIN FETCH i.measureUnit WHERE i.measureUnit.id = :measureUnitId ORDER BY i.id DESC",
				ProductIndicatorEntity.class).setParameter("measureUnitId", measureUnitId).getResultList();
	}

	@Override
	public ProductIndicatorEntity save(ProductIndicatorEntity entity)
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
		ProductIndicatorEntity entity = em.find(ProductIndicatorEntity.class, id);
		if (entity != null)
		{
			em.remove(entity);
		}
	}
}