package mz.co.biodiversity.model.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "product_indicator")
@NamedQueries(
{ @NamedQuery(name = "ProductIndicator.findAll", query = "SELECT p FROM ProductIndicatorEntity p LEFT JOIN FETCH p.measureUnit ORDER BY p.id DESC"),
		@NamedQuery(name = "ProductIndicator.findById", query = "SELECT p FROM ProductIndicatorEntity p LEFT JOIN FETCH p.measureUnit WHERE p.id = :id"),
		@NamedQuery(name = "ProductIndicator.countAll", query = "SELECT COUNT(p) FROM ProductIndicatorEntity p"),
		@NamedQuery(name = "ProductIndicator.findByName", query = "SELECT p FROM ProductIndicatorEntity p LEFT JOIN FETCH p.measureUnit WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%')) ORDER BY p.id DESC"),
		@NamedQuery(name = "ProductIndicator.findByActive", query = "SELECT p FROM ProductIndicatorEntity p LEFT JOIN FETCH p.measureUnit WHERE p.active = :active ORDER BY p.id DESC"),
		@NamedQuery(name = "ProductIndicator.findByYear", query = "SELECT p FROM ProductIndicatorEntity p LEFT JOIN FETCH p.measureUnit WHERE p.year = :year ORDER BY p.id DESC"),
		@NamedQuery(name = "ProductIndicator.findByMeasureUnit", query = "SELECT p FROM ProductIndicatorEntity p LEFT JOIN FETCH p.measureUnit WHERE p.measureUnit.id = :measureUnitId ORDER BY p.id DESC") })

public class ProductIndicatorEntity extends AbstractIndicatorEntity
{

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;

	@Column(name = "name", nullable = false, length = 255)
	private String name;

	@Column(name = "description", nullable = false, length = 1000)
	private String description;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "measure_unit_id", nullable = false)
	private MeasureUnitEntity measureUnit;

	@Column(name = "active", nullable = false)
	private Boolean active = true;

	@Column(name = "year", nullable = false)
	private Integer year;

	public ProductIndicatorEntity()
	{
	}

	public Long getId()
	{
		return id;
	}

	public void setId(Long id)
	{
		this.id = id;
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

	public Boolean getActive()
	{
		return active;
	}

	public void setActive(Boolean active)
	{
		this.active = active;
	}

	public Integer getYear()
	{
		return year;
	}

	public void setYear(Integer year)
	{
		this.year = year;
	}

	@Override
	public boolean equals(Object o)
	{
		if (this == o)
			return true;
		if (!(o instanceof ProductIndicatorEntity))
			return false;
		ProductIndicatorEntity that = (ProductIndicatorEntity) o;
		return Objects.equals(id, that.id);
	}

	@Override
	public int hashCode()
	{
		return Objects.hash(id);
	}
}