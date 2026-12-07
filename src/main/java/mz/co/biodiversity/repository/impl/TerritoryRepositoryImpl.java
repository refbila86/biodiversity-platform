package mz.co.biodiversity.repository.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import mz.co.biodiversity.model.entity.AdministrativePostEntity;
import mz.co.biodiversity.model.entity.DistrictEntity;
import mz.co.biodiversity.model.entity.LocalityEntity;
import mz.co.biodiversity.model.entity.ProvinceEntity;
import mz.co.biodiversity.model.entity.TerritoryLocalityEntity;
import mz.co.biodiversity.repository.TerritoryRepository;

@Repository
public class TerritoryRepositoryImpl implements TerritoryRepository
{

	@PersistenceContext
	private EntityManager em;

	@Override
	public List<ProvinceEntity> findAllProvinces()
	{
		return em.createNamedQuery("ProvinceEntity.findAll", ProvinceEntity.class).getResultList();
	}

	@Override
	public List<DistrictEntity> findDistrictsByProvince(String provinceCode)
	{
		return em.createNamedQuery("DistrictEntity.findByProvince", DistrictEntity.class).setParameter("provinceCode", provinceCode).getResultList();
	}

	@Override
	public List<AdministrativePostEntity> findPostsByDistrict(String districtCode)
	{
		return em.createNamedQuery("AdministrativePostEntity.findByDistrict", AdministrativePostEntity.class).setParameter("districtCode", districtCode)
				.getResultList();
	}

	@Override
	public List<LocalityEntity> findLocalitiesByPost(String postCode)
	{
		return em.createNamedQuery("TerritoryLocality.findByPost", LocalityEntity.class).setParameter("postCode", postCode).getResultList();
	}

	@Override
	public LocalityEntity findLocalityByCode(String code)
	{
		List<LocalityEntity> result = em.createNamedQuery("LocalityEntity.findByCode", LocalityEntity.class).setParameter("code", code).setMaxResults(1)
				.getResultList();
		return result.isEmpty() ? null : result.get(0);
	}

	@Override
	public TerritoryLocalityEntity findByCode(String code)
	{
		List<TerritoryLocalityEntity> result = em.createNamedQuery("TerritoryLocalityEntity.findByCode", TerritoryLocalityEntity.class)
				.setParameter("code", code).setMaxResults(1).getResultList();
		return result.isEmpty() ? null : result.get(0);
	}

	@Override
	public TerritoryLocalityEntity save(TerritoryLocalityEntity territory)
	{
		if (territory.getId() == null)
		{
			em.persist(territory);
			return territory;
		}
		return em.merge(territory);
	}
}