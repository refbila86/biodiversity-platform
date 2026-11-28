// PriorityIndicatorServiceImpl
package mz.co.biodiversity.service.impl;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import mz.co.biodiversity.model.entity.PriorityIndicatorEntity;
import mz.co.biodiversity.repository.IPriorityIndicatorRepository;
import mz.co.biodiversity.service.IPriorityIndicatorService;

@Service
public class PriorityIndicatorServiceImpl implements IPriorityIndicatorService
{

	private final IPriorityIndicatorRepository repository;

	public PriorityIndicatorServiceImpl(IPriorityIndicatorRepository repository)
	{
		this.repository = repository;
	}

	@Override
	public List<PriorityIndicatorEntity> findAll()
	{
		return repository.findAll();
	}

	@Override
	public List<PriorityIndicatorEntity> findAllActive()
	{
		return repository.findAllActive();
	}

	@Override
	public Optional<PriorityIndicatorEntity> findById(Long id)
	{
		return repository.findById(id);
	}

	@Override
	public PriorityIndicatorEntity save(PriorityIndicatorEntity entity)
	{
		return repository.save(entity);
	}

	@Override
	public void deleteById(Long id)
	{
		repository.deleteById(id);
	}
}