package mz.co.biodiversity.service.impl;

import mz.co.biodiversity.model.entity.ProgramSpecificObjectiveEntity;
import mz.co.biodiversity.repository.IProgramSpecificObjectiveRepository;
import mz.co.biodiversity.service.IProgramSpecificObjectiveService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.OffsetDateTime;
import java.util.List;

@Service
public class ProgramSpecificObjectiveServiceImpl implements IProgramSpecificObjectiveService
{
	@Autowired
	private IProgramSpecificObjectiveRepository repository;

	@Override
	@Transactional
	public ProgramSpecificObjectiveEntity save(ProgramSpecificObjectiveEntity entity)
	{
		if (entity == null)
			throw new IllegalArgumentException("Objectivo específico é obrigatório.");
		if (entity.getProgram() == null || entity.getProgram().getId() == null)
			throw new IllegalArgumentException("Programa é obrigatório.");
		if (entity.getDescription() == null || entity.getDescription().trim().isEmpty())
			throw new IllegalArgumentException("A descrição do objectivo específico é obrigatória.");
		if (entity.getYear() == null)
			entity.setYear(OffsetDateTime.now().getYear());
		if (entity.getStatus() == null || entity.getStatus().trim().isEmpty())
			entity.setStatus("ACTIVE");
		if (entity.getId() == null)
			entity.setCreatedAt(OffsetDateTime.now());
		else
			entity.setUpdatedAt(OffsetDateTime.now());
		entity.setDescription(entity.getDescription().trim());
		return repository.save(entity);
	}

	@Override
	@Transactional(readOnly = true)
	public ProgramSpecificObjectiveEntity findById(Long id)
	{
		return repository.findById(id);
	}

	@Override
	@Transactional(readOnly = true)
	public List<ProgramSpecificObjectiveEntity> findByProgramId(Long programId)
	{
		return repository.findByProgramId(programId);
	}

	@Override
	@Transactional(readOnly = true)
	public List<ProgramSpecificObjectiveEntity> findActiveByProgramId(Long programId)
	{
		return repository.findActiveByProgramId(programId);
	}

	@Override
	@Transactional(readOnly = true)
	public long countByProgramId(Long programId)
	{
		return repository.countByProgramId(programId);
	}

	@Override
	@Transactional
	public void delete(Long id)
	{
		repository.delete(id);
	}
}