package mz.co.biodiversity.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mz.co.biodiversity.model.entity.SubprogramUnitEntity;
import mz.co.biodiversity.repository.ISubprogramUnitRepository;
import mz.co.biodiversity.service.ISubprogramUnitService;

@Service
@Transactional
public class SubprogramUnitServiceImpl implements ISubprogramUnitService
{

	@Autowired
	private ISubprogramUnitRepository repository;

	@Override
	public List<SubprogramUnitEntity> findAll()
	{
		return repository.findAll();
	}

	@Override
	public List<SubprogramUnitEntity> findBySubprogramId(Long subprogramId)
	{
		return repository.findBySubprogramId(subprogramId);
	}

	@Override
	public void save(SubprogramUnitEntity entity)
	{
		repository.save(entity);
	}

	@Override
	public void delete(Long id)
	{
		repository.delete(id);
	}
}