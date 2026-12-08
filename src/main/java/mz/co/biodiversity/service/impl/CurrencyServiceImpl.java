package mz.co.biodiversity.service.impl;

import java.util.List;
import java.util.Optional;
import mz.co.biodiversity.model.entity.CurrencyEntity;
import mz.co.biodiversity.repository.ICurrencyRepository;
import mz.co.biodiversity.service.ICurrencyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CurrencyServiceImpl implements ICurrencyService {

    @Autowired
    private ICurrencyRepository repository;

    @Override
    @Transactional(readOnly = true)
    public List<CurrencyEntity> findAll() {
        return repository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CurrencyEntity> findAllOrdered() {
        return repository.findAllOrdered();
    }

    @Override
    @Transactional(readOnly = true)
    public long countAll() {
        return repository.countAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CurrencyEntity> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CurrencyEntity> findByCountry(String country) {
        return repository.findByCountry(country);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CurrencyEntity> findBySymbol(String symbol) {
        return repository.findBySymbol(symbol);
    }

    @Override
    public CurrencyEntity save(CurrencyEntity entity) {
        return repository.save(entity);
    }

    @Override
    public void delete(Long id) {
        repository.delete(id);
    }
}