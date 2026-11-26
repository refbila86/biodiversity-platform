package mz.co.biodiversity.service.impl;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import mz.co.biodiversity.model.entity.SectorEntity;
import mz.co.biodiversity.repository.SectorRepository;
import mz.co.biodiversity.service.ISectorService;

@Service
@Transactional
public class SectorServiceImpl implements ISectorService
{
	private final SectorRepository repository;

	public SectorServiceImpl(SectorRepository repository)
	{
		this.repository = repository;
	}

	@Override
	@Transactional(readOnly = true)
	public List<SectorEntity> findAll()
	{
		return repository.findAllOrdered();
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<SectorEntity> findById(Long id)
	{
		if (id == null)
			return Optional.empty();
		return repository.findById(id);
	}

	@Override
	public SectorEntity save(SectorEntity entity)
	{
		if (entity == null)
		{
			throw new IllegalArgumentException("Sector não pode ser nulo.");
		}
		if (entity.getCode() != null)
		{
			entity.setCode(entity.getCode().trim().toUpperCase());
		}
		if (entity.getName() != null)
		{
			entity.setName(entity.getName().trim());
		}
		if (entity.getDescription() != null)
		{
			entity.setDescription(entity.getDescription().trim());
		}
		if (entity.getCode() == null || entity.getCode().isEmpty())
		{
			throw new IllegalArgumentException("Código é obrigatório.");
		}
		if (entity.getName() == null || entity.getName().isEmpty())
		{
			throw new IllegalArgumentException("Nome é obrigatório.");
		}

		boolean duplicate = (entity.getId() == null) ? repository.existsByCodeIgnoreCase(entity.getCode())
				: repository.existsByCodeIgnoreCaseAndIdNot(entity.getCode(), entity.getId());

		if (duplicate)
		{
			throw new IllegalArgumentException("Já existe um sector com o código '" + entity.getCode() + "'.");
		}

		if (entity.getActive() == null)
		{
			entity.setActive(true);
		}

		return repository.save(entity);
	}

	@Override
	public void deleteById(Long id)
	{
		if (id == null)
			return;
		if (!repository.existsById(id))
		{
			throw new IllegalArgumentException("Sector não encontrado: " + id);
		}
		repository.deleteById(id);
	}
}