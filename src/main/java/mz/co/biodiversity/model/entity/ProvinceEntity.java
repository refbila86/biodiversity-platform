package mz.co.biodiversity.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import java.io.Serializable;

@Entity
@Table(name = "province")
@NamedQueries(
{ @NamedQuery(name = "ProvinceEntity.findAll", query = "SELECT p FROM ProvinceEntity p ORDER BY p.code") })
public class ProvinceEntity implements Serializable
{

	private static final long serialVersionUID = 1L;

	@Id
	@Column(name = "code", length = 2, nullable = false)
	private String code;

	@Column(name = "name", length = 100, nullable = false)
	private String name;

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
}