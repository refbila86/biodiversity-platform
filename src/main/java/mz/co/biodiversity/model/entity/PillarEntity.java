package mz.co.biodiversity.model.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.OffsetDateTime;

@NamedQueries(
{ @NamedQuery(name = "PillarEntity.findAll", query = "SELECT e FROM PillarEntity e ORDER BY e.id DESC"),
		@NamedQuery(name = "PillarEntity.findById", query = "SELECT e FROM PillarEntity e WHERE e.id = :id"),
		@NamedQuery(name = "PillarEntity.findByCode", query = "SELECT e FROM PillarEntity e WHERE e.code = :code ORDER BY e.id DESC"),
		@NamedQuery(name = "PillarEntity.findByStatus", query = "SELECT e FROM PillarEntity e WHERE e.status = :status ORDER BY e.id DESC"),
		@NamedQuery(name = "PillarEntity.findByDescription", query = "SELECT e FROM PillarEntity e WHERE LOWER(e.description) LIKE LOWER(CONCAT('%', :description, '%')) ORDER BY e.id DESC") })
@Entity
@Table(name = "PILLAR")
public class PillarEntity implements Serializable
{
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ID")
	private Long id;

	@Column(name = "CODE", nullable = false, unique = true, length = 50)
	private String code;

	@Column(name = "DESCRIPTION", nullable = false, length = 255)
	private String description;

	@Column(name = "STATUS", nullable = true, length = 20)
	private String status;

	@Column(name = "CREATED_BY", nullable = true)
	private Long createdBy;

	@Column(name = "CREATED_AT", nullable = true)
	private OffsetDateTime createdAt;

	@Column(name = "UPDATED_BY", nullable = true)
	private Long updatedBy;

	@Column(name = "general_objective", nullable = true, length = 1000)
	private String generalObjective;

	@Column(name = "UPDATED_AT", nullable = true)
	private OffsetDateTime updatedAt;
	
	@Column(name = "year", nullable = false)
	private Integer year;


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

	public String getStatus()
	{
		return status;
	}

	public void setStatus(String status)
	{
		this.status = status;
	}

	public Long getCreatedBy()
	{
		return createdBy;
	}

	public void setCreatedBy(Long createdBy)
	{
		this.createdBy = createdBy;
	}

	public OffsetDateTime getCreatedAt()
	{
		return createdAt;
	}

	public void setCreatedAt(OffsetDateTime createdAt)
	{
		this.createdAt = createdAt;
	}

	public Long getUpdatedBy()
	{
		return updatedBy;
	}

	public void setUpdatedBy(Long updatedBy)
	{
		this.updatedBy = updatedBy;
	}

	public OffsetDateTime getUpdatedAt()
	{
		return updatedAt;
	}

	public void setUpdatedAt(OffsetDateTime updatedAt)
	{
		this.updatedAt = updatedAt;
	}

	public String getGeneralObjective()
	{
		return generalObjective;
	}

	public void setGeneralObjective(String generalObjective)
	{
		this.generalObjective = generalObjective;
	}

	public Integer getYear()
	{
		return year;
	}

	public void setYear(Integer year)
	{
		this.year = year;
	}
}