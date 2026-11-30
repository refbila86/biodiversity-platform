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
@Table(name = "SUBPROGRAM_SPECIFIC_OBJECTIVES")
@NamedQueries(
{ @NamedQuery(name = "SubprogramSpecificObjectiveEntity.findAll", query = "SELECT o FROM SubprogramSpecificObjectiveEntity o ORDER BY o.subprogram.code, o.description"),
		@NamedQuery(name = "SubprogramSpecificObjectiveEntity.findById", query = "SELECT o FROM SubprogramSpecificObjectiveEntity o WHERE o.id = :id"),
		@NamedQuery(name = "SubprogramSpecificObjectiveEntity.findBySubprogram", query = "SELECT o FROM SubprogramSpecificObjectiveEntity o WHERE o.subprogram.id = :subprogramId ORDER BY o.description"),
		@NamedQuery(name = "SubprogramSpecificObjectiveEntity.findOnlyActive", query = "SELECT o FROM SubprogramSpecificObjectiveEntity o WHERE o.active = true ORDER BY o.description") })
public class SubprogramSpecificObjectiveEntity implements Serializable
{

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "subprogram_id", nullable = false)
	private SubprogramEntity subprogram;

	@Column(name = "description", nullable = false, length = 1000)
	private String description;

	@Column(name = "year")
	private Integer year;

	@Column(name = "status", length = 20)
	private String status = "ACTIVE";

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

	public String getDescription()
	{
		return description;
	}

	public void setDescription(String description)
	{
		this.description = description;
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

	public Boolean getActive()
	{
		return active;
	}

	public void setActive(Boolean active)
	{
		this.active = active;
	}
}