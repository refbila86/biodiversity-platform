package mz.co.biodiversity.service.impl;

import java.util.List;
import java.util.Optional;
import mz.co.biodiversity.model.entity.ActionBudgetEntity;
import mz.co.biodiversity.repository.IActionBudgetRepository;
import mz.co.biodiversity.service.IActionBudgetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ActionBudgetServiceImpl implements IActionBudgetService
{

	@Autowired
	private IActionBudgetRepository repository;

	@Override
	@Transactional(readOnly = true)
	public List<ActionBudgetEntity> findAll()
	{
		return repository.findAll();
	}

	@Override
	@Transactional(readOnly = true)
	public long countAll()
	{
		return repository.countAll();
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<ActionBudgetEntity> findById(Long id)
	{
		return repository.findById(id);
	}

	@Override
	@Transactional(readOnly = true)
	public List<ActionBudgetEntity> findByActionId(Long actionId)
	{
		return repository.findByActionId(actionId);
	}

	@Override
	@Transactional(readOnly = true)
	public List<ActionBudgetEntity> findByFundingSourceId(Long fundingSourceId)
	{
		return repository.findByFundingSourceId(fundingSourceId);
	}

	@Override
	public ActionBudgetEntity save(ActionBudgetEntity entity)
	{
		return repository.save(entity);
	}

	@Override
	public void delete(Long id)
	{
		repository.delete(id);
	}
}