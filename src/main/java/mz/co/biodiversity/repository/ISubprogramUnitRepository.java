package mz.co.biodiversity.repository;

import java.util.List;

import mz.co.biodiversity.model.entity.SubprogramUnitEntity;

public interface ISubprogramUnitRepository
{
	List<SubprogramUnitEntity> findAll();

	List<SubprogramUnitEntity> findBySubprogramId(Long subprogramId);

	SubprogramUnitEntity findBySubprogramIdAndInstitutionId(Long subprogramId, Long institutionId);

	void save(SubprogramUnitEntity entity);

	void delete(Long id);
}