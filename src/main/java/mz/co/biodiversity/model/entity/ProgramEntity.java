package mz.co.biodiversity.model.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.*;

@NamedQueries(
{ @NamedQuery(name = "ProgramEntity.findAll", query = "SELECT e FROM ProgramEntity e LEFT JOIN FETCH e.pillar LEFT JOIN FETCH e.institution ORDER BY e.id DESC"),
		@NamedQuery(name = "ProgramEntity.findById", query = "SELECT e FROM ProgramEntity e LEFT JOIN FETCH e.pillar LEFT JOIN FETCH e.institution WHERE e.id = :id"),
		@NamedQuery(name = "ProgramEntity.findOnlyActive", query = "SELECT e FROM ProgramEntity e LEFT JOIN FETCH e.pillar LEFT JOIN FETCH e.institution WHERE e.status ='ACTIVE' ORDER BY e.id DESC"),
		@NamedQuery(name = "ProgramEntity.countAll", query = "SELECT COUNT(e) FROM ProgramEntity e WHERE e.status = 'ACTIVE'"),
		@NamedQuery(name = "ProgramEntity.findByCode", query = "SELECT e FROM ProgramEntity e LEFT JOIN FETCH e.pillar LEFT JOIN FETCH e.institution WHERE e.code = :code ORDER BY e.id DESC"),
		@NamedQuery(name = "ProgramEntity.findByStatus", query = "SELECT e FROM ProgramEntity e LEFT JOIN FETCH e.pillar LEFT JOIN FETCH e.institution WHERE e.status = :status ORDER BY e.id DESC"),
		@NamedQuery(name = "ProgramEntity.findByPillarId", query = "SELECT e FROM ProgramEntity e LEFT JOIN FETCH e.pillar LEFT JOIN FETCH e.institution WHERE e.pillar.id = :pillarId ORDER BY e.id DESC"),
		@NamedQuery(name = "ProgramEntity.findByInstitutionId", query = "SELECT e FROM ProgramEntity e LEFT JOIN FETCH e.pillar LEFT JOIN FETCH e.institution WHERE e.institution.id = :institutionId ORDER BY e.id DESC"),
		@NamedQuery(name = "ProgramEntity.findByCreatedById", query = "SELECT e FROM ProgramEntity e LEFT JOIN FETCH e.pillar LEFT JOIN FETCH e.institution WHERE e.created_by_id = :createdById ORDER BY e.id DESC") })
@Entity
@Table(name = "PROGRAM")
public class ProgramEntity implements Serializable
{
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ID")
	private Long id;

	@Column(name = "CODE", nullable = true)
	private String code;

	@Column(name = "NAME", nullable = true)
	private String name;

	@Column(name = "DESCRIPTION", nullable = false)
	private String description;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "PILLAR_ID", nullable = false)
	private PillarEntity pillar;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "INSTITUTION_ID", nullable = false)
	private InstitutionEntity institution;

	@Column(name = "START_DATE", nullable = false)
	private java.time.LocalDate start_date;

	@Column(name = "END_DATE", nullable = false)
	private java.time.LocalDate end_date;

	@Column(name = "STATUS", nullable = true)
	private String status;

	@Column(name = "CREATED_BY_ID", nullable = false)
	private Long created_by_id;

	@Column(name = "CREATED_AT", nullable = true)
	private LocalDateTime created_at;

	@Column(name = "general_objective", nullable = true, length = 1000)
	private String generalObjective;

	@Column(name = "UPDATED_AT", nullable = true)
	private LocalDateTime updated_at;
	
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

	// --- PILAR ---
	public PillarEntity getPillar()
	{
		return pillar;
	}

	public void setPillar(PillarEntity pillar)
	{
		this.pillar = pillar;
	}

	public Long getPillar_id()
	{
		return pillar != null ? pillar.getId() : null;
	}

	public void setPillar_id(Long pillar_id)
	{
		if (pillar_id == null)
		{
			this.pillar = null;
		} else if (this.pillar == null || !pillar_id.equals(this.pillar.getId()))
		{
			PillarEntity p = new PillarEntity();
			p.setId(pillar_id);
			this.pillar = p;
		}
	}

	// --- INSTITUIÇÃO ---
	public InstitutionEntity getInstitution()
	{
		return institution;
	}

	public void setInstitution(InstitutionEntity institution)
	{
		this.institution = institution;
	}

	// Alias para quem usa "responsibleInstitution" no XHTML antigo
	public InstitutionEntity getResponsibleInstitution()
	{
		return institution;
	}

	public void setResponsibleInstitution(InstitutionEntity institution)
	{
		this.institution = institution;
	}

	public Long getInstitution_id()
	{
		return institution != null ? institution.getId() : null;
	}

	public void setInstitution_id(Long institution_id)
	{
		if (institution_id == null)
		{
			this.institution = null;
		} else if (this.institution == null || !institution_id.equals(this.institution.getId()))
		{
			InstitutionEntity inst = new InstitutionEntity();
			inst.setId(institution_id);
			this.institution = inst;
		}
	}

	public Long getResponsible_institution_id()
	{
		return getInstitution_id();
	}

	public void setResponsible_institution_id(Long id)
	{
		setInstitution_id(id);
	}

	public java.time.LocalDate getStart_date()
	{
		return start_date;
	}

	public void setStart_date(java.time.LocalDate start_date)
	{
		this.start_date = start_date;
	}

	public java.time.LocalDate getEnd_date()
	{
		return end_date;
	}

	public void setEnd_date(java.time.LocalDate end_date)
	{
		this.end_date = end_date;
	}

	public String getStatus()
	{
		return status;
	}

	public void setStatus(String status)
	{
		this.status = status;
	}

	public Long getCreated_by_id()
	{
		return created_by_id;
	}

	public void setCreated_by_id(Long created_by_id)
	{
		this.created_by_id = created_by_id;
	}

	public LocalDateTime getCreated_at()
	{
		return created_at;
	}

	public void setCreated_at(LocalDateTime created_at)
	{
		this.created_at = created_at;
	}

	public LocalDateTime getUpdated_at()
	{
		return updated_at;
	}

	public void setUpdated_at(LocalDateTime updated_at)
	{
		this.updated_at = updated_at;
	}

	@Override
	public boolean equals(Object o)
	{
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		ProgramEntity that = (ProgramEntity) o;
		return id != null && id.equals(that.id);
	}

	public String getGeneralObjective()
	{
		return generalObjective;
	}

	public void setGeneralObjective(String generalObjective)
	{
		this.generalObjective = generalObjective;
	}

	@Transient
	public String getStartDateFormatted()
	{
		if (start_date == null)
			return "";
		return start_date.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
	}

	@Transient
	public String getEndDateFormatted()
	{
		if (end_date == null)
			return "";
		return end_date.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
	}

	@Override
	public int hashCode()
	{
		return id != null ? id.hashCode() : 0;
	}

	public void setUpdatedAt(LocalDateTime now)
	{
		// TODO Auto-generated method stub

	}

	public Integer getYear()
	{
		return year;
	}

	public void setYear(Integer year)
	{
		this.year = year;
	}
}