package mz.co.biodiversity.model.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;

@Entity
@Table(name = "main_unit", uniqueConstraints =
{ @UniqueConstraint(name = "uk_main_unit_code", columnNames = "code") })
@NamedQueries(
{ @NamedQuery(name = "MainUnitEntity.findAllActive", query = "SELECT m FROM MainUnitEntity m JOIN FETCH m.sector WHERE m.deletedAt IS NULL AND m.active = true ORDER BY m.description ASC"),
		@NamedQuery(name = "MainUnitEntity.findAllIncludingDeleted", query = "SELECT m FROM MainUnitEntity m JOIN FETCH m.sector ORDER BY m.id ASC"),
		@NamedQuery(name = "MainUnitEntity.findByCode", query = "SELECT m FROM MainUnitEntity m JOIN FETCH m.sector WHERE m.code = :code AND m.deletedAt IS NULL"),
		@NamedQuery(name = "MainUnitEntity.findBySector", query = "SELECT m FROM MainUnitEntity m JOIN FETCH m.sector WHERE m.sector.id = :sectorId AND m.deletedAt IS NULL ORDER BY m.description ASC"),
		@NamedQuery(name = "MainUnitEntity.findByStatus", query = "SELECT m FROM MainUnitEntity m JOIN FETCH m.sector WHERE m.status = :status AND m.deletedAt IS NULL ORDER BY m.description ASC"),
		@NamedQuery(name = "MainUnitEntity.search", query = "SELECT m FROM MainUnitEntity m JOIN FETCH m.sector WHERE m.deletedAt IS NULL AND "
				+ "(LOWER(m.code) LIKE LOWER(CONCAT('%', :term, '%')) OR "
				+ " LOWER(m.description) LIKE LOWER(CONCAT('%', :term, '%'))) ORDER BY m.description ASC"),
		@NamedQuery(name = "MainUnitEntity.countActive", query = "SELECT COUNT(m) FROM MainUnitEntity m WHERE m.active = true AND m.deletedAt IS NULL"),
		@NamedQuery(name = "MainUnitEntity.existsByCode", query = "SELECT COUNT(m) > 0 FROM MainUnitEntity m WHERE m.code = :code AND m.deletedAt IS NULL AND (:id IS NULL OR m.id <> :id)") })

public class MainUnitEntity implements Serializable
{

	private static final long serialVersionUID = 1L;

	public enum Status
	{
		DRAFT, // Rascunho - criada, ainda nao aprovada
		ACTIVE, // Activa - em uso
		INACTIVE, // Inactiva - suspensa temporariamente
		ARCHIVED, // Arquivada - historico
		DELETED // Eliminada (soft delete)
	}

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false, updatable = false)
	private Long id;

	@Column(name = "code", nullable = false, unique = true, length = 20)
	private String code; // ex: MU-001, DNB-01

	@Column(name = "description", nullable = false, length = 255)
	private String description; // ex: Direccao Nacional de Biodiversidade

	// ---- FK sector_id ----
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "sector_id", nullable = false, foreignKey = @ForeignKey(name = "fk_main_unit_sector"))
	private SectorEntity sector;

	// ---- Lifecycle / Auditoria ----
	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false, length = 20)
	private Status status = Status.DRAFT;

	@Column(name = "is_active", nullable = false)
	private Boolean active = true;

	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at")
	private LocalDateTime updatedAt;

	@Column(name = "created_by", length = 100)
	private String createdBy;

	@Column(name = "updated_by", length = 100)
	private String updatedBy;

	@Column(name = "deleted_at")
	private LocalDateTime deletedAt;

	@Column(name = "deleted_by", length = 100)
	private String deletedBy;

	@Column(name = "deletion_reason", length = 255)
	private String deletionReason;

	@Column(name = "remarks", length = 500)
	private String remarks;

	@Version
	@Column(name = "version", nullable = false)
	private Long version = 0L;

	// ---- Callbacks ----
	@PrePersist
	protected void onCreate()
	{
		createdAt = LocalDateTime.now();
		updatedAt = createdAt;
		if (status == null)
			status = Status.DRAFT;
		if (active == null)
			active = true;
	}

	@PreUpdate
	protected void onUpdate()
	{
		updatedAt = LocalDateTime.now();
	}

	// Getters / Setters
	public Long getId()
	{
		return id;
	}

	public void setId(Long id)
	{
		this.id = id;
	}

	public String getCode()
	{
		return code;
	}

	public void setCode(String code)
	{
		this.code = code;
	}

	public String getDescription()
	{
		return description;
	}

	public void setDescription(String description)
	{
		this.description = description;
	}

	public SectorEntity getSector()
	{
		return sector;
	}

	public void setSector(SectorEntity sector)
	{
		this.sector = sector;
	}

	public Long getSectorId()
	{
		return sector != null ? sector.getId() : null;
	}

	// Helpers seguros para usar no XHTML - ja vem carregado pelo JOIN FETCH
	public String getSectorCode()
	{
		return sector != null ? sector.getCode() : "";
	}

	public String getSectorDescription()
	{
		return sector != null ? sector.getDescription() : "";
	}

	public Status getStatus()
	{
		return status;
	}

	public void setStatus(Status status)
	{
		this.status = status;
	}

	public Boolean getActive()
	{
		return active;
	}

	public void setActive(Boolean active)
	{
		this.active = active;
	}

	public LocalDateTime getCreatedAt()
	{
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt)
	{
		this.createdAt = createdAt;
	}

	public LocalDateTime getUpdatedAt()
	{
		return updatedAt;
	}

	public void setUpdatedAt(LocalDateTime updatedAt)
	{
		this.updatedAt = updatedAt;
	}

	public String getCreatedBy()
	{
		return createdBy;
	}

	public void setCreatedBy(String createdBy)
	{
		this.createdBy = createdBy;
	}

	public String getUpdatedBy()
	{
		return updatedBy;
	}

	public void setUpdatedBy(String updatedBy)
	{
		this.updatedBy = updatedBy;
	}

	public LocalDateTime getDeletedAt()
	{
		return deletedAt;
	}

	public void setDeletedAt(LocalDateTime deletedAt)
	{
		this.deletedAt = deletedAt;
	}

	public String getDeletedBy()
	{
		return deletedBy;
	}

	public void setDeletedBy(String deletedBy)
	{
		this.deletedBy = deletedBy;
	}

	public String getDeletionReason()
	{
		return deletionReason;
	}

	public void setDeletionReason(String deletionReason)
	{
		this.deletionReason = deletionReason;
	}

	public String getRemarks()
	{
		return remarks;
	}

	public void setRemarks(String remarks)
	{
		this.remarks = remarks;
	}

	public Long getVersion()
	{
		return version;
	}

	public void setVersion(Long version)
	{
		this.version = version;
	}

	@Override
	public boolean equals(Object o)
	{
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		MainUnitEntity that = (MainUnitEntity) o;
		return id != null && id.equals(that.id);
	}

	@Override
	public int hashCode()
	{
		return id != null ? id.hashCode() : 0;
	}
}