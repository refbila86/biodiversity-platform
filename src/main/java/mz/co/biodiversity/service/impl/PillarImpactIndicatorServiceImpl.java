package mz.co.biodiversity.service.impl;

import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import mz.co.biodiversity.model.entity.ImpactIndicatorEntity;
import mz.co.biodiversity.model.entity.PillarEntity;
import mz.co.biodiversity.model.entity.PillarImpactIndicatorEntity;
import mz.co.biodiversity.repository.IImpactIndicatorRepository;
import mz.co.biodiversity.repository.IPillarImpactIndicatorRepository;
import mz.co.biodiversity.repository.IPillarRepository;
import mz.co.biodiversity.service.IPillarImpactIndicatorService;

@Service
public class PillarImpactIndicatorServiceImpl implements IPillarImpactIndicatorService {

    @Autowired
    private IPillarImpactIndicatorRepository repository;

    @Autowired
    private IPillarRepository pillarRepository;

    @Autowired
    private IImpactIndicatorRepository impactIndicatorRepository;

    @Override
    @Transactional
    public PillarImpactIndicatorEntity save(PillarImpactIndicatorEntity entity) {
        return repository.save(entity);
    }

    @Override
    @Transactional
    public PillarImpactIndicatorEntity update(PillarImpactIndicatorEntity entity) {
        return repository.update(entity);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        repository.delete(id);
    }

    @Override
    @Transactional
    public void deleteByPillarAndIndicator(Long pillarId, Long indicatorId) {
        repository.deleteByPillarAndIndicator(pillarId, indicatorId);
    }

    @Override
    @Transactional(readOnly = true)
    public PillarImpactIndicatorEntity findById(Long id) {
        return repository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PillarImpactIndicatorEntity> findAll() {
        return repository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PillarImpactIndicatorEntity> findByPillarId(Long pillarId) {
        return repository.findByPillarId(pillarId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PillarImpactIndicatorEntity> findByIndicatorId(Long indicatorId) {
        return repository.findByIndicatorId(indicatorId);
    }

    @Override
    @Transactional(readOnly = true)
    public PillarImpactIndicatorEntity findByPillarIdAndIndicatorId(Long pillarId, Long indicatorId) {
        return repository.findByPillarIdAndIndicatorId(pillarId, indicatorId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByPillarIdAndIndicatorId(Long pillarId, Long indicatorId) {
        return repository.existsByPillarIdAndIndicatorId(pillarId, indicatorId);
    }

    @Override
    @Transactional(readOnly = true)
    public long countByPillarId(Long pillarId) {
        return repository.countByPillarId(pillarId);
    }

    @Override
    @Transactional
    public PillarImpactIndicatorEntity associate(Long pillarId, Long indicatorId) {
        PillarImpactIndicatorEntity existing = repository.findByPillarIdAndIndicatorId(pillarId, indicatorId);
        if (existing != null) {
            return existing;
        }
        PillarEntity pillar = pillarRepository.findById(pillarId);
        ImpactIndicatorEntity indicator = impactIndicatorRepository.findById(indicatorId);
        if (pillar == null || indicator == null) {
            return null;
        }
        PillarImpactIndicatorEntity entity = new PillarImpactIndicatorEntity();
        entity.setPillar(pillar);
        entity.setImpactIndicator(indicator);
        entity.setYear(LocalDate.now().getYear());
        entity.setStatus("ACTIVE");
        return repository.save(entity);
    }

    @Override
    @Transactional
    public void removeAssociation(Long pillarId, Long indicatorId) {
        repository.deleteByPillarAndIndicator(pillarId, indicatorId);
    }
}