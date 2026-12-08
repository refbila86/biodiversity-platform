package mz.co.biodiversity.repository;

import java.util.List;
import java.util.Optional;
import mz.co.biodiversity.model.entity.CurrencyEntity;

public interface ICurrencyRepository
{

	List<CurrencyEntity> findAll();

	List<CurrencyEntity> findAllOrdered();

	long countAll();

	Optional<CurrencyEntity> findById(Long id);

	Optional<CurrencyEntity> findByCountry(String country);

	Optional<CurrencyEntity> findBySymbol(String symbol);

	CurrencyEntity save(CurrencyEntity entity);

	void delete(Long id);
}