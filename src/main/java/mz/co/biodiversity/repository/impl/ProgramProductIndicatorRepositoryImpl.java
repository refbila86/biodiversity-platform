package mz.co.biodiversity.repository.impl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import mz.co.biodiversity.model.entity.ProgramProductIndicatorEntity;
import mz.co.biodiversity.repository.IProgramProductIndicatorRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class ProgramProductIndicatorRepositoryImpl implements IProgramProductIndicatorRepository
{
	@PersistenceContext
	private EntityManager em;

	@Override
	public ProgramProductIndicatorEntity save(ProgramProductIndicatorEntity entity)
	{
		if (entity.getId() == null)
		{
			em.persist(entity);
			return entity;
		}
		return em.merge(entity);
	}

	@Override
	public Optional<ProgramProductIndicatorEntity> findById(Long id)
	{
		return Optional.ofNullable(em.find(ProgramProductIndicatorEntity.class, id));
	}

	@Override
	public List<ProgramProductIndicatorEntity> findAll()
	{
		return em.createNamedQuery("ProgramProductIndicatorEntity.findAll", ProgramProductIndicatorEntity.class).getResultList();
	}

	@Override
	public List<ProgramProductIndicatorEntity> findByProgramId(Long programId)
	{
		return em.createNamedQuery("ProgramProductIndicatorEntity.findByProgramId", ProgramProductIndicatorEntity.class).setParameter("programId", programId)
				.getResultList();
	}

	@Override
	public List<ProgramProductIndicatorEntity> findByProductIndicatorId(Long productIndicatorId)
	{
		return em.createNamedQuery("ProgramProductIndicatorEntity.findByProductIndicatorId", ProgramProductIndicatorEntity.class)
				.setParameter("productIndicatorId", productIndicatorId).getResultList();
	}

	@Override
	public Optional<ProgramProductIndicatorEntity> findByProgramAndProductIndicator(Long programId, Long productIndicatorId)
	{
		List<ProgramProductIndicatorEntity> list = em
				.createNamedQuery("ProgramProductIndicatorEntity.findByProgramAndProductIndicator", ProgramProductIndicatorEntity.class)
				.setParameter("programId", programId).setParameter("productIndicatorId", productIndicatorId).getResultList();
		return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
	}

	@Override
	public void delete(Long id)
	{
		ProgramProductIndicatorEntity entity = em.find(ProgramProductIndicatorEntity.class, id);
		if (entity != null)
			em.remove(entity);
	}
}