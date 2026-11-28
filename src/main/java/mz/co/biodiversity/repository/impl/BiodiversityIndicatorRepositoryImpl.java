package mz.co.biodiversity.repository.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import mz.co.biodiversity.model.entity.BiodiversityIndicatorEntity;
import mz.co.biodiversity.repository.IBiodiversityIndicatorRepository;

@Repository
@Transactional
public class BiodiversityIndicatorRepositoryImpl implements IBiodiversityIndicatorRepository
{

	@PersistenceContext
	private EntityManager entityManager;

	@Override
	public List<BiodiversityIndicatorEntity> findAll()
	{
		return entityManager.createNamedQuery("BiodiversityIndicatorEntity.findAll", BiodiversityIndicatorEntity.class).getResultList();
	}

	@Override
	public List<BiodiversityIndicatorEntity> findAllActive()
	{
		return entityManager.createNamedQuery("BiodiversityIndicatorEntity.findAllActive", BiodiversityIndicatorEntity.class).getResultList();
	}

	@Override
	public Optional<BiodiversityIndicatorEntity> findById(Long id)
	{
		return Optional.ofNullable(entityManager.find(BiodiversityIndicatorEntity.class, id));
	}

	@Override
	public List<BiodiversityIndicatorEntity> findByProgramId(Long programId)
	{
		return entityManager.createNamedQuery("BiodiversityIndicatorEntity.findByProgramId", BiodiversityIndicatorEntity.class)
				.setParameter("programId", programId).getResultList();
	}

	@Override
	public BiodiversityIndicatorEntity save(BiodiversityIndicatorEntity entity)
	{
		if (entity.getId() == null)
		{
			entityManager.persist(entity);
			return entity;
		}
		return entityManager.merge(entity);
	}

	@Override
	public void deleteById(Long id)
	{
		BiodiversityIndicatorEntity entity = entityManager.find(BiodiversityIndicatorEntity.class, id);
		if (entity != null)
		{
			entityManager.remove(entity);
		}
	}
}