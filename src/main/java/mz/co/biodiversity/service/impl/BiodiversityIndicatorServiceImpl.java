package mz.co.biodiversity.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import mz.co.biodiversity.model.entity.BiodiversityIndicatorEntity;
import mz.co.biodiversity.repository.IBiodiversityIndicatorRepository;
import mz.co.biodiversity.service.IBiodiversityIndicatorService;

@Service
public class BiodiversityIndicatorServiceImpl implements IBiodiversityIndicatorService
{

	private final IBiodiversityIndicatorRepository repository;

	public BiodiversityIndicatorServiceImpl(IBiodiversityIndicatorRepository repository)
	{
		this.repository = repository;
	}

	@Override
	public List<BiodiversityIndicatorEntity> findAll()
	{
		return repository.findAll();
	}

	@Override
	public List<BiodiversityIndicatorEntity> findAllActive()
	{
		return repository.findAllActive();
	}

	@Override
	public Optional<BiodiversityIndicatorEntity> findById(Long id)
	{
		return repository.findById(id);
	}

	@Override
	public List<BiodiversityIndicatorEntity> findByProgramId(Long programId)
	{
		return repository.findByProgramId(programId);
	}

	@Override
	public BiodiversityIndicatorEntity save(BiodiversityIndicatorEntity entity)
	{
		return repository.save(entity);
	}

	@Override
	public void deleteById(Long id)
	{
		repository.deleteById(id);
	}
}