package mz.co.biodiversity.repository;

import mz.co.biodiversity.model.entity.ProgramResultIndicatorEntity;
import java.util.List;
import java.util.Optional;

public interface IProgramResultIndicatorRepository
{
	ProgramResultIndicatorEntity save(ProgramResultIndicatorEntity entity);

	Optional<ProgramResultIndicatorEntity> findById(Long id);

	List<ProgramResultIndicatorEntity> findAll();

	List<ProgramResultIndicatorEntity> findByProgramId(Long programId);

	List<ProgramResultIndicatorEntity> findByResultIndicatorId(Long resultIndicatorId);

	Optional<ProgramResultIndicatorEntity> findByProgramAndResultIndicator(Long programId, Long resultIndicatorId);

	void delete(Long id);
}