package mz.co.biodiversity.model.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "measure_unit")
@NamedQueries(
{ @NamedQuery(name = "MeasureUnit.findAll", query = "SELECT m FROM MeasureUnitEntity m ORDER BY m.id DESC"),
		@NamedQuery(name = "MeasureUnit.findById", query = "SELECT m FROM MeasureUnitEntity m WHERE m.id = :id"),
		@NamedQuery(name = "MeasureUnit.countAll", query = "SELECT COUNT(m) FROM MeasureUnitEntity m"),
		@NamedQuery(name = "MeasureUnit.findByName", query = "SELECT m FROM MeasureUnitEntity m WHERE LOWER(m.name) LIKE LOWER(CONCAT('%', :name, '%')) ORDER BY m.id DESC"),
		@NamedQuery(name = "MeasureUnit.findBySymbol", query = "SELECT m FROM MeasureUnitEntity m WHERE m.symbol = :symbol ORDER BY m.id DESC"),
		@NamedQuery(name = "MeasureUnit.findByActive", query = "SELECT m FROM MeasureUnitEntity m WHERE m.active = :active ORDER BY m.id DESC"),
		@NamedQuery(name = "MeasureUnit.findByYear", query = "SELECT m FROM MeasureUnitEntity m WHERE m.year = :year ORDER BY m.id DESC") })
public class MeasureUnitEntity implements Serializable
{

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;

	@Column(name = "name", nullable = false, length = 255)
	private String name;

	@Column(name = "symbol", nullable = true, length = 20)
	private String symbol;

	@Column(name = "active", nullable = false)
	private Boolean active = true;

	@Column(name = "year", nullable = false)
	private Integer year;

	public MeasureUnitEntity()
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

	public String getSymbol()
	{
		return symbol;
	}

	public void setSymbol(String symbol)
	{
		this.symbol = symbol;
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
		if (!(o instanceof MeasureUnitEntity))
			return false;
		MeasureUnitEntity that = (MeasureUnitEntity) o;
		return getId() != null && getId().equals(that.getId());
	}

	@Override
	public int hashCode()
	{
		return getId() != null ? getId().hashCode() : 0;
	}

}