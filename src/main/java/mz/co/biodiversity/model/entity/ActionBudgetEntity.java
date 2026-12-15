package mz.co.biodiversity.model.entity;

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
{ @NamedQuery(name = "ActionBudgetEntity.findAll", query = "SELECT e FROM ActionBudgetEntity e ORDER BY e.id DESC"),
		@NamedQuery(name = "ActionBudgetEntity.findById", query = "SELECT e FROM ActionBudgetEntity e WHERE e.id = :id"),
		@NamedQuery(name = "ActionBudgetEntity.countAll", query = "SELECT COUNT(e) FROM ActionBudgetEntity e"),
		@NamedQuery(name = "ActionBudgetEntity.findByActionId", query = "SELECT e FROM ActionBudgetEntity e WHERE e.action_id = :actionId ORDER BY e.id DESC"),
		@NamedQuery(name = "ActionBudgetEntity.findByFundingSourceId", query = "SELECT e FROM ActionBudgetEntity e WHERE e.funding_source.id = :fundingSourceId ORDER BY e.id DESC") })
@Entity
@Table(name = "action_budget")
public class ActionBudgetEntity extends AbstractAuditableEntity
{

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ID")
	private Long id;

	@Column(name = "ACTION_ID", nullable = true)
	private Long action_id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "FUNDING_SOURCE_ID", nullable = true)
	private FundingSourceEntity funding_source;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "FISCAL_YEAR", nullable = true)
	private FiscalYearEntity fiscal_year;

	@Column(name = "APPROVED_AMOUNT", nullable = true)
	private BigDecimal approved_amount;

	@Column(name = "BIODIVERSITY_AMOUNT", nullable = true)
	private BigDecimal biodiversity_amount;

	@Column(name = "CURRENCY", nullable = true)
	private String currency;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "PLANNING_INSTRUMENT", nullable = false)
	private StrategicInstrumentEntity planning_instrument;

	@Column(name = "year", nullable = false)
	private Integer year;

	// ---- CAMPOS NOVOS: BIODIVERSIDADE ----

	@Column(name = "BIODIVERSITY", nullable = true)
	private Boolean biodiversity;

	@Column(name = "BIODIVERSITY_PERCENTAGE", nullable = true)
	private BigDecimal biodiversity_percentage;

	@Column(name = "REMAINING_APPROVED_AMOUNT", nullable = true)
	private BigDecimal remaining_approved_amount;

	public Long getId()
	{
		return id;
	}

	public void setId(Long id)
	{
		this.id = id;
	}

	public Long getAction_id()
	{
		return action_id;
	}

	public void setAction_id(Long action_id)
	{
		this.action_id = action_id;
	}

	public FundingSourceEntity getFunding_source()
	{
		return funding_source;
	}

	public void setFunding_source(FundingSourceEntity funding_source)
	{
		this.funding_source = funding_source;
	}

	public FiscalYearEntity getFiscal_year()
	{
		return fiscal_year;
	}

	public void setFiscal_year(FiscalYearEntity fiscal_year)
	{
		this.fiscal_year = fiscal_year;
	}

	public BigDecimal getApproved_amount()
	{
		return approved_amount;
	}

	public void setApproved_amount(BigDecimal approved_amount)
	{
		this.approved_amount = approved_amount;
	}

	public BigDecimal getBiodiversity_amount()
	{
		return biodiversity_amount;
	}

	public void setBiodiversity_amount(BigDecimal biodiversity_amount)
	{
		this.biodiversity_amount = biodiversity_amount;
	}

	public String getCurrency()
	{
		return currency;
	}

	public void setCurrency(String currency)
	{
		this.currency = currency;
	}

	public StrategicInstrumentEntity getPlanning_instrument()
	{
		return planning_instrument;
	}

	public void setPlanning_instrument(StrategicInstrumentEntity planning_instrument)
	{
		this.planning_instrument = planning_instrument;
	}

	public Integer getYear()
	{
		return year;
	}

	public void setYear(Integer year)
	{
		this.year = year;
	}

	public Boolean getBiodiversity()
	{
		return biodiversity;
	}

	public void setBiodiversity(Boolean biodiversity)
	{
		this.biodiversity = biodiversity;
	}

	public BigDecimal getBiodiversity_percentage()
	{
		return biodiversity_percentage;
	}

	public void setBiodiversity_percentage(BigDecimal biodiversity_percentage)
	{
		this.biodiversity_percentage = biodiversity_percentage;
	}

	public BigDecimal getRemaining_approved_amount()
	{
		return remaining_approved_amount;
	}

	public void setRemaining_approved_amount(BigDecimal remaining_approved_amount)
	{
		this.remaining_approved_amount = remaining_approved_amount;
	}
}
