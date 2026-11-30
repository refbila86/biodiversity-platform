package mz.co.biodiversity.service;

import java.util.List;

import mz.co.biodiversity.model.entity.SubprogramUnitEntity;

public interface ISubprogramUnitService
{
	List<SubprogramUnitEntity> findAll();

	List<SubprogramUnitEntity> findBySubprogramId(Long subprogramId);

	void save(SubprogramUnitEntity entity);

	void delete(Long id);
}