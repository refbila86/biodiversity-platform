package mz.co.biodiversity.model.entity;

import java.time.LocalDate;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import mz.co.biodiversity.model.enums.ActionEstadoEnum;
import mz.co.biodiversity.model.enums.ActionTypeEnum;

@Entity
@Table(name = "actions", uniqueConstraints = @UniqueConstraint(name = "UK_actions_code_ugb", columnNames =
{ "code", "ugb_id" }))
@NamedQueries(
{ @NamedQuery(name = "ActionEntity.findAll", query = "SELECT a FROM ActionEntity a " + "LEFT JOIN FETCH a.ugb " + "LEFT JOIN FETCH a.subprogram "
		+ "LEFT JOIN FETCH a.productIndicator " + "ORDER BY a.code"),
		@NamedQuery(name = "ActionEntity.findAllOrdered", query = "SELECT a FROM ActionEntity a " + "LEFT JOIN FETCH a.ugb " + "LEFT JOIN FETCH a.subprogram "
				+ "LEFT JOIN FETCH a.productIndicator " + "ORDER BY a.code ASC"),
		@NamedQuery(name = "ActionEntity.findOnlyActive", query = "SELECT a FROM ActionEntity a " + "LEFT JOIN FETCH a.ugb " + "LEFT JOIN FETCH a.subprogram "
				+ "LEFT JOIN FETCH a.productIndicator " + "WHERE a.active = true ORDER BY a.code"),
		@NamedQuery(name = "ActionEntity.findById", query = "SELECT a FROM ActionEntity a " + "LEFT JOIN FETCH a.ugb " + "LEFT JOIN FETCH a.subprogram "
				+ "LEFT JOIN FETCH a.productIndicator " + "WHERE a.id = :id"),
		@NamedQuery(name = "ActionEntity.findByCode", query = "SELECT a FROM ActionEntity a " + "LEFT JOIN FETCH a.ugb " + "LEFT JOIN FETCH a.subprogram "
				+ "LEFT JOIN FETCH a.productIndicator " + "WHERE a.code = :code"),
		@NamedQuery(name = "ActionEntity.findBySubprogramId", query = "SELECT a FROM ActionEntity a " + "LEFT JOIN FETCH a.ugb "
				+ "LEFT JOIN FETCH a.subprogram " + "LEFT JOIN FETCH a.productIndicator " + "WHERE a.subprogram.id = :subprogramId ORDER BY a.code"),
		@NamedQuery(name = "ActionEntity.findByUgbId", query = "SELECT a FROM ActionEntity a " + "LEFT JOIN FETCH a.ugb " + "LEFT JOIN FETCH a.subprogram "
				+ "LEFT JOIN FETCH a.productIndicator " + "WHERE a.ugb.id = :ugbId ORDER BY a.code"),
		@NamedQuery(name = "ActionEntity.findByInstitutionId", query = "SELECT a FROM ActionEntity a " + "LEFT JOIN FETCH a.ugb "
				+ "LEFT JOIN FETCH a.subprogram " + "LEFT JOIN FETCH a.productIndicator " + "WHERE a.ugb.id = :institutionId ORDER BY a.code"),
		@NamedQuery(name = "ActionEntity.countAll", query = "SELECT COUNT(a) FROM ActionEntity a") })
public class ActionEntity extends AbstractAuditableEntity
{
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;

	@Column(name = "code", nullable = false, unique = false, length = 50)
	private String code;

	@Enumerated(EnumType.STRING)
	@Column(name = "type", nullable = false, length = 20)
	private ActionTypeEnum actionType;

	@Column(name = "description", nullable = false, length = 500)
	private String description;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "subprogram_id")
	private SubprogramEntity subprogram;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "product_indicator_id")
	private ProductIndicatorEntity productIndicator;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "ugb_id")
	private InstitutionEntity ugb;

	@Column(name = "location", length = 255)
	private String location;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "locality_code", referencedColumnName = "code")
	private LocalityEntity locality;

	@Column(name = "start_date")
	private LocalDate startDate;

	@Column(name = "end_date")
	private LocalDate endDate;

	@Column(name = "responsible", length = 255)
	private String responsible;

	@Column(name = "abrangencia", length = 20)
	private String abrangencia;

	@Column(name = "active", nullable = false)
	private Boolean active = true;

	@Column(name = "status", length = 20)
	private String status = "ACTIVE";

	@Column(name = "estado", length = 20)
	@Enumerated(EnumType.STRING)
	private ActionEstadoEnum estado;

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

	public String getCode()
	{
		return code;
	}

	public void setCode(String code)
	{
		this.code = code;
	}

	public ActionTypeEnum getType()
	{
		return actionType;
	}

	public void setType(ActionTypeEnum type)
	{
		this.actionType = type;
	}

	public String getDescription()
	{
		return description;
	}

	public void setDescription(String description)
	{
		this.description = description;
	}

	public SubprogramEntity getSubprogram()
	{
		return subprogram;
	}

	public void setSubprogram(SubprogramEntity subprogram)
	{
		this.subprogram = subprogram;
	}

	public InstitutionEntity getUgb()
	{
		return ugb;
	}

	public void setUgb(InstitutionEntity ugb)
	{
		this.ugb = ugb;
	}

	public String getLocation()
	{
		return location;
	}

	public void setLocation(String location)
	{
		this.location = location;
	}

	public LocalityEntity getLocality()
	{
		return locality;
	}

	public void setLocality(LocalityEntity locality)
	{
		this.locality = locality;
	}

	public LocalDate getStartDate()
	{
		return startDate;
	}

	public void setStartDate(LocalDate startDate)
	{
		this.startDate = startDate;
	}

	public LocalDate getEndDate()
	{
		return endDate;
	}

	public void setEndDate(LocalDate endDate)
	{
		this.endDate = endDate;
	}

	public String getResponsible()
	{
		return responsible;
	}

	public void setResponsible(String responsible)
	{
		this.responsible = responsible;
	}

	public ProductIndicatorEntity getProductIndicator()
	{
		return productIndicator;
	}

	public void setProductIndicator(ProductIndicatorEntity productIndicator)
	{
		this.productIndicator = productIndicator;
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

	public ActionTypeEnum getActionType()
	{
		return actionType;
	}

	public void setActionType(ActionTypeEnum actionType)
	{
		this.actionType = actionType;
	}

	@Override
	public boolean equals(Object o)
	{
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		ActionEntity that = (ActionEntity) o;
		if (getId() == null || that.getId() == null)
			return false;
		return Objects.equals(getId(), that.getId());
	}

	@Override
	public int hashCode()
	{
		return getClass().hashCode();
	}

	public Integer getYear()
	{
		return year;
	}

	public void setYear(Integer year)
	{
		this.year = year;
	}

	public ActionEstadoEnum getEstado()
	{
		return estado;
	}

	public void setEstado(ActionEstadoEnum estado)
	{
		this.estado = estado;
	}

	public String getAbrangencia()
	{
		return abrangencia;
	}

	public void setAbrangencia(String abrangencia)
	{
		this.abrangencia = abrangencia;
	}
}