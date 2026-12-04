package mz.co.biodiversity.service;

import java.util.List;
import java.util.Optional;

import mz.co.biodiversity.model.entity.ActionEntity;

public interface IActionService
{
	List<ActionEntity> findAll();

	List<ActionEntity> findOnlyActive();

	Optional<ActionEntity> findById(Long id);

	Optional<ActionEntity> findByCode(String code);

	List<ActionEntity> findBySubprogramId(Long subprogramId);

	List<ActionEntity> findByUgbId(Long ugbId);

	ActionEntity save(ActionEntity entity);
	
	List<ActionEntity> findAllOrdered();

	void deleteById(Long id);
}