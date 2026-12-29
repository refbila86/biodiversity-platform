package mz.co.biodiversity.model.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.OffsetDateTime;

@NamedQueries({
    @NamedQuery(name = "AuditHistoryEntity.findAll", query = "SELECT e FROM AuditHistoryEntity e ORDER BY e.operationAt DESC, e.id DESC"),
    @NamedQuery(name = "AuditHistoryEntity.findById", query = "SELECT e FROM AuditHistoryEntity e WHERE e.id = :id"),
    @NamedQuery(name = "AuditHistoryEntity.countAll", query = "SELECT COUNT(e) FROM AuditHistoryEntity e"),
    @NamedQuery(name = "AuditHistoryEntity.findByUserId", query = "SELECT e FROM AuditHistoryEntity e WHERE e.userId = :userId ORDER BY e.operationAt DESC, e.id DESC")
})
@Entity
@Table(name = "AUDIT_HISTORY")
public class AuditHistoryEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "USER_ID", nullable = true)
    private Long userId;

    @Column(name = "ENTITY_NAME", nullable = true, length = 120)
    private String entityName;

    @Column(name = "RECORD_ID", nullable = true, length = 120)
    private String recordId;

    @Column(name = "OPERATION", nullable = true, length = 30)
    private String operation;

    @Column(name = "PREVIOUS_VALUE", nullable = true, columnDefinition = "TEXT")
    private String previousValue;

    @Column(name = "NEW_VALUE", nullable = true, columnDefinition = "TEXT")
    private String newValue;

    @Column(name = "COMMENT", nullable = true, columnDefinition = "TEXT")
    private String comment;

    @Column(name = "OPERATION_AT", nullable = true)
    private OffsetDateTime operationAt;

    @PrePersist
    protected void onCreate() {
        if (operationAt == null) {
            operationAt = OffsetDateTime.now();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getEntityName() { return entityName; }
    public void setEntityName(String entityName) { this.entityName = entityName; }

    public String getRecordId() { return recordId; }
    public void setRecordId(String recordId) { this.recordId = recordId; }

    public String getOperation() { return operation; }
    public void setOperation(String operation) { this.operation = operation; }

    public String getPreviousValue() { return previousValue; }
    public void setPreviousValue(String previousValue) { this.previousValue = previousValue; }

    public String getNewValue() { return newValue; }
    public void setNewValue(String newValue) { this.newValue = newValue; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public OffsetDateTime getOperationAt() { return operationAt; }
    public void setOperationAt(OffsetDateTime operationAt) { this.operationAt = operationAt; }

    // Legacy-style getters/setters kept for backward compatibility with existing code.
    public Long getUser_id() { return userId; }
    public void setUser_id(Long user_id) { this.userId = user_id; }
    public String getEntity_name() { return entityName; }
    public void setEntity_name(String entity_name) { this.entityName = entity_name; }
    public String getRecord_id() { return recordId; }
    public void setRecord_id(String record_id) { this.recordId = record_id; }
    public String getPrevious_value() { return previousValue; }
    public void setPrevious_value(String previous_value) { this.previousValue = previous_value; }
    public String getNew_value() { return newValue; }
    public void setNew_value(String new_value) { this.newValue = new_value; }
    public java.time.OffsetDateTime getOperation_at() { return operationAt; }
    public void setOperation_at(java.time.OffsetDateTime operation_at) { this.operationAt = operation_at; }
}
