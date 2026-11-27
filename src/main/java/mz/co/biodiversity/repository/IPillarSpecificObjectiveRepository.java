package mz.co.biodiversity.repository;

import mz.co.biodiversity.model.entity.PillarSpecificObjectiveEntity;
import java.util.List;

public interface IPillarSpecificObjectiveRepository
{
	PillarSpecificObjectiveEntity save(PillarSpecificObjectiveEntity entity);

	PillarSpecificObjectiveEntity findById(Long id);

	List<PillarSpecificObjectiveEntity> findAll();

	List<PillarSpecificObjectiveEntity> findByPillarId(Long pillarId);

	List<PillarSpecificObjectiveEntity> findActiveByPillarId(Long pillarId);

	long countByPillarId(Long pillarId);

	void delete(Long id);
}