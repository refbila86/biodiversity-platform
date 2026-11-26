package mz.co.biodiversity.service.impl;

import mz.co.biodiversity.model.entity.ResultIndicatorEntity;
import mz.co.biodiversity.repository.IResultIndicatorRepository;
import mz.co.biodiversity.service.IResultIndicatorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class ResultIndicatorServiceImpl implements IResultIndicatorService
{

	@Autowired
	private IResultIndicatorRepository repository;

	@Override
	public List<ResultIndicatorEntity> findAll()
	{
		return repository.findAll();
	}

	@Override
	public ResultIndicatorEntity findById(Long id)
	{
		return repository.findById(id);
	}

	@Override
	public long countAll()
	{
		return repository.countAll();
	}

	@Override
	public List<ResultIndicatorEntity> findByName(String name)
	{
		return repository.findByName(name);
	}

	@Override
	public List<ResultIndicatorEntity> findByActive(Boolean active)
	{
		return repository.findByActive(active);
	}

	@Override
	public List<ResultIndicatorEntity> findByYear(Integer year)
	{
		return repository.findByYear(year);
	}

	@Override
	public List<ResultIndicatorEntity> findByMeasureUnit(Long measureUnitId)
	{
		return repository.findByMeasureUnit(measureUnitId);
	}

	@Override
	public ResultIndicatorEntity save(ResultIndicatorEntity entity)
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