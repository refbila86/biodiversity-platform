package mz.co.biodiversity.service.impl;

import mz.co.biodiversity.model.entity.ProductIndicatorEntity;
import mz.co.biodiversity.repository.IProductIndicatorRepository;
import mz.co.biodiversity.service.IProductIndicatorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class ProductIndicatorServiceImpl implements IProductIndicatorService
{

	@Autowired
	private IProductIndicatorRepository repository;

	@Override
	public List<ProductIndicatorEntity> findAll()
	{
		return repository.findAll();
	}

	@Override
	public ProductIndicatorEntity findById(Long id)
	{
		return repository.findById(id);
	}

	@Override
	public long countAll()
	{
		return repository.countAll();
	}

	@Override
	public List<ProductIndicatorEntity> findByName(String name)
	{
		return repository.findByName(name);
	}

	@Override
	public List<ProductIndicatorEntity> findByActive(Boolean active)
	{
		return repository.findByActive(active);
	}

	@Override
	public List<ProductIndicatorEntity> findByYear(Integer year)
	{
		return repository.findByYear(year);
	}

	@Override
	public List<ProductIndicatorEntity> findByMeasureUnit(Long measureUnitId)
	{
		return repository.findByMeasureUnit(measureUnitId);
	}

	@Override
	public ProductIndicatorEntity save(ProductIndicatorEntity entity)
	{
		if (entity.getActive() == null)
			entity.setActive(true);
		return repository.save(entity);
	}

	@Override
	public void deleteById(Long id)
	{
		repository.deleteById(id);
	}
}