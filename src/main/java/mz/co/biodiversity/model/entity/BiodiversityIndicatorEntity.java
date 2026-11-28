package mz.co.biodiversity.model.entity;

import java.io.Serializable;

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
@Table(name = "biodiversity_indicator")
@NamedQueries(
{ @NamedQuery(name = "BiodiversityIndicatorEntity.findAll", query = "SELECT b FROM BiodiversityIndicatorEntity b ORDER BY b.description"),
		@NamedQuery(name = "BiodiversityIndicatorEntity.findAllActive", query = "SELECT b FROM BiodiversityIndicatorEntity b WHERE b.active = true ORDER BY b.description"),
		@NamedQuery(name = "BiodiversityIndicatorEntity.findById", query = "SELECT b FROM BiodiversityIndicatorEntity b WHERE b.id = :id") })
public class BiodiversityIndicatorEntity implements Serializable
{

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "description", nullable = false, length = 500)
	private String description;

	@Column(name = "dimension", length = 100)
	private String dimension;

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

	public String getDimension()
	{
		return dimension;
	}

	public void setDimension(String dimension)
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