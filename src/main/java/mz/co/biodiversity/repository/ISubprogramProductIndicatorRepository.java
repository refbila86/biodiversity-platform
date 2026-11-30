package mz.co.biodiversity.repository;

import java.util.List;
import java.util.Optional;

import mz.co.biodiversity.model.entity.ProductIndicatorEntity;
import mz.co.biodiversity.model.entity.SubprogramProductIndicatorEntity;

public interface ISubprogramProductIndicatorRepository
{

	List<SubprogramProductIndicatorEntity> findAll();

	Optional<SubprogramProductIndicatorEntity> findById(Long id);

	List<SubprogramProductIndicatorEntity> findBySubprogram(Long subprogramId);

	Optional<SubprogramProductIndicatorEntity> findBySubprogramAndIndicator(Long subprogramId, Long productIndicatorId);

	List<SubprogramProductIndicatorEntity> findOnlyActive();

	SubprogramProductIndicatorEntity save(SubprogramProductIndicatorEntity entity);

	void deleteById(Long id);
	
	List<ProductIndicatorEntity> findOnlyActivePrograms();

}