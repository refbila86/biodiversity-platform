package mz.co.biodiversity.repository;

import java.util.List;
import java.util.Optional;

import mz.co.biodiversity.model.entity.SubprogramSpecificObjectiveEntity;

public interface ISubprogramSpecificObjectiveRepository
{

	List<SubprogramSpecificObjectiveEntity> findAll();

	Optional<SubprogramSpecificObjectiveEntity> findById(Long id);

	List<SubprogramSpecificObjectiveEntity> findBySubprogram(Long subprogramId);

	List<SubprogramSpecificObjectiveEntity> findOnlyActive();

	SubprogramSpecificObjectiveEntity save(SubprogramSpecificObjectiveEntity entity);

	void deleteById(Long id);
}