package mz.co.biodiversity.service.impl;

import java.util.List;
import java.util.Optional;
import mz.co.biodiversity.model.entity.FiscalYearEntity;
import mz.co.biodiversity.repository.IFiscalYearRepository;
import mz.co.biodiversity.service.IFiscalYearService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class FiscalYearServiceImpl implements IFiscalYearService
{

	@Autowired
	private IFiscalYearRepository repository;

	@Override
	@Transactional(readOnly = true)
	public List<FiscalYearEntity> findAll()
	{
		return repository.findAll();
	}

	@Override
	@Transactional(readOnly = true)
	public List<FiscalYearEntity> findAllOrdered()
	{
		return repository.findAllOrdered();
	}

	@Override
	@Transactional(readOnly = true)
	public long countAll()
	{
		return repository.countAll();
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<FiscalYearEntity> findById(Long id)
	{
		return repository.findById(id);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<FiscalYearEntity> findByYear(Integer year)
	{
		return repository.findByYear(year);
	}

	@Override
	@Transactional(readOnly = true)
	public List<FiscalYearEntity> findByActive(Boolean active)
	{
		return repository.findByActive(active);
	}

	@Override
	public FiscalYearEntity save(FiscalYearEntity entity)
	{
		if (entity.getActive() == null)
		{
			entity.setActive(Boolean.TRUE);
		}
		return repository.save(entity);
	}

	@Override
	public void delete(Long id)
	{
		repository.delete(id);
	}
}