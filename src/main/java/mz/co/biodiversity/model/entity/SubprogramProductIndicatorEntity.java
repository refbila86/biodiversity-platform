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
@Table(name = "SUBPROGRAM_PRODUCT_INDICATOR")
@NamedQueries(
{ @NamedQuery(name = "SubprogramProductIndicatorEntity.findAll", query = "SELECT s FROM SubprogramProductIndicatorEntity s ORDER BY s.subprogram.code, s.productIndicator.description"),
		@NamedQuery(name = "SubprogramProductIndicatorEntity.findById", query = "SELECT s FROM SubprogramProductIndicatorEntity s WHERE s.id = :id"),
		@NamedQuery(name = "SubprogramProductIndicatorEntity.findBySubprogram", query = "SELECT s FROM SubprogramProductIndicatorEntity s WHERE s.subprogram.id = :subprogramId ORDER BY s.productIndicator.description"),
		@NamedQuery(name = "SubprogramProductIndicatorEntity.findBySubprogramAndIndicator", query = "SELECT s FROM SubprogramProductIndicatorEntity s WHERE s.subprogram.id = :subprogramId AND s.productIndicator.id = :productIndicatorId"),

		@NamedQuery(name = "ProductIndicatorEntity.findOnlyActive", query = "SELECT p FROM ProductIndicatorEntity p WHERE p.active = true ORDER BY p.description"),
		@NamedQuery(name = "SubprogramProductIndicatorEntity.findOnlyActive", query = "SELECT s FROM SubprogramProductIndicatorEntity s WHERE s.active = true ORDER BY s.subprogram.code, s.productIndicator.description") })
public class SubprogramProductIndicatorEntity implements Serializable
{

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "subprogram_id", nullable = false)
	private SubprogramEntity subprogram;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "product_indicator_id", nullable = false)
	private ProductIndicatorEntity productIndicator;

	@Column(name = "year")
	private Integer year;

	@Column(name = "status", length = 20)
	private String status;

	@Column(name = "created_at")
	private OffsetDateTime createdAt;

	@Column(name = "active")
	private Boolean active = true;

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

	public Boolean getActive()
	{
		return active;
	}

	public void setActive(Boolean active)
	{
		this.active = active;
	}

	@Column(name = "updated_at")
	private OffsetDateTime updatedAt;

}