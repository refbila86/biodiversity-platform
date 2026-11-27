package mz.co.biodiversity.service;

import mz.co.biodiversity.model.entity.ProgramSpecificObjectiveEntity;
import java.util.List;

public interface IProgramSpecificObjectiveService
{
	ProgramSpecificObjectiveEntity save(ProgramSpecificObjectiveEntity entity);

	ProgramSpecificObjectiveEntity findById(Long id);

	List<ProgramSpecificObjectiveEntity> findByProgramId(Long programId);

	List<ProgramSpecificObjectiveEntity> findActiveByProgramId(Long programId);

	long countByProgramId(Long programId);

	void delete(Long id);
}