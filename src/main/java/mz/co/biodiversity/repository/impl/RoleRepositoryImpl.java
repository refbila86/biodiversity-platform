package mz.co.biodiversity.repository.impl;

import java.util.Collection;
import java.util.List;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import mz.co.biodiversity.model.entity.RoleEntity;
import mz.co.biodiversity.repository.RoleRepositoryCustom;

@Repository
public class RoleRepositoryImpl implements RoleRepositoryCustom
{
	@PersistenceContext
	private EntityManager entityManager;

	@Override
	public List<RoleEntity> findAllOrdered()
	{
		return entityManager.createNamedQuery("RoleEntity.findAll", RoleEntity.class).getResultList();
	}

	@Override
	public long countAll()
	{
		return entityManager.createNamedQuery("RoleEntity.countAll", Long.class).getSingleResult();
	}

	@Override
	public List<RoleEntity> findByCode(String code)
	{
		return entityManager.createNamedQuery("RoleEntity.findByCode", RoleEntity.class).setParameter("code", code).getResultList();
	}

	@Override
	public List<RoleEntity> findByActive(Boolean active)
	{
		return entityManager.createNamedQuery("RoleEntity.findByActive", RoleEntity.class).setParameter("active", active).getResultList();
	}

	@Override
	public List<RoleEntity> findByCodeIn(Collection<String> codes)
	{
		if (codes == null || codes.isEmpty())
		{
			return List.of();
		}
		return entityManager.createNamedQuery("RoleEntity.findByCodeIn", RoleEntity.class).setParameter("codes", codes).getResultList();
	}

	@Override
	public List<RoleEntity> findByActiveTrueOrderByIdAsc()
	{
		return entityManager.createNamedQuery("RoleEntity.findAllActiveOrdered", RoleEntity.class).getResultList();
	}
}
