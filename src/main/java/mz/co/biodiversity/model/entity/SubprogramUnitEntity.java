package mz.co.biodiversity.model.entity;

import java.io.Serializable;
import java.time.OffsetDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;

@Entity
@Table(name = "subprogram_units")
@NamedQueries(
{ @NamedQuery(name = "SubprogramUnit.findAll", query = "SELECT u FROM SubprogramUnitEntity u"),
		@NamedQuery(name = "SubprogramUnit.findBySubprogramId", query = "SELECT u FROM SubprogramUnitEntity u WHERE u.subprogram.id = :subprogramId"),
		@NamedQuery(name = "SubprogramUnit.findBySubprogramIdAndInstitutionId", query = "SELECT u FROM SubprogramUnitEntity u WHERE u.subprogram.id = :subprogramId AND u.institution.id = :institutionId") })
public class SubprogramUnitEntity implements Serializable
{
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "subprogram_id", nullable = false)
	private SubprogramEntity subprogram;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "institution_id", nullable = false)
	private InstitutionEntity institution;

	@Column(name = "year")
	private Integer year;

	@Column(name = "status", length = 20)
	private String status;

	@Column(name = "created_at")
	private OffsetDateTime createdAt;

	@Column(name = "CREATED_BY_ID", nullable = false)
	private Long createdById;
	
	public Long getId()
	{
		return id;
	}

	public void setId(Long id)
	{
		this.id = id;
	}

	public SubprogramEntity getSubprogram()
	{
		return subprogram;
	}

	public void setSubprogram(SubprogramEntity subprogram)
	{
		this.subprogram = subprogram;
	}

	public InstitutionEntity getInstitution()
	{
		return institution;
	}

	public void setInstitution(InstitutionEntity institution)
	{
		this.institution = institution;
	}

	public Integer getYear()
	{
		return year;
	}

	public void setYear(Integer year)
	{
		this.year = year;
	}

	public String getStatus()
	{
		return status;
	}

	public void setStatus(String status)
	{
		this.status = status;
	}

	public OffsetDateTime getCreatedAt()
	{
		return createdAt;
	}

	public void setCreatedAt(OffsetDateTime createdAt)
	{
		this.createdAt = createdAt;
	}

	public Long getCreatedById()
	{
		return createdById;
	}

	public void setCreatedById(Long createdById)
	{
		this.createdById = createdById;
	}
}