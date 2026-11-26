package mz.co.biodiversity.repository.impl;

import java.util.List;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import mz.co.biodiversity.model.entity.SectorEntity;
import mz.co.biodiversity.repository.SectorRepositoryCustom;

@Repository
public class SectorRepositoryImpl implements SectorRepositoryCustom
{
	@PersistenceContext
	private EntityManager entityManager;

	@Override
	public List<SectorEntity> findAllOrdered()
	{
		return entityManager.createNamedQuery("SectorEntity.findAllOrdered", SectorEntity.class).getResultList();
	}

	@Override
	public long countAll()
	{
		Long count = entityManager.createNamedQuery("SectorEntity.countAll", Long.class).getSingleResult();
		return count == null ? 0L : count;
	}

	@Override
	public List<SectorEntity> findByCode(String code)
	{
		return entityManager.createNamedQuery("SectorEntity.findByCode", SectorEntity.class).setParameter("code", code).getResultList();
	}

	@Override
	public List<SectorEntity> findByActive(Boolean active)
	{
		return entityManager.createNamedQuery("SectorEntity.findByActive", SectorEntity.class).setParameter("active", active).getResultList();
	}

	@Override
	public boolean existsByCodeIgnoreCase(String code)
	{
		if (code == null || code.trim().isEmpty())
		{
			return false;
		}
		Long count = entityManager.createNamedQuery("SectorEntity.existsByCodeIgnoreCase", Long.class).setParameter("code", code.trim()).getSingleResult();
		return count != null && count > 0;
	}

	@Override
	public boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id)
	{
		if (code == null || code.trim().isEmpty() || id == null)
		{
			return false;
		}
		Long count = entityManager.createNamedQuery("SectorEntity.existsByCodeIgnoreCaseAndIdNot", Long.class).setParameter("code", code.trim())
				.setParameter("id", id).getSingleResult();
		return count != null && count > 0;
	}
}