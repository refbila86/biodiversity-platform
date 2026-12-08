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
		@NamedQuery(name = "ActionPlannedEntity.findByActionId", query = "SELECT p FROM ActionPlannedEntity p WHERE p.action.id = :actionId ORDER BY p.id"),
		@NamedQuery(name = "ActionPlanned.findByAction", query = "SELECT a FROM ActionPlannedEntity a WHERE a.action.id = :actionId") })
public class ActionPlannedEntity extends AbstractAuditableEntity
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

	@Column(name = "planned_value", precision = 19, scale = 2)
	private BigDecimal plannedValue;

	@Column(name = "ACTIVE", nullable = false)
	private Boolean active = true;

	@Column(name = "STATUS", nullable = true)
	private String status;

	@Column(name = "year", nullable = false)
	private Integer year;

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

	public BigDecimal getPlannedValue()
	{
		return plannedValue;
	}

	public void setPlannedValue(BigDecimal plannedValue)
	{
		this.plannedValue = plannedValue;
	}

	public Integer getYear()
	{
		return year;
	}

	public void setYear(Integer year)
	{
		this.year = year;
	}

	public Boolean getActive()
	{
		return active;
	}

	public void setActive(Boolean active)
	{
		this.active = active;
	}

	public String getStatus()
	{
		return status;
	}

	public void setStatus(String status)
	{
		this.status = status;
	}
}