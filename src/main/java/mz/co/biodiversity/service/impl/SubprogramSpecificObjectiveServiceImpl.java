package mz.co.biodiversity.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mz.co.biodiversity.model.entity.SubprogramSpecificObjectiveEntity;
import mz.co.biodiversity.repository.ISubprogramSpecificObjectiveRepository;
import mz.co.biodiversity.service.ISubprogramSpecificObjectiveService;

@Service
@Transactional
public class SubprogramSpecificObjectiveServiceImpl implements ISubprogramSpecificObjectiveService
{

	@Autowired
	private ISubprogramSpecificObjectiveRepository repository;

	@Override
	@Transactional(readOnly = true)
	public List<SubprogramSpecificObjectiveEntity> findAll()
	{
		return repository.findAll();
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<SubprogramSpecificObjectiveEntity> findById(Long id)
	{
		return repository.findById(id);
	}

	@Override
	@Transactional(readOnly = true)
	public List<SubprogramSpecificObjectiveEntity> findBySubprogram(Long subprogramId)
	{
		return repository.findBySubprogram(subprogramId);
	}

	@Override
	@Transactional(readOnly = true)
	public List<SubprogramSpecificObjectiveEntity> findOnlyActive()
	{
		return repository.findOnlyActive();
	}

	@Override
	public SubprogramSpecificObjectiveEntity save(SubprogramSpecificObjectiveEntity entity)
	{
		return repository.save(entity);
	}

	@Override
	public void deleteById(Long id)
	{
		repository.deleteById(id);
	}
}