package mz.co.biodiversity.repository;

import mz.co.biodiversity.model.entity.ResultIndicatorEntity;
import java.util.List;

public interface IResultIndicatorRepository
{
	List<ResultIndicatorEntity> findAll();

	ResultIndicatorEntity findById(Long id);

	long countAll();

	List<ResultIndicatorEntity> findByName(String name);

	List<ResultIndicatorEntity> findByActive(Boolean active);

	List<ResultIndicatorEntity> findByYear(Integer year);

	List<ResultIndicatorEntity> findByMeasureUnit(Long measureUnitId);

	ResultIndicatorEntity save(ResultIndicatorEntity entity);

	void deleteById(Long id);
}