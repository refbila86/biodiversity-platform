package mz.co.biodiversity.repository.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import mz.co.biodiversity.model.entity.SubprogramUnitEntity;
import mz.co.biodiversity.repository.ISubprogramUnitRepository;

@Repository
public class SubprogramUnitRepositoryImpl implements ISubprogramUnitRepository
{

	@PersistenceContext
	private EntityManager em;

	@Override
	public List<SubprogramUnitEntity> findAll()
	{
		return em.createNamedQuery("SubprogramUnit.findAll", SubprogramUnitEntity.class).getResultList();
	}

	@Override
	public List<SubprogramUnitEntity> findBySubprogramId(Long subprogramId)
	{
		TypedQuery<SubprogramUnitEntity> q = em.createNamedQuery("SubprogramUnit.findBySubprogramId", SubprogramUnitEntity.class);
		q.setParameter("subprogramId", subprogramId);
		return q.getResultList();
	}

	@Override
	public SubprogramUnitEntity findBySubprogramIdAndInstitutionId(Long subprogramId, Long institutionId)
	{
		TypedQuery<SubprogramUnitEntity> q = em.createNamedQuery("SubprogramUnit.findBySubprogramIdAndInstitutionId", SubprogramUnitEntity.class);
		q.setParameter("subprogramId", subprogramId);
		q.setParameter("institutionId", institutionId);
		List<SubprogramUnitEntity> list = q.getResultList();
		return list.isEmpty() ? null : list.get(0);
	}

	@Override
	public void save(SubprogramUnitEntity entity)
	{
		if (entity.getId() == null)
			em.persist(entity);
		else
			em.merge(entity);
	}

	@Override
	public void delete(Long id)
	{
		SubprogramUnitEntity entity = em.find(SubprogramUnitEntity.class, id);
		if (entity != null)
			em.remove(entity);
	}
}