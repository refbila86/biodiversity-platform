package mz.co.biodiversity.model.entity;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "impact_indicator")
@NamedQueries(
{ @NamedQuery(name = "ImpactIndicator.findAll", query = "SELECT i FROM ImpactIndicatorEntity i LEFT JOIN FETCH i.measureUnit ORDER BY i.id DESC"),
		@NamedQuery(name = "ImpactIndicator.findById", query = "SELECT i FROM ImpactIndicatorEntity i LEFT JOIN FETCH i.measureUnit WHERE i.id = :id"),
		@NamedQuery(name = "ImpactIndicator.countAll", query = "SELECT COUNT(i) FROM ImpactIndicatorEntity i"),
		@NamedQuery(name = "ImpactIndicator.findByName", query = "SELECT i FROM ImpactIndicatorEntity i LEFT JOIN FETCH i.measureUnit WHERE LOWER(i.name) LIKE LOWER(CONCAT('%', :name, '%')) ORDER BY i.id DESC"),
		@NamedQuery(name = "ImpactIndicator.findByActive", query = "SELECT i FROM ImpactIndicatorEntity i LEFT JOIN FETCH i.measureUnit WHERE i.active = :active ORDER BY i.id DESC"),
		@NamedQuery(name = "ImpactIndicator.findByYear", query = "SELECT i FROM ImpactIndicatorEntity i LEFT JOIN FETCH i.measureUnit WHERE i.year = :year ORDER BY i.id DESC"),
		@NamedQuery(name = "ImpactIndicator.findByMeasureUnit", query = "SELECT i FROM ImpactIndicatorEntity i LEFT JOIN FETCH i.measureUnit WHERE i.measureUnit.id = :measureUnitId ORDER BY i.id DESC") })
public class ImpactIndicatorEntity implements Serializable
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

	public ImpactIndicatorEntity()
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
		if (!(o instanceof ImpactIndicatorEntity))
			return false;
		ImpactIndicatorEntity that = (ImpactIndicatorEntity) o;
		return id != null && id.equals(that.id);
	}

	@Override
	public int hashCode()
	{
		return id != null ? id.hashCode() : 0;
	}
}