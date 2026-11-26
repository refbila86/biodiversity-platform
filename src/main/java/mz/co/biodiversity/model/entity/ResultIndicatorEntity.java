package mz.co.biodiversity.model.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "result_indicator")
@NamedQueries(
{ @NamedQuery(name = "ResultIndicator.findAll", query = "SELECT r FROM ResultIndicatorEntity r LEFT JOIN FETCH r.measureUnit ORDER BY r.id DESC"),
		@NamedQuery(name = "ResultIndicator.findById", query = "SELECT r FROM ResultIndicatorEntity r LEFT JOIN FETCH r.measureUnit WHERE r.id = :id"),
		@NamedQuery(name = "ResultIndicator.countAll", query = "SELECT COUNT(r) FROM ResultIndicatorEntity r"),
		@NamedQuery(name = "ResultIndicator.findByName", query = "SELECT r FROM ResultIndicatorEntity r LEFT JOIN FETCH r.measureUnit WHERE LOWER(r.name) LIKE LOWER(CONCAT('%', :name, '%')) ORDER BY r.id DESC"),
		@NamedQuery(name = "ResultIndicator.findByActive", query = "SELECT r FROM ResultIndicatorEntity r LEFT JOIN FETCH r.measureUnit WHERE r.active = :active ORDER BY r.id DESC"),
		@NamedQuery(name = "ResultIndicator.findByYear", query = "SELECT r FROM ResultIndicatorEntity r LEFT JOIN FETCH r.measureUnit WHERE r.year = :year ORDER BY r.id DESC"),
		@NamedQuery(name = "ResultIndicator.findByMeasureUnit", query = "SELECT r FROM ResultIndicatorEntity r LEFT JOIN FETCH r.measureUnit WHERE r.measureUnit.id = :measureUnitId ORDER BY r.id DESC") })
public class ResultIndicatorEntity implements Serializable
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

	public ResultIndicatorEntity()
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
		if (!(o instanceof ResultIndicatorEntity))
			return false;
		ResultIndicatorEntity that = (ResultIndicatorEntity) o;
		return id != null && id.equals(that.id);
	}

	@Override
	public int hashCode()
	{
		return id != null ? id.hashCode() : 0;
	}
}