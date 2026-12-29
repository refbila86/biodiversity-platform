package mz.co.biodiversity.repository.impl;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Repository;

import mz.co.biodiversity.model.entity.AuditHistoryEntity;
import mz.co.biodiversity.repository.AuditHistoryRepositoryCustom;

@Repository
public class AuditHistoryRepositoryImpl implements AuditHistoryRepositoryCustom {
    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<AuditHistoryEntity> findAllOrdered() {
        return entityManager.createNamedQuery("AuditHistoryEntity.findAll", AuditHistoryEntity.class)
                .getResultList();
    }

    @Override
    public long countAll() {
        return entityManager.createNamedQuery("AuditHistoryEntity.countAll", Long.class).getSingleResult();
    }

    @Override
    public List<AuditHistoryEntity> findByUserId(Long userId) {
        return entityManager.createNamedQuery("AuditHistoryEntity.findByUserId", AuditHistoryEntity.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    @Override
    public List<AuditHistoryEntity> search(String entityName, String operation, Long userId,
            OffsetDateTime from, OffsetDateTime to, String text) {
        StringBuilder jpql = new StringBuilder("SELECT e FROM AuditHistoryEntity e WHERE 1=1");
        List<String> params = new ArrayList<>();
        if (entityName != null && !entityName.isBlank()) {
            jpql.append(" AND LOWER(e.entityName) = LOWER(:entityName)");
        }
        if (operation != null && !operation.isBlank()) {
            jpql.append(" AND LOWER(e.operation) = LOWER(:operation)");
        }
        if (userId != null) {
            jpql.append(" AND e.userId = :userId");
        }
        if (from != null) {
            jpql.append(" AND e.operationAt >= :fromDate");
        }
        if (to != null) {
            jpql.append(" AND e.operationAt <= :toDate");
        }
        if (text != null && !text.isBlank()) {
            jpql.append(" AND (LOWER(COALESCE(e.entityName,'')) LIKE :txt")
                .append(" OR LOWER(COALESCE(e.recordId,'')) LIKE :txt")
                .append(" OR LOWER(COALESCE(e.operation,'')) LIKE :txt")
                .append(" OR LOWER(COALESCE(e.comment,'')) LIKE :txt")
                .append(" OR LOWER(COALESCE(e.previousValue,'')) LIKE :txt")
                .append(" OR LOWER(COALESCE(e.newValue,'')) LIKE :txt)");
        }
        jpql.append(" ORDER BY e.operationAt DESC, e.id DESC");

        TypedQuery<AuditHistoryEntity> q = entityManager.createQuery(jpql.toString(), AuditHistoryEntity.class);
        if (entityName != null && !entityName.isBlank()) q.setParameter("entityName", entityName.trim());
        if (operation != null && !operation.isBlank()) q.setParameter("operation", operation.trim());
        if (userId != null) q.setParameter("userId", userId);
        if (from != null) q.setParameter("fromDate", from);
        if (to != null) q.setParameter("toDate", to);
        if (text != null && !text.isBlank()) q.setParameter("txt", "%" + text.trim().toLowerCase() + "%");
        return q.getResultList();
    }
}
