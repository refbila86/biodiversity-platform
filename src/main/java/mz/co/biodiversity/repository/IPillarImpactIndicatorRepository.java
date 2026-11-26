package mz.co.biodiversity.repository;

import java.util.List;
import mz.co.biodiversity.model.entity.PillarImpactIndicatorEntity;

public interface IPillarImpactIndicatorRepository
{

	PillarImpactIndicatorEntity save(PillarImpactIndicatorEntity entity);

	PillarImpactIndicatorEntity update(PillarImpactIndicatorEntity entity);

	void delete(Long id);

	void deleteByPillarAndIndicator(Long pillarId, Long indicatorId);

	PillarImpactIndicatorEntity findById(Long id);

	List<PillarImpactIndicatorEntity> findAll();

	List<PillarImpactIndicatorEntity> findByPillarId(Long pillarId);

	List<PillarImpactIndicatorEntity> findByIndicatorId(Long indicatorId);

	PillarImpactIndicatorEntity findByPillarIdAndIndicatorId(Long pillarId, Long indicatorId);

	boolean existsByPillarIdAndIndicatorId(Long pillarId, Long indicatorId);

	long countByPillarId(Long pillarId);
}