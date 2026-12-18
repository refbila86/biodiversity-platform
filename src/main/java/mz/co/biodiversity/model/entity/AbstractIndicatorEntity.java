package mz.co.biodiversity.model.entity;

import java.io.Serializable;
import java.time.OffsetDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;

@MappedSuperclass
public abstract class AbstractIndicatorEntity implements Serializable
{
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;

	@Column(name = "code", nullable = false, unique = true, length = 50)
	private String code;

	@Column(name = "name", nullable = false, length = 255)
	private String name;

	@Column(name = "description", length = 500)
	private String description;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "measure_unit_id")
	private MeasureUnitEntity measureUnit;

	// NOVO: instituição dona do indicador
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "institution_id")
	private InstitutionEntity institution_id;

	@Column(name = "active", nullable = false)
	private Boolean active = true;

	@Column(name = "status", length = 20)
	private String status = "ACTIVE";

	@Column(name = "year")
	private Integer year;

	@Column(name = "created_at")
	private OffsetDateTime createdAt;

	@PrePersist
	protected void onCreate()
	{
		if (createdAt == null)
			createdAt = OffsetDateTime.now();
		if (active == null)
			active = true;
		if (status == null || status.trim().isEmpty())
			status = "ACTIVE";
		if (code == null || code.trim().isEmpty())
			code = getCodePrefix() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
		if (name == null || name.trim().isEmpty())
			name = (description != null && !description.trim().isEmpty()) ? description.trim() : code;
	}

	protected abstract String getCodePrefix();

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

	public String getName()
	{
		return name;
	}

	public void setName(String name)
	{
		this.name = name;
	}

	public String getDescription()
	{
		return description;
	}

	public void setDescription(String description)
	{
		this.description = description;
	}

	public MeasureUnitEntity getMeasureUnit()
	{
		return measureUnit;
	}

	public void setMeasureUnit(MeasureUnitEntity measureUnit)
	{
		this.measureUnit = measureUnit;
	}

	public InstitutionEntity getInstitution_id()
	{
		return institution_id;
	}

	public void setInstitution_id(InstitutionEntity institution_id)
	{
		this.institution_id = institution_id;
	}

	public Boolean getActive()
	{
		return active;
	}

	public void setActive(Boolean active)
	{
		this.active = active;
	}

	public String getStatus()
	{
		return status;
	}

	public void setStatus(String status)
	{
		this.status = status;
	}

	public Integer getYear()
	{
		return year;
	}

	public void setYear(Integer year)
	{
		this.year = year;
	}

	public OffsetDateTime getCreatedAt()
	{
		return createdAt;
	}

	public void setCreatedAt(OffsetDateTime createdAt)
	{
		this.createdAt = createdAt;
	}
}