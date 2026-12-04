package mz.co.biodiversity.repository;

import java.util.List;
import java.util.Optional;

import mz.co.biodiversity.model.entity.ActionEntity;

public interface IActionRepository
{
	List<ActionEntity> findAll();

	List<ActionEntity> findAllOrdered();

	List<ActionEntity> findOnlyActive();

	Optional<ActionEntity> findById(Long id);

	Optional<ActionEntity> findByCode(String code);

	List<ActionEntity> findBySubprogramId(Long subprogramId);

	List<ActionEntity> findByUgbId(Long ugbId);

	long countAll();

	ActionEntity save(ActionEntity entity);

	void deleteById(Long id);
	
	List<ActionEntity> findByInstitutionId(Long institutionId);

}