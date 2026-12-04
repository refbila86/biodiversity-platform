package mz.co.biodiversity.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mz.co.biodiversity.model.entity.ActionEntity;
import mz.co.biodiversity.repository.IActionRepository;
import mz.co.biodiversity.security.CurrentUserProvider;
import mz.co.biodiversity.service.IActionService;

@Service
@Transactional
public class ActionServiceImpl implements IActionService
{
	private final IActionRepository repository;
	private final CurrentUserProvider currentUserProvider;

	public ActionServiceImpl(IActionRepository repository, CurrentUserProvider currentUserProvider)
	{
		this.repository = repository;
		this.currentUserProvider = currentUserProvider;
	}

	@Override
	@Transactional(readOnly = true)
	public List<ActionEntity> findAll()
	{
		return repository.findAll();
	}

	@Override
	@Transactional(readOnly = true)
	public List<ActionEntity> findOnlyActive()
	{
		return repository.findOnlyActive();
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<ActionEntity> findById(Long id)
	{
		return repository.findById(id);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<ActionEntity> findByCode(String code)
	{
		return repository.findByCode(code);
	}

	@Override
	@Transactional(readOnly = true)
	public List<ActionEntity> findBySubprogramId(Long subprogramId)
	{
		return repository.findBySubprogramId(subprogramId);
	}

	@Override
	@Transactional(readOnly = true)
	public List<ActionEntity> findByUgbId(Long ugbId)
	{
		return repository.findByUgbId(ugbId);
	}

	@Override
	public ActionEntity save(ActionEntity entity)
	{
		// AUDITORIA GARANTIDA AQUI — o Bean já não precisa de se preocupar
		boolean isNew = entity.getId() == null;
		entity.applyAudit(currentUserProvider.getCurrentUserIdOrZero(), isNew);
		if (entity.getActive() == null)
		{
			entity.setActive(true);
		}
		if (entity.getStatus() == null || entity.getStatus().trim().isEmpty())
		{
			entity.setStatus("ACTIVE");
		}
		return repository.save(entity);
	}

	@Override
	public void deleteById(Long id)
	{
		repository.deleteById(id);
	}

	@Override
	@Transactional(readOnly = true)
	public List<ActionEntity> findAllOrdered()
	{
		return repository.findAllOrdered();
	}
}