package mz.co.biodiversity.service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import mz.co.biodiversity.model.entity.AuditHistoryEntity;

public interface IAuditHistoryService {
    List<AuditHistoryEntity> findAll();
    Optional<AuditHistoryEntity> findById(Long id);
    AuditHistoryEntity save(AuditHistoryEntity entity);
    void deleteById(Long id);

    List<AuditHistoryEntity> search(String entityName, String operation, Long userId,
            OffsetDateTime from, OffsetDateTime to, String text);

    AuditHistoryEntity record(Long userId, String entityName, String recordId, String operation,
            String previousValue, String newValue, String comment);
}
