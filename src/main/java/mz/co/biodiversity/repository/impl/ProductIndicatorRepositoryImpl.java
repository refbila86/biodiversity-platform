package mz.co.biodiversity.repository.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import mz.co.biodiversity.model.entity.ProductIndicatorEntity;
import mz.co.biodiversity.repository.IProductIndicatorRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
@Transactional
public class ProductIndicatorRepositoryImpl implements IProductIndicatorRepository
{

	@PersistenceContext
	private EntityManager em;

	@Override
	public List<ProductIndicatorEntity> findAll()
	{
		return em.createNamedQuery("ProductIndicator.findAll", ProductIndicatorEntity.class).getResultList();
	}

	@Override
	public ProductIndicatorEntity findById(Long id)
	{
		List<ProductIndicatorEntity> list = em.createNamedQuery("ProductIndicator.findById", ProductIndicatorEntity.class).setParameter("id", id)
				.getResultList();
		return list.isEmpty() ? null : list.get(0);
	}

	@Override
	public long countAll()
	{
		return em.createNamedQuery("ProductIndicator.countAll", Long.class).getSingleResult();
	}

	@Override
	public List<ProductIndicatorEntity> findByName(String name)
	{
		return em.createNamedQuery("ProductIndicator.findByName", ProductIndicatorEntity.class).setParameter("name", name).getResultList();
	}

	@Override
	public List<ProductIndicatorEntity> findByActive(Boolean active)
	{
		return em.createNamedQuery("ProductIndicator.findByActive", ProductIndicatorEntity.class).setParameter("active", active).getResultList();
	}

	@Override
	public List<ProductIndicatorEntity> findByYear(Integer year)
	{
		return em.createNamedQuery("ProductIndicator.findByYear", ProductIndicatorEntity.class).setParameter("year", year).getResultList();
	}

	@Override
	public List<ProductIndicatorEntity> findByMeasureUnit(Long measureUnitId)
	{
		return em.createNamedQuery("ProductIndicator.findByMeasureUnit", ProductIndicatorEntity.class).setParameter("measureUnitId", measureUnitId)
				.getResultList();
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
		ProductIndicatorEntity e = em.find(ProductIndicatorEntity.class, id);
		if (e != null)
			em.remove(e);
	}
}