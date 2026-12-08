package mz.co.biodiversity.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import java.io.Serializable;

@Entity
@Table(name = "administrative_post")
@NamedQueries(
{ @NamedQuery(name = "AdministrativePostEntity.findByDistrict", query = "SELECT a FROM AdministrativePostEntity a WHERE a.district.code = :districtCode ORDER BY a.name") })
public class AdministrativePostEntity implements Serializable
{

	private static final long serialVersionUID = 1L;

	@Id
	@Column(name = "code", length = 6, nullable = false)
	private String code;

	@Column(name = "name", length = 150, nullable = false)
	private String name;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "district_code", referencedColumnName = "code", nullable = false)
	private DistrictEntity district;

	public String getCode()
	{
		return code;
	}

	public void setCode(String code)
	{
		this.code = code;
	}

	public String getName()
	{
		return name;
	}

	public void setName(String name)
	{
		this.name = name;
	}

	public DistrictEntity getDistrict()
	{
		return district;
	}

	public void setDistrict(DistrictEntity district)
	{
		this.district = district;
	}
}