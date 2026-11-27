package mz.co.biodiversity.repository;

import mz.co.biodiversity.model.entity.ProgramProductIndicatorEntity;
import java.util.List;
import java.util.Optional;

public interface IProgramProductIndicatorRepository
{
	ProgramProductIndicatorEntity save(ProgramProductIndicatorEntity entity);

	Optional<ProgramProductIndicatorEntity> findById(Long id);

	List<ProgramProductIndicatorEntity> findAll();

	List<ProgramProductIndicatorEntity> findByProgramId(Long programId);

	List<ProgramProductIndicatorEntity> findByProductIndicatorId(Long productIndicatorId);

	Optional<ProgramProductIndicatorEntity> findByProgramAndProductIndicator(Long programId, Long productIndicatorId);

	void delete(Long id);
}