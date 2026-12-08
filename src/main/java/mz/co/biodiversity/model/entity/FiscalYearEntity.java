package mz.co.biodiversity.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import java.io.Serializable;

@Entity
@Table(name = "fiscal_years")
@NamedQueries(
{ @NamedQuery(name = "FiscalYearEntity.findAll", query = "SELECT f FROM FiscalYearEntity f ORDER BY f.year DESC"),
		@NamedQuery(name = "FiscalYearEntity.findAllOrdered", query = "SELECT f FROM FiscalYearEntity f ORDER BY f.year DESC"),
		@NamedQuery(name = "FiscalYearEntity.countAll", query = "SELECT COUNT(f) FROM FiscalYearEntity f"),
		@NamedQuery(name = "FiscalYearEntity.findByYear", query = "SELECT f FROM FiscalYearEntity f WHERE f.year = :year"),
		@NamedQuery(name = "FiscalYearEntity.findByActive", query = "SELECT f FROM FiscalYearEntity f WHERE f.active = :active ORDER BY f.year DESC") })
public class FiscalYearEntity implements Serializable
{

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;

	@Column(name = "year", nullable = false, unique = true)
	private Integer year;

	@Column(name = "description", length = 255)
	private String description;

	@Column(name = "active", nullable = false)
	private Boolean active = Boolean.TRUE;

	public Long getId()
	{
		return id;
	}

	public void setId(Long id)
	{
		this.id = id;
	}

	public Integer getYear()
	{
		return year;
	}

	public void setYear(Integer year)
	{
		this.year = year;
	}

	public String getDescription()
	{
		return description;
	}

	public void setDescription(String description)
	{
		this.description = description;
	}

	public Boolean getActive()
	{
		return active;
	}

	public void setActive(Boolean active)
	{
		this.active = active;
	}

	@Override
	public boolean equals(Object o)
	{
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		FiscalYearEntity that = (FiscalYearEntity) o;
		return getId() != null && getId().equals(that.getId());
	}

	@Override
	public int hashCode()
	{
		return getId() == null ? 0 : getId().hashCode();
	}
}