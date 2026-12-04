package mz.co.biodiversity.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import mz.co.biodiversity.model.entity.ActionTargetEntity;
import mz.co.biodiversity.repository.IActionTargetRepository;
import mz.co.biodiversity.service.IActionTargetService;

@Service
public class ActionTargetServiceImpl implements IActionTargetService
{
	private final IActionTargetRepository repository;

	public ActionTargetServiceImpl(IActionTargetRepository repository)
	{
		this.repository = repository;
	}

	@Override
	public List<ActionTargetEntity> findAll()
	{
		return repository.findAllOrdered();
	}

	@Override
	public Optional<ActionTargetEntity> findById(Long id)
	{
		return repository.findById(id);
	}

	@Override
	public long countAll()
	{
		return repository.countAll();
	}

	@Override
	public List<ActionTargetEntity> findByActionId(Long actionId)
	{
		return repository.findByActionId(actionId);
	}

	@Override
	public List<ActionTargetEntity> findByTargetId(Long targetId)
	{
		return repository.findByTargetId(targetId);
	}

	@Override
	public ActionTargetEntity save(ActionTargetEntity entity)
	{
		return repository.save(entity);
	}

	@Override
	public void deleteById(Long id)
	{
		repository.deleteById(id);
	}
}
