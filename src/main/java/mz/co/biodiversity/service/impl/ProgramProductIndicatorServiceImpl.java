package mz.co.biodiversity.service.impl;

import jakarta.transaction.Transactional;
import mz.co.biodiversity.model.entity.ProgramProductIndicatorEntity;
import mz.co.biodiversity.repository.IProgramProductIndicatorRepository;
import mz.co.biodiversity.service.IProgramProductIndicatorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ProgramProductIndicatorServiceImpl implements IProgramProductIndicatorService
{
	@Autowired
	private IProgramProductIndicatorRepository repository;

	@Override
	public ProgramProductIndicatorEntity save(ProgramProductIndicatorEntity entity)
	{
		return repository.save(entity);
	}

	@Override
	public ProgramProductIndicatorEntity findById(Long id)
	{
		return repository.findById(id).orElse(null);
	}

	@Override
	public List<ProgramProductIndicatorEntity> findAll()
	{
		return repository.findAll();
	}

	@Override
	public List<ProgramProductIndicatorEntity> findByProgramId(Long programId)
	{
		return repository.findByProgramId(programId);
	}

	@Override
	public Optional<ProgramProductIndicatorEntity> findByProgramAndProductIndicator(Long programId, Long productIndicatorId)
	{
		return repository.findByProgramAndProductIndicator(programId, productIndicatorId);
	}

	@Override
	public void delete(Long id)
	{
		repository.delete(id);
	}
}