package mz.co.biodiversity.model.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.OffsetDateTime;

@NamedQueries(
{ @NamedQuery(name = "RoleEntity.findAll", query = "SELECT e FROM RoleEntity e ORDER BY e.id ASC"),
		@NamedQuery(name = "RoleEntity.findById", query = "SELECT e FROM RoleEntity e WHERE e.id = :id"),
		@NamedQuery(name = "RoleEntity.countAll", query = "SELECT COUNT(e) FROM RoleEntity e"),
		@NamedQuery(name = "RoleEntity.findByCode", query = "SELECT e FROM RoleEntity e WHERE e.code = :code") })
@Entity
@Table(name = "ROLE")
public class RoleEntity implements Serializable
{

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ID")
	private Long id;

	@Column(name = "CODE", nullable = false, unique = true, length = 50)
	private String code;

	@Column(name = "NAME", nullable = false, length = 100)
	private String name;

	@Column(name = "DESCRIPTION", nullable = true, length = 500)
	private String description;

	@Column(name = "ACTIVE", nullable = false)
	private Boolean active;

	@Column(name = "CREATED_AT", nullable = true)
	private OffsetDateTime created_at;

	@Column(name = "UPDATED_AT", nullable = true)
	private OffsetDateTime updated_at;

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

	public Boolean getActive()
	{
		return active;
	}

	public void setActive(Boolean active)
	{
		this.active = active;
	}

	public OffsetDateTime getCreated_at()
	{
		return created_at;
	}

	public void setCreated_at(OffsetDateTime created_at)
	{
		this.created_at = created_at;
	}

	public OffsetDateTime getUpdated_at()
	{
		return updated_at;
	}

	public void setUpdated_at(OffsetDateTime updated_at)
	{
		this.updated_at = updated_at;
	}
}