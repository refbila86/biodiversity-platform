package mz.co.biodiversity.service;

import mz.co.biodiversity.model.entity.MeasureUnitEntity;
import java.util.List;

public interface IMeasureUnitService
{
	List<MeasureUnitEntity> findAll();

	MeasureUnitEntity findById(Long id);

	long countAll();

	List<MeasureUnitEntity> findByName(String name);

	List<MeasureUnitEntity> findByActive(Boolean active);

	List<MeasureUnitEntity> findByYear(Integer year);

	MeasureUnitEntity save(MeasureUnitEntity entity);

	void deleteById(Long id);
}