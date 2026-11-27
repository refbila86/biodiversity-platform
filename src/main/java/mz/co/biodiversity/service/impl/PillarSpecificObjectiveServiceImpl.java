package mz.co.biodiversity.service.impl;

import mz.co.biodiversity.model.entity.PillarSpecificObjectiveEntity;
import mz.co.biodiversity.repository.IPillarSpecificObjectiveRepository;
import mz.co.biodiversity.service.IPillarSpecificObjectiveService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.OffsetDateTime;
import java.util.List;

@Service
public class PillarSpecificObjectiveServiceImpl implements IPillarSpecificObjectiveService
{
	@Autowired
	private IPillarSpecificObjectiveRepository repository;

	@Override
	@Transactional
	public PillarSpecificObjectiveEntity save(PillarSpecificObjectiveEntity entity)
	{
		if (entity == null)
		{
			throw new IllegalArgumentException("Objectivo específico é obrigatório.");
		}
		if (entity.getPillar() == null || entity.getPillar().getId() == null)
		{
			throw new IllegalArgumentException("Pilar é obrigatório.");
		}
		if (entity.getDescription() == null || entity.getDescription().trim().isEmpty())
		{
			throw new IllegalArgumentException("A descrição do objectivo específico é obrigatória.");
		}
		if (entity.getYear() == null)
		{
			entity.setYear(OffsetDateTime.now().getYear());
		}
		if (entity.getStatus() == null || entity.getStatus().trim().isEmpty())
		{
			entity.setStatus("ACTIVE");
		}
		if (entity.getId() == null)
		{
			// CORRIGIDO: era LocalDateTime.now(), a entidade espera OffsetDateTime
			entity.setCreatedAt(OffsetDateTime.now());
		} else
		{
			entity.setUpdatedAt(OffsetDateTime.now());
		}
		entity.setDescription(entity.getDescription().trim());
		return repository.save(entity);
	}

	@Override
	@Transactional(readOnly = true)
	public PillarSpecificObjectiveEntity findById(Long id)
	{
		return repository.findById(id);
	}

	@Override
	@Transactional(readOnly = true)
	public List<PillarSpecificObjectiveEntity> findByPillarId(Long pillarId)
	{
		return repository.findByPillarId(pillarId);
	}

	@Override
	@Transactional(readOnly = true)
	public List<PillarSpecificObjectiveEntity> findActiveByPillarId(Long pillarId)
	{
		return repository.findActiveByPillarId(pillarId);
	}

	@Override
	@Transactional(readOnly = true)
	public long countByPillarId(Long pillarId)
	{
		return repository.countByPillarId(pillarId);
	}

	@Override
	@Transactional
	public void delete(Long id)
	{
		repository.delete(id);
	}
}