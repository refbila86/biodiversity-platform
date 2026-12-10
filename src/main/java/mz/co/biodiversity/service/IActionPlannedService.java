package mz.co.biodiversity.service;

import java.util.List;
import java.util.Optional;

import mz.co.biodiversity.model.entity.ActionPlannedEntity;

public interface IActionPlannedService
{
	List<ActionPlannedEntity> findAll();
	
	List<ActionPlannedEntity> findByActionId(Long actionId);

	Optional<ActionPlannedEntity> findById(Long id);

	List<ActionPlannedEntity> findByAction(Long actionId);

	Optional<ActionPlannedEntity> findByActionAndTarget(Long actionId, Long targetId);

	ActionPlannedEntity save(ActionPlannedEntity entity);

	void delete(Long id);

	long countAll();
}