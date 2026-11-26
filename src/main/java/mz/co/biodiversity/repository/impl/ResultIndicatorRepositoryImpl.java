package mz.co.biodiversity.repository.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import mz.co.biodiversity.model.entity.ResultIndicatorEntity;
import mz.co.biodiversity.repository.IResultIndicatorRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
@Transactional
public class ResultIndicatorRepositoryImpl implements IResultIndicatorRepository
{

	@PersistenceContext
	private EntityManager em;

	@Override
	public List<ResultIndicatorEntity> findAll()
	{
		return em.createNamedQuery("ResultIndicator.findAll", ResultIndicatorEntity.class).getResultList();
	}

	@Override
	public ResultIndicatorEntity findById(Long id)
	{
		List<ResultIndicatorEntity> list = em.createNamedQuery("ResultIndicator.findById", ResultIndicatorEntity.class).setParameter("id", id).getResultList();
		return list.isEmpty() ? null : list.get(0);
	}

	@Override
	public long countAll()
	{
		return em.createNamedQuery("ResultIndicator.countAll", Long.class).getSingleResult();
	}

	@Override
	public List<ResultIndicatorEntity> findByName(String name)
	{
		return em.createNamedQuery("ResultIndicator.findByName", ResultIndicatorEntity.class).setParameter("name", name).getResultList();
	}

	@Override
	public List<ResultIndicatorEntity> findByActive(Boolean active)
	{
		return em.createNamedQuery("ResultIndicator.findByActive", ResultIndicatorEntity.class).setParameter("active", active).getResultList();
	}

	@Override
	public List<ResultIndicatorEntity> findByYear(Integer year)
	{
		return em.createNamedQuery("ResultIndicator.findByYear", ResultIndicatorEntity.class).setParameter("year", year).getResultList();
	}

	@Override
	public List<ResultIndicatorEntity> findByMeasureUnit(Long measureUnitId)
	{
		return em.createNamedQuery("ResultIndicator.findByMeasureUnit", ResultIndicatorEntity.class).setParameter("measureUnitId", measureUnitId)
				.getResultList();
	}

	@Override
	public ResultIndicatorEntity save(ResultIndicatorEntity entity)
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
		ResultIndicatorEntity e = em.find(ResultIndicatorEntity.class, id);
		if (e != null)
			em.remove(e);
	}
}