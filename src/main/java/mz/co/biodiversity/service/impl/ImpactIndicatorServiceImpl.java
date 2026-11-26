package mz.co.biodiversity.service.impl;

import mz.co.biodiversity.model.entity.ImpactIndicatorEntity;
import mz.co.biodiversity.repository.IImpactIndicatorRepository;
import mz.co.biodiversity.service.IImpactIndicatorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class ImpactIndicatorServiceImpl implements IImpactIndicatorService
{

	@Autowired
	private IImpactIndicatorRepository repository;

	@Override
	public List<ImpactIndicatorEntity> findAll()
	{
		return repository.findAll();
	}

	@Override
	public ImpactIndicatorEntity findById(Long id)
	{
		return repository.findById(id);
	}

	@Override
	public long countAll()
	{
		return repository.countAll();
	}

	@Override
	public List<ImpactIndicatorEntity> findByName(String name)
	{
		return repository.findByName(name);
	}

	@Override
	public List<ImpactIndicatorEntity> findByActive(Boolean active)
	{
		return repository.findByActive(active);
	}

	@Override
	public List<ImpactIndicatorEntity> findByYear(Integer year)
	{
		return repository.findByYear(year);
	}

	@Override
	public List<ImpactIndicatorEntity> findByMeasureUnit(Long measureUnitId)
	{
		return repository.findByMeasureUnit(measureUnitId);
	}

	@Override
	public ImpactIndicatorEntity save(ImpactIndicatorEntity entity)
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