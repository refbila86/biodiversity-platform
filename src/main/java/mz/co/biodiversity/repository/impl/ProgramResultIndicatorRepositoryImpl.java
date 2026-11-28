package mz.co.biodiversity.repository.impl;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import mz.co.biodiversity.model.entity.ProgramResultIndicatorEntity;
import mz.co.biodiversity.repository.IProgramResultIndicatorRepository;

@Repository
public class ProgramResultIndicatorRepositoryImpl implements IProgramResultIndicatorRepository
{
	@PersistenceContext
	private EntityManager entityManager;

	@Override
	public ProgramResultIndicatorEntity save(ProgramResultIndicatorEntity entity)
	{
		if (entity.getId() == null)
		{
			entityManager.persist(entity);
			return entity;
		}
		return entityManager.merge(entity);
	}

	@Override
	public Optional<ProgramResultIndicatorEntity> findById(Long id)
	{
		return Optional.ofNullable(entityManager.find(ProgramResultIndicatorEntity.class, id));
	}

	@Override
	public List<ProgramResultIndicatorEntity> findAll()
	{
		return entityManager.createQuery("SELECT e FROM ProgramResultIndicatorEntity e ORDER BY e.id ASC", ProgramResultIndicatorEntity.class).getResultList();
	}

	@Override
	public List<ProgramResultIndicatorEntity> findByProgramId(Long programId)
	{
		return entityManager.createQuery("SELECT e FROM ProgramResultIndicatorEntity e WHERE e.program.id = :programId ORDER BY e.id ASC",
				ProgramResultIndicatorEntity.class).setParameter("programId", programId).getResultList();
	}

	@Override
	public List<ProgramResultIndicatorEntity> findByResultIndicatorId(Long resultIndicatorId)
	{
		return entityManager.createQuery("SELECT e FROM ProgramResultIndicatorEntity e WHERE e.resultIndicator.id = :resultIndicatorId ORDER BY e.id ASC",
				ProgramResultIndicatorEntity.class).setParameter("resultIndicatorId", resultIndicatorId).getResultList();
	}

	@Override
	public Optional<ProgramResultIndicatorEntity> findByProgramAndResultIndicator(Long programId, Long resultIndicatorId)
	{
		return entityManager
				.createQuery("SELECT e FROM ProgramResultIndicatorEntity e WHERE e.program.id = :programId AND e.resultIndicator.id = :resultIndicatorId",
						ProgramResultIndicatorEntity.class)
				.setParameter("programId", programId).setParameter("resultIndicatorId", resultIndicatorId).getResultStream().findFirst();
	}

	@Override
	public void delete(Long id)
	{
		ProgramResultIndicatorEntity entity = entityManager.find(ProgramResultIndicatorEntity.class, id);
		if (entity != null)
			entityManager.remove(entity);
	}
}