package mz.co.biodiversity.repository;

import mz.co.biodiversity.model.entity.ImpactIndicatorEntity;
import java.util.List;

public interface IImpactIndicatorRepository
{
	List<ImpactIndicatorEntity> findAll();

	ImpactIndicatorEntity findById(Long id);

	long countAll();

	List<ImpactIndicatorEntity> findByName(String name);

	List<ImpactIndicatorEntity> findByActive(Boolean active);

	List<ImpactIndicatorEntity> findByYear(Integer year);

	List<ImpactIndicatorEntity> findByMeasureUnit(Long measureUnitId);

	ImpactIndicatorEntity save(ImpactIndicatorEntity entity);

	void deleteById(Long id);
}