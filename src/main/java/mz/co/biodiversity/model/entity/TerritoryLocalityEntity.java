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

/**
 * Final territory: the 8-digit code (PPDDPPLL) of a locality. Other entities
 * reference this one (e.g. ManyToOne to TerritoryEntity).
 */
@Entity
@Table(name = "territory")
@NamedQueries(
{ @NamedQuery(name = "TerritoryLocalityEntity.findByCode", query = "SELECT t FROM TerritoryLocalityEntity t " + "JOIN FETCH t.locality l "
		+ "JOIN FETCH l.post p " + "JOIN FETCH p.district d " + "JOIN FETCH d.province pr " + "WHERE t.code = :code"),
		@NamedQuery(name = "TerritoryLocalityEntity.findAll", query = "SELECT t FROM TerritoryLocalityEntity t ORDER BY t.code") })
public class TerritoryLocalityEntity implements Serializable
{

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;

	/** All numeric digits: province(2) + district(2) + post(2) + locality(2). */
	@Column(name = "code", length = 8, nullable = false, unique = true)
	private String code;

	/** Read-only navigation to the locality with the same code. */
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "code", referencedColumnName = "code", insertable = false, updatable = false)
	private LocalityEntity locality;

	public Long getId()
	{
		return id;
	}

	public void setId(Long id)
	{
		this.id = id;
	}

	public String getCode()
	{
		return code;
	}

	public void setCode(String code)
	{
		this.code = code;
	}

	public LocalityEntity getLocality()
	{
		return locality;
	}

	// Convenience for the screen (valid after findByCode, which fetches the whole
	// path)
	public String getLocalityName()
	{
		return locality != null ? locality.getName() : null;
	}

	public String getPostName()
	{
		return locality != null ? locality.getPost().getName() : null;
	}

	public String getDistrictName()
	{
		return locality != null ? locality.getPost().getDistrict().getName() : null;
	}

	public String getProvinceName()
	{
		return locality != null ? locality.getPost().getDistrict().getProvince().getName() : null;
	}

	@Override
	public boolean equals(Object o)
	{
		if (this == o)
			return true;
		if (!(o instanceof TerritoryLocalityEntity))
			return false;
		TerritoryLocalityEntity other = (TerritoryLocalityEntity) o;
		return code != null && code.equals(other.code);
	}

	@Override
	public int hashCode()
	{
		return code != null ? code.hashCode() : 0;
	}
}