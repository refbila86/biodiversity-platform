package mz.co.biodiversity.service.impl;

import mz.co.biodiversity.model.entity.MeasureUnitEntity;
import mz.co.biodiversity.repository.IMeasureUnitRepository;
import mz.co.biodiversity.service.IMeasureUnitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class MeasureUnitServiceImpl implements IMeasureUnitService
{

	@Autowired
	private IMeasureUnitRepository repository;

	@Override
	public List<MeasureUnitEntity> findAll()
	{
		return repository.findAll();
	}

	@Override
	public MeasureUnitEntity findById(Long id)
	{
		return repository.findById(id);
	}

	@Override
	public long countAll()
	{
		return repository.countAll();
	}

	@Override
	public List<MeasureUnitEntity> findByName(String name)
	{
		return repository.findByName(name);
	}

	@Override
	public List<MeasureUnitEntity> findByActive(Boolean active)
	{
		return repository.findByActive(active);
	}

	@Override
	public List<MeasureUnitEntity> findByYear(Integer year)
	{
		return repository.findByYear(year);
	}

	@Override
	public MeasureUnitEntity save(MeasureUnitEntity entity)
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