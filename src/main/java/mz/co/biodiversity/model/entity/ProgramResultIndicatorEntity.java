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
@Table(name = "program_result_indicator")
@NamedQueries(
{ @NamedQuery(name = "ProgramResultIndicatorEntity.findAll", query = "SELECT e FROM ProgramResultIndicatorEntity e ORDER BY e.id DESC"),
		@NamedQuery(name = "ProgramResultIndicatorEntity.findByProgramId", query = "SELECT e FROM ProgramResultIndicatorEntity e WHERE e.program.id = :programId ORDER BY e.id DESC"),
		@NamedQuery(name = "ProgramResultIndicatorEntity.findByResultIndicatorId", query = "SELECT e FROM ProgramResultIndicatorEntity e WHERE e.resultIndicator.id = :resultIndicatorId ORDER BY e.id DESC"),
		@NamedQuery(name = "ProgramResultIndicatorEntity.findByProgramAndResultIndicator", query = "SELECT e FROM ProgramResultIndicatorEntity e WHERE e.program.id = :resultIndicatorId AND e.resultIndicator.id = :resultIndicatorId") })
public class ProgramResultIndicatorEntity implements Serializable
{
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "program_id", nullable = false)
	private ProgramEntity program;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "result_indicator_id", nullable = false)
	private ResultIndicatorEntity resultIndicator;

	@Column(name = "year")
	private Integer year;

	@Column(name = "status", length = 20)
	private String status;

	@Column(name = "created_at")
	private OffsetDateTime createdAt;

	@Column(name = "updated_at")
	private OffsetDateTime updatedAt;

	public Long getId()
	{
		return id;
	}

	public void setId(Long id)
	{
		this.id = id;
	}

	public ProgramEntity getProgram()
	{
		return program;
	}

	public void setProgram(ProgramEntity program)
	{
		this.program = program;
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

	public OffsetDateTime getUpdatedAt()
	{
		return updatedAt;
	}

	public void setUpdatedAt(OffsetDateTime updatedAt)
	{
		this.updatedAt = updatedAt;
	}

	public ResultIndicatorEntity getResultIndicator()
	{
		return resultIndicator;
	}

	public void setResultIndicator(ResultIndicatorEntity resultIndicator)
	{
		this.resultIndicator = resultIndicator;
	}
}