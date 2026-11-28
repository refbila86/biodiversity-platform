package mz.co.biodiversity.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mz.co.biodiversity.model.entity.ProgramResultIndicatorEntity;
import mz.co.biodiversity.repository.IProgramResultIndicatorRepository;
import mz.co.biodiversity.service.IProgramResultIndicatorService;

@Service
@Transactional
public class ProgramResultIndicatorServiceImpl implements IProgramResultIndicatorService
{
	@Autowired
	private IProgramResultIndicatorRepository repository;

	@Override
	public ProgramResultIndicatorEntity save(ProgramResultIndicatorEntity entity)
	{
		return repository.save(entity);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<ProgramResultIndicatorEntity> findById(Long id)
	{
		return repository.findById(id);
	}

	@Override
	@Transactional(readOnly = true)
	public List<ProgramResultIndicatorEntity> findAll()
	{
		return repository.findAll();
	}

	@Override
	@Transactional(readOnly = true)
	public List<ProgramResultIndicatorEntity> findByProgramId(Long programId)
	{
		return repository.findByProgramId(programId);
	}

	@Override
	@Transactional(readOnly = true)
	public List<ProgramResultIndicatorEntity> findByResultIndicatorId(Long resultIndicatorId)
	{
		return repository.findByResultIndicatorId(resultIndicatorId);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<ProgramResultIndicatorEntity> findByProgramAndResultIndicator(Long programId, Long resultIndicatorId)
	{
		return repository.findByProgramAndResultIndicator(programId, resultIndicatorId);
	}

	@Override
	public void delete(Long id)
	{
		repository.delete(id);
	}
}