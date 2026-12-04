package mz.co.biodiversity.model.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;

@Entity
@Table(name = "action_planned")
@NamedQueries(
{ @NamedQuery(name = "ActionPlanned.findAll", query = "SELECT a FROM ActionPlannedEntity a ORDER BY a.id DESC"),
		@NamedQuery(name = "ActionPlanned.findByAction", query = "SELECT a FROM ActionPlannedEntity a WHERE a.action.id = :actionId") })
public class ActionPlannedEntity implements Serializable
{
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne
	@JoinColumn(name = "action_id", nullable = false)
	private ActionEntity action;

	@ManyToOne
	@JoinColumn(name = "action_target_id", nullable = false)
	private ActionTargetEntity actionTarget;

	@ManyToOne
	@JoinColumn(name = "target_id", nullable = false)
	private TargetEntity target;

	@Column(name = "planned_value", precision = 19, scale = 2)
	private BigDecimal plannedValue;

	@Column(name = "created_at")
	private LocalDateTime createdAt;

	@Column(name = "created_by_id")
	private Long createdById;

	public Long getId()
	{
		return id;
	}

	public void setId(Long id)
	{
		this.id = id;
	}

	public ActionEntity getAction()
	{
		return action;
	}

	public void setAction(ActionEntity action)
	{
		this.action = action;
	}

	public ActionTargetEntity getActionTarget()
	{
		return actionTarget;
	}

	public void setActionTarget(ActionTargetEntity actionTarget)
	{
		this.actionTarget = actionTarget;
	}

	public TargetEntity getTarget()
	{
		return target;
	}

	public void setTarget(TargetEntity target)
	{
		this.target = target;
	}

	public BigDecimal getPlannedValue()
	{
		return plannedValue;
	}

	public void setPlannedValue(BigDecimal plannedValue)
	{
		this.plannedValue = plannedValue;
	}

	public LocalDateTime getCreatedAt()
	{
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt)
	{
		this.createdAt = createdAt;
	}

	public Long getCreatedById()
	{
		return createdById;
	}

	public void setCreatedById(Long createdById)
	{
		this.createdById = createdById;
	}
}