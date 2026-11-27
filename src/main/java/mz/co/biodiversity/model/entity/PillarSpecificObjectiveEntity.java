package mz.co.biodiversity.model.entity;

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
import java.io.Serializable;
import java.time.OffsetDateTime;

@NamedQueries(
{
    @NamedQuery(name = "PillarSpecificObjective.findAll", query = "SELECT e FROM PillarSpecificObjectiveEntity e ORDER BY e.id DESC"),
    @NamedQuery(name = "PillarSpecificObjective.findById", query = "SELECT e FROM PillarSpecificObjectiveEntity e WHERE e.id = :id"),
    @NamedQuery(name = "PillarSpecificObjective.findByPillarId", query = "SELECT e FROM PillarSpecificObjectiveEntity e WHERE e.pillar.id = :pillarId ORDER BY e.id DESC"),
    @NamedQuery(name = "PillarSpecificObjective.findActiveByPillarId", query = "SELECT e FROM PillarSpecificObjectiveEntity e WHERE e.pillar.id = :pillarId AND e.status = 'ACTIVE' ORDER BY e.id DESC"),
    @NamedQuery(name = "PillarSpecificObjective.countByPillarId", query = "SELECT COUNT(e) FROM PillarSpecificObjectiveEntity e WHERE e.pillar.id = :pillarId")
})
@Entity
@Table(name = "PILLAR_SPECIFIC_OBJECTIVES")
public class PillarSpecificObjectiveEntity implements Serializable
{
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "PILLAR_ID", nullable = false)
    private PillarEntity pillar;

    @Column(name = "DESCRIPTION", nullable = false, length = 1000)
    private String description;

    @Column(name = "YEAR", nullable = false)
    private Integer year;

    @Column(name = "STATUS", nullable = true, length = 20)
    private String status;

    @Column(name = "CREATED_BY", nullable = true)
    private Long createdBy;

    @Column(name = "CREATED_AT", nullable = true)
    private OffsetDateTime createdAt;

    @Column(name = "UPDATED_BY", nullable = true)
    private Long updatedBy;

    @Column(name = "UPDATED_AT", nullable = true)
    private OffsetDateTime updatedAt;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public PillarEntity getPillar()
    {
        return pillar;
    }

    public void setPillar(PillarEntity pillar)
    {
        this.pillar = pillar;
    }

    public String getDescription()
    {
        return description;
    }

    public void setDescription(String description)
    {
        this.description = description;
    }

    public Integer getYear()
    {
        return year;
    }

    public void setYear(Integer year)
    {
        this.year = year;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public Long getCreatedBy()
    {
        return createdBy;
    }

    public void setCreatedBy(Long createdBy)
    {
        this.createdBy = createdBy;
    }

    public OffsetDateTime getCreatedAt()
    {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt)
    {
        this.createdAt = createdAt;
    }

    public Long getUpdatedBy()
    {
        return updatedBy;
    }

    public void setUpdatedBy(Long updatedBy)
    {
        this.updatedBy = updatedBy;
    }

    public OffsetDateTime getUpdatedAt()
    {
        return updatedAt;
    }

    public void setUpdatedAt(OffsetDateTime updatedAt)
    {
        this.updatedAt = updatedAt;
    }
}