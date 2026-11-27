package mz.co.biodiversity.repository;

import mz.co.biodiversity.model.entity.ProgramSpecificObjectiveEntity;
import java.util.List;

public interface IProgramSpecificObjectiveRepository
{
	ProgramSpecificObjectiveEntity save(ProgramSpecificObjectiveEntity entity);

	ProgramSpecificObjectiveEntity findById(Long id);

	List<ProgramSpecificObjectiveEntity> findAll();

	List<ProgramSpecificObjectiveEntity> findByProgramId(Long programId);

	List<ProgramSpecificObjectiveEntity> findActiveByProgramId(Long programId);

	long countByProgramId(Long programId);

	void delete(Long id);
}