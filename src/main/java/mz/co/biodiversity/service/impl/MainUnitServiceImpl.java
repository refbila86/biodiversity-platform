package mz.co.biodiversity.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mz.co.biodiversity.model.entity.MainUnitEntity;
import mz.co.biodiversity.repository.IMainUnitRepository;
import mz.co.biodiversity.service.IMainUnitService;

@Service
@Transactional
public class MainUnitServiceImpl implements IMainUnitService
{

	private final IMainUnitRepository repository;

	public MainUnitServiceImpl(IMainUnitRepository repository)
	{
		this.repository = repository;
	}

	@Override
	public MainUnitEntity create(MainUnitEntity entity, String username)
	{
		if (entity.getCode() == null || entity.getCode().isBlank())
			throw new IllegalArgumentException("Code e obrigatorio.");
		if (repository.existsByCode(entity.getCode().trim(), null))
			throw new IllegalArgumentException("Ja existe uma Main Unit com o code: " + entity.getCode());
		entity.setCode(entity.getCode().trim().toUpperCase());
		entity.setCreatedBy(username);
		entity.setStatus(MainUnitEntity.Status.DRAFT);
		entity.setActive(true);
		return repository.save(entity);
	}

	@Override
	public MainUnitEntity update(Long id, MainUnitEntity data, String username)
	{
		MainUnitEntity existing = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Main Unit nao encontrada: " + id));
		if (repository.existsByCode(data.getCode(), id))
			throw new IllegalArgumentException("Ja existe uma Main Unit com o code: " + data.getCode());
		existing.setCode(data.getCode().trim().toUpperCase());
		existing.setDescription(data.getDescription());
		existing.setSector(data.getSector());
		existing.setRemarks(data.getRemarks());
		existing.setUpdatedBy(username);
		return repository.update(existing);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<MainUnitEntity> findById(Long id)
	{
		return repository.findById(id);
	}

	@Override
	@Transactional(readOnly = true)
	public List<MainUnitEntity> findAllActive()
	{
		return repository.findAllActive();
	}

	@Override
	@Transactional(readOnly = true)
	public List<MainUnitEntity> search(String term)
	{
		return (term == null || term.isBlank()) ? repository.findAllActive() : repository.search(term.trim());
	}

	@Override
	@Transactional(readOnly = true)
	public List<MainUnitEntity> findBySector(Long sectorId)
	{
		return repository.findBySector(sectorId);
	}

	@Override
	public MainUnitEntity activate(Long id, String username)
	{
		MainUnitEntity e = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Main Unit nao encontrada: " + id));
		e.setStatus(MainUnitEntity.Status.ACTIVE);
		e.setActive(true);
		e.setUpdatedBy(username);
		return repository.update(e);
	}

	@Override
	public MainUnitEntity deactivate(Long id, String username)
	{
		MainUnitEntity e = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Main Unit nao encontrada: " + id));
		e.setStatus(MainUnitEntity.Status.INACTIVE);
		e.setActive(false);
		e.setUpdatedBy(username);
		return repository.update(e);
	}

	@Override
	public MainUnitEntity archive(Long id, String username)
	{
		MainUnitEntity e = repository.findById(id).orElseThrow(() -> new IllegalArgumentException("Main Unit nao encontrada: " + id));
		e.setStatus(MainUnitEntity.Status.ARCHIVED);
		e.setActive(false);
		e.setUpdatedBy(username);
		return repository.update(e);
	}

	@Override
	public void delete(Long id, String username, String reason)
	{
		repository.softDelete(id, username, reason);
	}

	@Override
	@Transactional(readOnly = true)
	public long countActive()
	{
		return repository.countActive();
	}

	@Override
	@Transactional(readOnly = true)
	public List<MainUnitEntity> searchAll(String term)
	{
		// todas as não eliminadas (activas e inactivas), com o sector já carregado
		return repository.search(term == null ? "" : term.trim());
	}
}