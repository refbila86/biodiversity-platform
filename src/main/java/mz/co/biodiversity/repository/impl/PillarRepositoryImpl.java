package mz.co.biodiversity.repository.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import mz.co.biodiversity.model.entity.PillarEntity;
import mz.co.biodiversity.repository.IPillarRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
@Transactional
public class PillarRepositoryImpl implements IPillarRepository
{

	@PersistenceContext
	private EntityManager em;

	@Override
	public List<PillarEntity> findAll()
	{
		return em.createNamedQuery("PillarEntity.findAll", PillarEntity.class).getResultList();
	}

	@Override
	public PillarEntity findById(Long id)
	{
		List<PillarEntity> list = em.createNamedQuery("PillarEntity.findById", PillarEntity.class).setParameter("id", id).getResultList();
		return list.isEmpty() ? null : list.get(0);
	}

	@Override
	public long countAll()
	{
		return em.createNamedQuery("PillarEntity.countAll", Long.class).getSingleResult();
	}

	@Override
	public List<PillarEntity> findByCode(String code)
	{
		return em.createNamedQuery("PillarEntity.findByCode", PillarEntity.class).setParameter("code", code).getResultList();
	}

	@Override
	public List<PillarEntity> findByStatus(String status)
	{
		return em.createNamedQuery("PillarEntity.findByStatus", PillarEntity.class).setParameter("status", status).getResultList();
	}

	@Override
	public List<PillarEntity> findByDescription(String description)
	{
		return em.createNamedQuery("PillarEntity.findByDescription", PillarEntity.class).setParameter("description", description).getResultList();
	}

	@Override
	public PillarEntity save(PillarEntity entity)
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
		PillarEntity e = em.find(PillarEntity.class, id);
		if (e != null)
			em.remove(e);
	}
}