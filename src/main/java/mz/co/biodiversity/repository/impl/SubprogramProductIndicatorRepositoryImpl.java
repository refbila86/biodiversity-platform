package mz.co.biodiversity.repository.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import mz.co.biodiversity.model.entity.ProductIndicatorEntity;
import mz.co.biodiversity.model.entity.SubprogramProductIndicatorEntity;
import mz.co.biodiversity.repository.ISubprogramProductIndicatorRepository;

@Repository
public class SubprogramProductIndicatorRepositoryImpl implements ISubprogramProductIndicatorRepository
{
	@PersistenceContext
	private EntityManager em;

	@Override
	public List<SubprogramProductIndicatorEntity> findAll()
	{
		return em.createQuery(
				"SELECT s FROM SubprogramProductIndicatorEntity s LEFT JOIN FETCH s.subprogram LEFT JOIN FETCH s.productIndicator ORDER BY s.id DESC",
				SubprogramProductIndicatorEntity.class).getResultList();
	}

	@Override
	public Optional<SubprogramProductIndicatorEntity> findById(Long id)
	{
		return Optional.ofNullable(em.find(SubprogramProductIndicatorEntity.class, id));
	}

	@Override
	public List<SubprogramProductIndicatorEntity> findBySubprogram(Long subprogramId)
	{
		return em.createQuery(
				"SELECT s FROM SubprogramProductIndicatorEntity s LEFT JOIN FETCH s.productIndicator WHERE s.subprogram.id = :subprogramId ORDER BY s.id",
				SubprogramProductIndicatorEntity.class).setParameter("subprogramId", subprogramId).getResultList();
	}

	@Override
	public Optional<SubprogramProductIndicatorEntity> findBySubprogramAndIndicator(Long subprogramId, Long productIndicatorId)
	{
		List<SubprogramProductIndicatorEntity> list = em.createQuery(
				"SELECT s FROM SubprogramProductIndicatorEntity s WHERE s.subprogram.id = :subprogramId AND s.productIndicator.id = :productIndicatorId",
				SubprogramProductIndicatorEntity.class).setParameter("subprogramId", subprogramId).setParameter("productIndicatorId", productIndicatorId)
				.getResultList();
		return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
	}

	@Override
	public List<SubprogramProductIndicatorEntity> findOnlyActive()
	{
		return em.createQuery(
				"SELECT s FROM SubprogramProductIndicatorEntity s LEFT JOIN FETCH s.subprogram LEFT JOIN FETCH s.productIndicator WHERE s.active = true ORDER BY s.id",
				SubprogramProductIndicatorEntity.class).getResultList();
	}

	@Override
	public List<ProductIndicatorEntity> findOnlyActivePrograms()
	{
		// ✅ Sem NamedQuery — JPQL direto, só indicadores activos que estão associados a
		// algum subprograma
		return em.createQuery("SELECT DISTINCT p FROM SubprogramProductIndicatorEntity s JOIN s.productIndicator p WHERE p.active = true ORDER BY p.code",
				ProductIndicatorEntity.class).getResultList();
	}

	@Override
	public SubprogramProductIndicatorEntity save(SubprogramProductIndicatorEntity entity)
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
		SubprogramProductIndicatorEntity entity = em.find(SubprogramProductIndicatorEntity.class, id);
		if (entity != null)
		{
			em.remove(entity);
		}
	}
}