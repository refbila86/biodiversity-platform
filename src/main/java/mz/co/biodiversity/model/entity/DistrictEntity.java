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
@Table(name = "district")
@NamedQueries(
{ @NamedQuery(name = "DistrictEntity.findByProvince", query = "SELECT d FROM DistrictEntity d WHERE d.province.code = :provinceCode ORDER BY d.name") })
public class DistrictEntity implements Serializable
{

	private static final long serialVersionUID = 1L;

	@Id
	@Column(name = "code", length = 4, nullable = false)
	private String code;

	@Column(name = "name", length = 150, nullable = false)
	private String name;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "province_code", referencedColumnName = "code", nullable = false)
	private ProvinceEntity province;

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

	public ProvinceEntity getProvince()
	{
		return province;
	}

	public void setProvince(ProvinceEntity province)
	{
		this.province = province;
	}
}