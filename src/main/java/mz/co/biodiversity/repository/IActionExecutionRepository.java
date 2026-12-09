package mz.co.biodiversity.repository;

import java.util.List;
import java.util.Optional;
import mz.co.biodiversity.model.entity.ActionExecutionEntity;

public interface IActionExecutionRepository
{
	List<ActionExecutionEntity> findAll();

	Optional<ActionExecutionEntity> findById(Long id);

	long countAll();

	List<ActionExecutionEntity> findByActionId(Long actionId);

	List<ActionExecutionEntity> findByFundingSourceId(Long fundingSourceId);

	List<ActionExecutionEntity> findByValidationStatusId(Long validationStatusId);

	List<ActionExecutionEntity> findByRecordedById(Long recordedById);

	List<ActionExecutionEntity> findByValidatedById(Long validatedById);

	ActionExecutionEntity save(ActionExecutionEntity entity);

	void deleteById(Long id);
}