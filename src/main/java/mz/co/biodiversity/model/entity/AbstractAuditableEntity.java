package mz.co.biodiversity.model.entity;

import java.io.Serializable;
import java.time.OffsetDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

@MappedSuperclass
public abstract class AbstractAuditableEntity implements Serializable
{
	private static final long serialVersionUID = 1L;

	@Column(name = "CREATED_BY_ID", nullable = false)
	private Long created_by_id;

	@Column(name = "CREATED_AT", nullable = true)
	private OffsetDateTime created_at;

	@Column(name = "UPDATED_BY_ID", nullable = true)
	private Long updated_by_id;

	@Column(name = "UPDATED_AT", nullable = true)
	private OffsetDateTime updated_at;

	@PrePersist
	protected void onCreate()
	{
		OffsetDateTime now = OffsetDateTime.now();
		if (created_at == null)
		{
			created_at = now;
		}
		if (updated_at == null)
		{
			updated_at = now;
		}
		// Última defesa — nunca deixa rebentar no nullable = false
		if (created_by_id == null)
		{
			created_by_id = 0L;
		}
	}

	@PreUpdate
	protected void onUpdate()
	{
		updated_at = OffsetDateTime.now();
	}

	/**
	 * Chamada pelo Service antes de gravar. Novo: preenche created + updated.
	 * Edição: preenche só updated.
	 */
	public void applyAudit(Long userId, boolean isNew)
	{
		Long uid = userId != null ? userId : 0L;
		OffsetDateTime now = OffsetDateTime.now();
		if (isNew)
		{
			if (created_by_id == null)
			{
				created_by_id = uid;
			}
			if (created_at == null)
			{
				created_at = now;
			}
			updated_by_id = uid;
			updated_at = now;
		} else
		{
			updated_by_id = uid;
			updated_at = now;
		}
	}

	public Long getCreated_by_id()
	{
		return created_by_id;
	}

	public void setCreated_by_id(Long created_by_id)
	{
		this.created_by_id = created_by_id;
	}

	public OffsetDateTime getCreated_at()
	{
		return created_at;
	}

	public void setCreated_at(OffsetDateTime created_at)
	{
		this.created_at = created_at;
	}

	public Long getUpdated_by_id()
	{
		return updated_by_id;
	}

	public void setUpdated_by_id(Long updated_by_id)
	{
		this.updated_by_id = updated_by_id;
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