package mz.co.biodiversity.repository;

import mz.co.biodiversity.model.entity.MeasureUnitEntity;
import java.util.List;

public interface IMeasureUnitRepository
{
	List<MeasureUnitEntity> findAll();

	MeasureUnitEntity findById(Long id);

	long countAll();

	List<MeasureUnitEntity> findByName(String name);

	List<MeasureUnitEntity> findBySymbol(String symbol);

	List<MeasureUnitEntity> findByActive(Boolean active);

	List<MeasureUnitEntity> findByYear(Integer year);

	MeasureUnitEntity save(MeasureUnitEntity entity);

	void deleteById(Long id);
}