package mz.co.biodiversity.repository.impl;

import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

import mz.co.biodiversity.model.entity.InstitutionEntity;
import mz.co.biodiversity.repository.InstitutionRepositoryCustom;

@Repository
public class InstitutionRepositoryImpl implements InstitutionRepositoryCustom
{
	@PersistenceContext
	private EntityManager em;

	@Override
	public List<InstitutionEntity> findAllOrdered()
	{
		return em.createNamedQuery("InstitutionEntity.findAllOrdered", InstitutionEntity.class).getResultList();
	}

	@Override
	public long countAll()
	{
		return em.createNamedQuery("InstitutionEntity.countAll", Long.class).getSingleResult();
	}

	@Override
	public List<InstitutionEntity> findByCode(String code)
	{
		return em.createNamedQuery("InstitutionEntity.findByCode", InstitutionEntity.class).setParameter("code", code).getResultList();
	}

	@Override
	public List<InstitutionEntity> findByStatus(String status)
	{
		return em.createNamedQuery("InstitutionEntity.findByStatus", InstitutionEntity.class).setParameter("status", status).getResultList();
	}

	@Override
	public List<InstitutionEntity> findBySectorId(Long sectorId)
	{
		return em.createNamedQuery("InstitutionEntity.findBySectorId", InstitutionEntity.class).setParameter("sectorId", sectorId).getResultList();
	}

	@Override
	public List<InstitutionEntity> findByMainUnitId(Long mainUnitId)
	{
		return em.createNamedQuery("InstitutionEntity.findByMainUnitId", InstitutionEntity.class)
				.setParameter("mainUnitId", mainUnitId)
				.getResultList();
	}
}