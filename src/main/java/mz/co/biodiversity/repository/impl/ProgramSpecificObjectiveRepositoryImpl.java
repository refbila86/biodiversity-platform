package mz.co.biodiversity.repository.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import mz.co.biodiversity.model.entity.ProgramSpecificObjectiveEntity;
import mz.co.biodiversity.repository.IProgramSpecificObjectiveRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class ProgramSpecificObjectiveRepositoryImpl implements IProgramSpecificObjectiveRepository
{
	@PersistenceContext
	private EntityManager entityManager;

	@Override
	public ProgramSpecificObjectiveEntity save(ProgramSpecificObjectiveEntity entity)
	{
		if (entity.getId() == null)
		{
			entityManager.persist(entity);
			return entity;
		}
		return entityManager.merge(entity);
	}

	@Override
	public ProgramSpecificObjectiveEntity findById(Long id)
	{
		return entityManager.createNamedQuery("ProgramSpecificObjective.findById", ProgramSpecificObjectiveEntity.class).setParameter("id", id)
				.getResultStream().findFirst().orElse(null);
	}

	@Override
	public List<ProgramSpecificObjectiveEntity> findAll()
	{
		return entityManager.createNamedQuery("ProgramSpecificObjective.findAll", ProgramSpecificObjectiveEntity.class).getResultList();
	}

	@Override
	public List<ProgramSpecificObjectiveEntity> findByProgramId(Long programId)
	{
		return entityManager.createNamedQuery("ProgramSpecificObjective.findByProgramId", ProgramSpecificObjectiveEntity.class)
				.setParameter("programId", programId).getResultList();
	}

	@Override
	public List<ProgramSpecificObjectiveEntity> findActiveByProgramId(Long programId)
	{
		return entityManager.createNamedQuery("ProgramSpecificObjective.findActiveByProgramId", ProgramSpecificObjectiveEntity.class)
				.setParameter("programId", programId).getResultList();
	}

	@Override
	public long countByProgramId(Long programId)
	{
		return entityManager.createNamedQuery("ProgramSpecificObjective.countByProgramId", Long.class).setParameter("programId", programId).getSingleResult();
	}

	@Override
	public void delete(Long id)
	{
		ProgramSpecificObjectiveEntity entity = findById(id);
		if (entity != null)
		{
			entityManager.remove(entity);
		}
	}
}