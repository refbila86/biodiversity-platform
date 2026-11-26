package mz.co.biodiversity.repository;

import mz.co.biodiversity.model.entity.ProductIndicatorEntity;
import java.util.List;

public interface IProductIndicatorRepository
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