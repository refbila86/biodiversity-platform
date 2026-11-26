package mz.co.biodiversity.service;

import mz.co.biodiversity.model.entity.ProductIndicatorEntity;
import java.util.List;

public interface IProductIndicatorService
{
	List<ProductIndicatorEntity> findAll();

	ProductIndicatorEntity findById(Long id);

	long countAll();

	List<ProductIndicatorEntity> findByName(String name);

	List<ProductIndicatorEntity> findByActive(Boolean active);

	List<ProductIndicatorEntity> findByYear(Integer year);

	List<ProductIndicatorEntity> findByMeasureUnit(Long measureUnitId);

	ProductIndicatorEntity save(ProductIndicatorEntity entity);

	void deleteById(Long id);
}