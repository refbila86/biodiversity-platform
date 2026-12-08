package mz.co.biodiversity.model.entity;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;

@Entity
@Table(name = "locality")
@NamedQueries(
{ @NamedQuery(name = "LocalityEntity.findByPost", query = "SELECT l FROM LocalityEntity l WHERE l.post.code = :postCode ORDER BY l.name"),
		@NamedQuery(name = "LocalityEntity.findByCode", query = "SELECT l FROM LocalityEntity l WHERE l.code = :code"),
		@NamedQuery(name = "TerritoryLocality.findByPost", query = "SELECT l FROM LocalityEntity l WHERE l.post.code = :postCode ORDER BY l.name") })
public class LocalityEntity implements Serializable
{

	private static final long serialVersionUID = 1L;

	@Id
	@Column(name = "code", length = 8, nullable = false)
	private String code;

	@Column(name = "name", length = 150, nullable = false)
	private String name;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "post_code", referencedColumnName = "code", nullable = false)
	private AdministrativePostEntity post;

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

	public AdministrativePostEntity getPost()
	{
		return post;
	}

	public void setPost(AdministrativePostEntity post)
	{
		this.post = post;
	}
}