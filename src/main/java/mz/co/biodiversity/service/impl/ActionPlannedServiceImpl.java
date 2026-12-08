package mz.co.biodiversity.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mz.co.biodiversity.model.entity.ActionPlannedEntity;
import mz.co.biodiversity.repository.IActionPlannedRepository;
import mz.co.biodiversity.service.IActionPlannedService;

@Service
@Transactional
public class ActionPlannedServiceImpl implements IActionPlannedService
{
	private final IActionPlannedRepository repository;

	public ActionPlannedServiceImpl(IActionPlannedRepository repository)
	{
		this.repository = repository;
	}

	@Override
	@Transactional(readOnly = true)
	public List<ActionPlannedEntity> findAll()
	{
		return repository.findAll();
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<ActionPlannedEntity> findById(Long id)
	{
		return repository.findById(id);
	}

	@Override
	@Transactional(readOnly = true)
	public List<ActionPlannedEntity> findByAction(Long actionId)
	{
		return repository.findByAction(actionId);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<ActionPlannedEntity> findByActionAndTarget(Long actionId, Long targetId)
	{
		return repository.findByActionAndTarget(actionId, targetId);
	}

	@Override
	public ActionPlannedEntity save(ActionPlannedEntity entity)
	{
		return repository.save(entity);
	}

	@Override
	public void delete(Long id)
	{
		repository.delete(id);
	}

	@Override
	@Transactional(readOnly = true)
	public long countAll()
	{
		return repository.countAll();
	}
	
	@Override
	public List<ActionPlannedEntity> findByActionId(Long actionId)
	{
	    return repository.findByActionId(actionId);
	}
}