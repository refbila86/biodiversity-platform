package mz.co.biodiversity.repository;

import java.time.OffsetDateTime;
import java.util.List;
import mz.co.biodiversity.model.entity.AuditHistoryEntity;

public interface AuditHistoryRepositoryCustom {
    List<AuditHistoryEntity> findAllOrdered();
    long countAll();
    List<AuditHistoryEntity> findByUserId(Long userId);
    List<AuditHistoryEntity> search(String entityName, String operation, Long userId,
            OffsetDateTime from, OffsetDateTime to, String text);
}
