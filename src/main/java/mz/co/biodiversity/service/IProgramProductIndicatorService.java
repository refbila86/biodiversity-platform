package mz.co.biodiversity.service;

import mz.co.biodiversity.model.entity.ProgramProductIndicatorEntity;
import java.util.List;
import java.util.Optional;

public interface IProgramProductIndicatorService
{
	ProgramProductIndicatorEntity save(ProgramProductIndicatorEntity entity);

	ProgramProductIndicatorEntity findById(Long id);

	List<ProgramProductIndicatorEntity> findAll();

	List<ProgramProductIndicatorEntity> findByProgramId(Long programId);

	Optional<ProgramProductIndicatorEntity> findByProgramAndProductIndicator(Long programId, Long productIndicatorId);

	void delete(Long id);
}