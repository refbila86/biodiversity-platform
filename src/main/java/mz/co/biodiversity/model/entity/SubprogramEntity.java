package mz.co.biodiversity.model.entity;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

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
import mz.co.biodiversity.model.enums.SubprogramTypeEnum;

@Entity
@Table(name = "SUBPROGRAM")
@NamedQueries({
    @NamedQuery(name = "SubprogramEntity.findAll",
        query = "SELECT s FROM SubprogramEntity s ORDER BY s.name ASC"),
    @NamedQuery(name = "SubprogramEntity.findAllActive",
        query = "SELECT s FROM SubprogramEntity s WHERE s.active = true ORDER BY s.name ASC"),
    @NamedQuery(name = "SubprogramEntity.findByProgram",
        query = "SELECT s FROM SubprogramEntity s WHERE s.program.id = :programId ORDER BY s.name ASC"),
    @NamedQuery(name = "SubprogramEntity.findById",
        query = "SELECT s FROM SubprogramEntity s WHERE s.id = :id")
})
public class SubprogramEntity implements Serializable {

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
    @JoinColumn(name = "PROGRAM_ID", nullable = false)
    private ProgramEntity program;

    @Enumerated(EnumType.STRING)
    @Column(name = "SUBPROGRAM_TYPE", nullable = false)
    private SubprogramTypeEnum subprogramType;

    @Column(name = "START_DATE", nullable = false)
    private LocalDate startDate;

    @Column(name = "END_DATE", nullable = false)
    private LocalDate endDate;

    @Column(name = "STATUS", nullable = true)
    private String status;

    @Column(name = "CREATED_BY_ID", nullable = false)
    private Long createdById;

    @Column(name = "CREATED_AT", nullable = true)
    private LocalDateTime createdAt;

    @Column(name = "GENERAL_OBJECTIVE", nullable = true, length = 1000)
    private String generalObjective;

    @Column(name = "UPDATED_AT", nullable = true)
    private LocalDateTime updatedAt;

    @Column(name = "ACTIVE", nullable = false)
    private Boolean active = true;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ProgramEntity getProgram() {
        return program;
    }

    public void setProgram(ProgramEntity program) {
        this.program = program;
    }

    public SubprogramTypeEnum getSubprogramType() {
        return subprogramType;
    }

    public void setSubprogramType(SubprogramTypeEnum subprogramType) {
        this.subprogramType = subprogramType;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getCreatedById() {
        return createdById;
    }

    public void setCreatedById(Long createdById) {
        this.createdById = createdById;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getGeneralObjective() {
        return generalObjective;
    }

    public void setGeneralObjective(String generalObjective) {
        this.generalObjective = generalObjective;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}