package mz.co.biodiversity.repository.impl;

import java.util.List;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import mz.co.biodiversity.model.entity.SubprogramEntity;
import mz.co.biodiversity.repository.ISubprogramRepository;

@Repository
public class SubprogramRepositoryImpl implements ISubprogramRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public SubprogramEntity findById(Long id) {
        return entityManager.createNamedQuery("SubprogramEntity.findById", SubprogramEntity.class)
                .setParameter("id", id)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<SubprogramEntity> findAll(Integer year) {
        return entityManager.createNamedQuery("SubprogramEntity.findAll", SubprogramEntity.class)
        		.setParameter("year", year)
        		.getResultList();
    }

    @Override
    public List<SubprogramEntity> findAllActive(Integer year) {
        return entityManager.createNamedQuery("SubprogramEntity.findAllActive", SubprogramEntity.class)
        		.setParameter("year", year)
                .getResultList();
    }

    @Override
    public List<SubprogramEntity> findByProgram(Long programId) {
        return entityManager.createNamedQuery("SubprogramEntity.findByProgram", SubprogramEntity.class)
                .setParameter("programId", programId)
                .getResultList();
    }

    @Override
    public SubprogramEntity save(SubprogramEntity subprogram) {
        if (subprogram.getId() == null) {
            entityManager.persist(subprogram);
            return subprogram;
        }
        return entityManager.merge(subprogram);
    }

    @Override
    public void delete(Long id) {
        SubprogramEntity entity = findById(id);
        if (entity != null) {
            entityManager.remove(entity);
        }
    }
}