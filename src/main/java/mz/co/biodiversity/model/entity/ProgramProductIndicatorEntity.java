package mz.co.biodiversity.model.entity;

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
import java.io.Serializable;
import java.time.OffsetDateTime;

@Entity
@Table(name = "program_product_indicator")
@NamedQueries({
	@NamedQuery(name = "ProgramProductIndicatorEntity.findAll",
		query = "SELECT e FROM ProgramProductIndicatorEntity e ORDER BY e.id DESC"),
	@NamedQuery(name = "ProgramProductIndicatorEntity.findByProgramId",
		query = "SELECT e FROM ProgramProductIndicatorEntity e WHERE e.program.id = :programId ORDER BY e.id DESC"),
	@NamedQuery(name = "ProgramProductIndicatorEntity.findByProductIndicatorId",
		query = "SELECT e FROM ProgramProductIndicatorEntity e WHERE e.productIndicator.id = :productIndicatorId ORDER BY e.id DESC"),
	@NamedQuery(name = "ProgramProductIndicatorEntity.findByProgramAndProductIndicator",
		query = "SELECT e FROM ProgramProductIndicatorEntity e WHERE e.program.id = :programId AND e.productIndicator.id = :productIndicatorId")
})
public class ProgramProductIndicatorEntity implements Serializable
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
	@JoinColumn(name = "product_indicator_id", nullable = false)
	private ProductIndicatorEntity productIndicator;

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

	public ProductIndicatorEntity getProductIndicator()
	{
		return productIndicator;
	}

	public void setProductIndicator(ProductIndicatorEntity productIndicator)
	{
		this.productIndicator = productIndicator;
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
}