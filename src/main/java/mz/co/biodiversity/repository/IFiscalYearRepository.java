package mz.co.biodiversity.repository;

import java.util.List;
import java.util.Optional;
import mz.co.biodiversity.model.entity.FiscalYearEntity;

public interface IFiscalYearRepository
{

	List<FiscalYearEntity> findAll();

	List<FiscalYearEntity> findAllOrdered();

	long countAll();

	Optional<FiscalYearEntity> findById(Long id);

	Optional<FiscalYearEntity> findByYear(Integer year);

	List<FiscalYearEntity> findByActive(Boolean active);

	FiscalYearEntity save(FiscalYearEntity entity);

	void delete(Long id);
}