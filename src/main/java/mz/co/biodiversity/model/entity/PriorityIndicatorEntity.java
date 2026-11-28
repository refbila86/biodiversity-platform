package mz.co.biodiversity.model.entity;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import mz.co.biodiversity.model.enums.DimensionEnum;

@Entity
@Table(name = "priority_indicators")
@NamedQueries(
{ @NamedQuery(name = "PriorityIndicatorEntity.findAll", query = "SELECT p FROM PriorityIndicatorEntity p ORDER BY p.description"),
		@NamedQuery(name = "PriorityIndicatorEntity.findAllActive", query = "SELECT p FROM PriorityIndicatorEntity p WHERE p.active = true ORDER BY p.description"),
		@NamedQuery(name = "PriorityIndicatorEntity.findById", query = "SELECT p FROM PriorityIndicatorEntity p WHERE p.id = :id") })
public class PriorityIndicatorEntity implements Serializable
{

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "description", nullable = false, length = 500)
	private String description;

	@Enumerated(EnumType.STRING)
	@Column(name = "dimension", length = 50)
	private DimensionEnum dimension;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "measure_unit_id")
	private MeasureUnitEntity measureUnit;

	@Column(name = "active")
	private Boolean active = true;

	@Column(name = "year")
	private Integer year;

	public Long getId()
	{
		return id;
	}

	public void setId(Long id)
	{
		this.id = id;
	}

	public String getDescription()
	{
		return description;
	}

	public void setDescription(String description)
	{
		this.description = description;
	}

	public DimensionEnum getDimension()
	{
		return dimension;
	}

	public void setDimension(DimensionEnum dimension)
	{
		this.dimension = dimension;
	}

	public MeasureUnitEntity getMeasureUnit()
	{
		return measureUnit;
	}

	public void setMeasureUnit(MeasureUnitEntity measureUnit)
	{
		this.measureUnit = measureUnit;
	}

	public Integer getYear()
	{
		return year;
	}

	public void setYear(Integer year)
	{
		this.year = year;
	}

	public Boolean getActive()
	{
		return active;
	}

	public void setActive(Boolean active)
	{
		this.active = active;
	}
}