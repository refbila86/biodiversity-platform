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
import java.util.Objects;

@Entity
@Table(name = "pillar_impact_indicator")
@NamedQueries(
{ @NamedQuery(name = "PillarImpactIndicatorEntity.findAll", query = "SELECT p FROM PillarImpactIndicatorEntity p ORDER BY p.id DESC"),
		@NamedQuery(name = "PillarImpactIndicatorEntity.findByPillar", query = "SELECT p FROM PillarImpactIndicatorEntity p WHERE p.pillar.id = :pillarId ORDER BY p.impactIndicator.name ASC"),
		@NamedQuery(name = "PillarImpactIndicatorEntity.findByIndicator", query = "SELECT p FROM PillarImpactIndicatorEntity p WHERE p.impactIndicator.id = :indicatorId ORDER BY p.pillar.description ASC"),
		@NamedQuery(name = "PillarImpactIndicatorEntity.findByPillarAndIndicator", query = "SELECT p FROM PillarImpactIndicatorEntity p WHERE p.pillar.id = :pillarId AND p.impactIndicator.id = :indicatorId"),
		@NamedQuery(name = "PillarImpactIndicatorEntity.countByPillar", query = "SELECT COUNT(p) FROM PillarImpactIndicatorEntity p WHERE p.pillar.id = :pillarId"),
		@NamedQuery(name = "PillarImpactIndicatorEntity.deleteByPillarAndIndicator", query = "DELETE FROM PillarImpactIndicatorEntity p WHERE p.pillar.id = :pillarId AND p.impactIndicator.id = :indicatorId") })
public class PillarImpactIndicatorEntity implements Serializable
{

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "pillar_id", nullable = false)
	private PillarEntity pillar;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "impact_indicator_id", nullable = false)
	private ImpactIndicatorEntity impactIndicator;

	@Column(name = "year")
	private Integer year;

	@Column(name = "status", length = 20)
	private String status;

	public PillarImpactIndicatorEntity()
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

	public PillarEntity getPillar()
	{
		return pillar;
	}

	public void setPillar(PillarEntity pillar)
	{
		this.pillar = pillar;
	}

	public ImpactIndicatorEntity getImpactIndicator()
	{
		return impactIndicator;
	}

	public void setImpactIndicator(ImpactIndicatorEntity impactIndicator)
	{
		this.impactIndicator = impactIndicator;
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

	@Override
	public boolean equals(Object o)
	{
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		PillarImpactIndicatorEntity that = (PillarImpactIndicatorEntity) o;
		return id != null && id.equals(that.id);
	}

	@Override
	public int hashCode()
	{
		return Objects.hash(id);
	}
}