package mz.co.biodiversity.repository.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import mz.co.biodiversity.model.entity.MeasureUnitEntity;
import mz.co.biodiversity.repository.IMeasureUnitRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
@Transactional
public class MeasureUnitRepositoryImpl implements IMeasureUnitRepository
{

	@PersistenceContext
	private EntityManager em;

	@Override
	public List<MeasureUnitEntity> findAll()
	{
		return em.createNamedQuery("MeasureUnit.findAll", MeasureUnitEntity.class).getResultList();
	}

	@Override
	public MeasureUnitEntity findById(Long id)
	{
		List<MeasureUnitEntity> list = em.createNamedQuery("MeasureUnit.findById", MeasureUnitEntity.class).setParameter("id", id).getResultList();
		return list.isEmpty() ? null : list.get(0);
	}

	@Override
	public long countAll()
	{
		return em.createNamedQuery("MeasureUnit.countAll", Long.class).getSingleResult();
	}

	@Override
	public List<MeasureUnitEntity> findByName(String name)
	{
		return em.createNamedQuery("MeasureUnit.findByName", MeasureUnitEntity.class).setParameter("name", name).getResultList();
	}

	@Override
	public List<MeasureUnitEntity> findBySymbol(String symbol)
	{
		return em.createNamedQuery("MeasureUnit.findBySymbol", MeasureUnitEntity.class).setParameter("symbol", symbol).getResultList();
	}

	@Override
	public List<MeasureUnitEntity> findByActive(Boolean active)
	{
		return em.createNamedQuery("MeasureUnit.findByActive", MeasureUnitEntity.class).setParameter("active", active).getResultList();
	}

	@Override
	public List<MeasureUnitEntity> findByYear(Integer year)
	{
		return em.createNamedQuery("MeasureUnit.findByYear", MeasureUnitEntity.class).setParameter("year", year).getResultList();
	}

	@Override
	public MeasureUnitEntity save(MeasureUnitEntity entity)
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
		MeasureUnitEntity e = em.find(MeasureUnitEntity.class, id);
		if (e != null)
			em.remove(e);
	}
}