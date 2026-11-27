package mz.co.biodiversity.service;

import mz.co.biodiversity.model.entity.PillarSpecificObjectiveEntity;
import java.util.List;

public interface IPillarSpecificObjectiveService
{
	PillarSpecificObjectiveEntity save(PillarSpecificObjectiveEntity entity);

	PillarSpecificObjectiveEntity findById(Long id);

	List<PillarSpecificObjectiveEntity> findByPillarId(Long pillarId);

	List<PillarSpecificObjectiveEntity> findActiveByPillarId(Long pillarId);

	long countByPillarId(Long pillarId);

	void delete(Long id);
}