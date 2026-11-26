package mz.co.biodiversity.service.impl;

import mz.co.biodiversity.model.entity.PillarEntity;
import mz.co.biodiversity.repository.IPillarRepository;
import mz.co.biodiversity.service.IPillarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.OffsetDateTime;
import java.util.List;

@Service
@Transactional
public class PillarServiceImpl implements IPillarService
{

	@Autowired
	private IPillarRepository repository;

	@Override
	public List<PillarEntity> findAll()
	{
		return repository.findAll();
	}

	@Override
	public PillarEntity findById(Long id)
	{
		return repository.findById(id);
	}

	@Override
	public long countAll()
	{
		return repository.countAll();
	}

	@Override
	public List<PillarEntity> findByCode(String code)
	{
		return repository.findByCode(code);
	}

	@Override
	public List<PillarEntity> findByStatus(String status)
	{
		return repository.findByStatus(status);
	}

	@Override
	public PillarEntity save(PillarEntity entity)
	{
		if (entity.getId() == null)
		{
			entity.setCreatedAt(OffsetDateTime.now());
			if (entity.getStatus() == null)
				entity.setStatus("ACTIVE");
		} else
		{
			entity.setUpdatedAt(OffsetDateTime.now());
		}
		return repository.save(entity);
	}

	@Override
	public void deleteById(Long id)
	{
		repository.deleteById(id);
	}
}