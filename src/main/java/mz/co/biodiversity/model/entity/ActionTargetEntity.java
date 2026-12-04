package mz.co.biodiversity.model.entity;

import java.io.Serializable;
import java.math.BigDecimal;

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

@NamedQueries(
{ @NamedQuery(name = "ActionTargetEntity.findAll", query = "SELECT e FROM ActionTargetEntity e ORDER BY e.id DESC"),
		@NamedQuery(name = "ActionTargetEntity.findById", query = "SELECT e FROM ActionTargetEntity e WHERE e.id = :id"),
		@NamedQuery(name = "ActionTargetEntity.countAll", query = "SELECT COUNT(e) FROM ActionTargetEntity e"),
		@NamedQuery(name = "ActionTargetEntity.findByActionId", query = "SELECT e FROM ActionTargetEntity e WHERE e.action.id = :actionId ORDER BY e.id DESC"),
		@NamedQuery(name = "ActionTargetEntity.findByTargetId", query = "SELECT e FROM ActionTargetEntity e WHERE e.target.id = :targetId ORDER BY e.id DESC") })
@Entity
@Table(name = "ACTION_TARGET")
public class ActionTargetEntity implements Serializable
{
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ID")
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "ACTION_ID", nullable = false)
	private ActionEntity action;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "TARGET_ID", nullable = false)
	private TargetEntity target;

	@Column(name = "EXPECTED_CONTRIBUTION", nullable = false)
	private String expected_contribution;

	@Column(name = "FINANCIAL_TARGET", nullable = true, precision = 19, scale = 2)
	private BigDecimal financialTarget;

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

	public TargetEntity getTarget()
	{
		return target;
	}

	public void setTarget(TargetEntity target)
	{
		this.target = target;
	}

	public String getExpected_contribution()
	{
		return expected_contribution;
	}

	public void setExpected_contribution(String expected_contribution)
	{
		this.expected_contribution = expected_contribution;
	}

	public BigDecimal getFinancialTarget()
	{
		return financialTarget;
	}

	public void setFinancialTarget(BigDecimal financialTarget)
	{
		this.financialTarget = financialTarget;
	}
}