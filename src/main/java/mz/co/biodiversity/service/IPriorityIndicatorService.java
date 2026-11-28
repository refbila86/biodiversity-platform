// IPriorityIndicatorService
package mz.co.biodiversity.service;

import java.util.List;
import java.util.Optional;
import mz.co.biodiversity.model.entity.PriorityIndicatorEntity;

public interface IPriorityIndicatorService
{
	List<PriorityIndicatorEntity> findAll();

	List<PriorityIndicatorEntity> findAllActive();

	Optional<PriorityIndicatorEntity> findById(Long id);

	PriorityIndicatorEntity save(PriorityIndicatorEntity entity);

	void deleteById(Long id);
}