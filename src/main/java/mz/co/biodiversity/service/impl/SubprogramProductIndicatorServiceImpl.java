package mz.co.biodiversity.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mz.co.biodiversity.model.entity.ProductIndicatorEntity;
import mz.co.biodiversity.model.entity.SubprogramProductIndicatorEntity;
import mz.co.biodiversity.repository.ISubprogramProductIndicatorRepository;
import mz.co.biodiversity.service.ISubprogramProductIndicatorService;

@Service
@Transactional
public class SubprogramProductIndicatorServiceImpl implements ISubprogramProductIndicatorService
{

	@Autowired
	private ISubprogramProductIndicatorRepository repository;

	@Override
	@Transactional(readOnly = true)
	public List<SubprogramProductIndicatorEntity> findAll()
	{
		return repository.findAll();
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<SubprogramProductIndicatorEntity> findById(Long id)
	{
		return repository.findById(id);
	}

	@Override
	@Transactional(readOnly = true)
	public List<SubprogramProductIndicatorEntity> findBySubprogram(Long subprogramId)
	{
		return repository.findBySubprogram(subprogramId);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<SubprogramProductIndicatorEntity> findBySubprogramAndIndicator(Long subprogramId, Long productIndicatorId)
	{
		return repository.findBySubprogramAndIndicator(subprogramId, productIndicatorId);
	}

	@Override
	@Transactional(readOnly = true)
	public List<SubprogramProductIndicatorEntity> findOnlyActive()
	{
		return repository.findOnlyActive();
	}

	@Override
	public SubprogramProductIndicatorEntity save(SubprogramProductIndicatorEntity entity)
	{
		return repository.save(entity);
	}

	@Override
	public void deleteById(Long id)
	{
		repository.deleteById(id);
	}

	@Override
	public List<ProductIndicatorEntity> findOnlyActivePrograms()
	{
		return repository.findOnlyActivePrograms();
	}
}