package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import mz.co.biodiversity.model.entity.InstitutionEntity;
import mz.co.biodiversity.model.entity.PillarEntity;
import mz.co.biodiversity.model.entity.ProgramEntity;
import mz.co.biodiversity.model.entity.ProgramProductIndicatorEntity;
import mz.co.biodiversity.model.entity.ProgramSpecificObjectiveEntity;
import mz.co.biodiversity.service.IInstitutionService;
import mz.co.biodiversity.service.IPillarService;
import mz.co.biodiversity.service.IProgramProductIndicatorService;
import mz.co.biodiversity.service.IProgramService;
import mz.co.biodiversity.service.IProgramSpecificObjectiveService;

@Component("programBean")
@Scope("session")
public class ProgramBean implements Serializable
{
	private static final long serialVersionUID = 1L;

	private final IProgramService service;
	private final IPillarService pillarService;
	private final IInstitutionService institutionService;
	private final IProgramSpecificObjectiveService programSpecificObjectiveService;
	private final IProgramProductIndicatorService programProductIndicatorService;

	private List<ProgramEntity> items;

	private ProgramEntity selected = new ProgramEntity();
	private Long id;

	private String newSpecificObjective;
	private List<String> pendingSpecificObjectives = new ArrayList<>();

	// NOVA ABORDAGEM - Unidade Central / Entidade Pública vs Privada
	private String institutionType = "PUBLIC"; // PUBLIC ou PRIVATE
	private Long selectedCentralUnitId;
	private String customInstitutionCode;
	private String customInstitutionDescription;

	// VIEW
	private Long viewProgramId;
	private List<ProgramProductIndicatorEntity> viewProductIndicators = new ArrayList<>();
	private List<ProgramSpecificObjectiveEntity> viewSpecificObjectives = new ArrayList<>();

	public ProgramBean(IProgramService service, IPillarService pillarService, IInstitutionService institutionService,
			IProgramSpecificObjectiveService programSpecificObjectiveService, IProgramProductIndicatorService programProductIndicatorService)
	{
		this.service = service;
		this.pillarService = pillarService;
		this.institutionService = institutionService;
		this.programSpecificObjectiveService = programSpecificObjectiveService;
		this.programProductIndicatorService = programProductIndicatorService;
	}

	@PostConstruct
	public void init()
	{
		items = null;
	}

	// ------------------------------------------------------------------
	// NOVA ABORDAGEM - Unidade Central
	// ------------------------------------------------------------------

	/**
	 * Opção da combo de Unidade Central, montada a partir das próprias
	 * instituições.
	 */
	public static class CentralUnitOption implements Serializable
	{
		private static final long serialVersionUID = 1L;
		private final Long id;
		private final String code;
		private final String description;

		public CentralUnitOption(Long id, String code, String description)
		{
			this.id = id;
			this.code = code;
			this.description = description;
		}

		public Long getId()
		{
			return id;
		}

		public String getCode()
		{
			return code;
		}

		public String getDescription()
		{
			return description;
		}
	}

	/** Unidades Centrais distintas que existem nas instituições activas. */
	public List<CentralUnitOption> getCentralUnits()
	{
		Map<Long, CentralUnitOption> map = new LinkedHashMap<>();
		for (InstitutionEntity inst : getActiveInstitutions())
		{
			Object central = getCentralUnitOf(inst);
			if (central == null)
				continue;
			Long centralId = readLong(central, "getId");
			if (centralId == null)
				continue;
			if (!map.containsKey(centralId))
			{
				String code = readString(central, "getCode");
				String desc = firstNonBlank(readString(central, "getDescription"), readString(central, "getName"), readString(central, "getDesignation"));
				map.put(centralId, new CentralUnitOption(centralId, code, desc));
			}
		}
		return new ArrayList<>(map.values());
	}

	/**
	 * Pública: só as instituições que têm a Unidade Central seleccionada. Privada:
	 * lista vazia, o user digita código + descrição. Sem Unidade Central
	 * seleccionada: lista vazia.
	 */
	public List<InstitutionEntity> getFilteredInstitutionss()
	{
		if (!"PUBLIC".equals(institutionType))
			return new ArrayList<>();
		if (selectedCentralUnitId == null)
			return new ArrayList<>();
		List<InstitutionEntity> result = new ArrayList<>();
		for (InstitutionEntity inst : getActiveInstitutions())
		{
			Object central = getCentralUnitOf(inst);
			if (central == null)
				continue;
			Long centralId = readLong(central, "getId");
			if (selectedCentralUnitId.equals(centralId))
				result.add(inst);
		}
		return result;
	}

	public List<InstitutionEntity> getFilteredInstitutions()
	{
		return getActiveInstitutions();
	}

	public void onInstitutionTypeChange()
	{
		selectedCentralUnitId = null;
		customInstitutionCode = null;
		customInstitutionDescription = null;
		if (selected != null)
		{
			selected.setInstitution(null);
			selected.setResponsibleInstitution(null);
		}
	}

	public void onCentralUnitChange()
	{
		if (selected != null)
		{
			selected.setInstitution(null);
			selected.setResponsibleInstitution(null);
		}
	}

	/**
	 * Vai buscar a Unidade Central da instituição, sem assumir o nome do getter.
	 */
	private Object getCentralUnitOf(InstitutionEntity inst)
	{
		if (inst == null)
			return null;
		Object central = getObject(inst, "getMainUnit");
		if (central != null)
			return central;
		central = getObject(inst, "getCentralUnit");
		if (central != null)
			return central;
		central = getObject(inst, "getMain_unit");
		if (central != null)
			return central;
		central = getObject(inst, "getUnidadeCentral");
		if (central != null)
			return central;
		return null;
	}

	/**
	 * Vai buscar o flag público/privado da instituição, sem assumir o nome do
	 * getter.
	 */
	private Boolean readPublicFlag(InstitutionEntity inst)
	{
		if (inst == null)
			return null;
		Boolean v = readBoolean(inst, "isPublicEntity");
		if (v != null)
			return v;
		v = readBoolean(inst, "getPublicEntity");
		if (v != null)
			return v;
		v = readBoolean(inst, "isPublic");
		if (v != null)
			return v;
		v = readBoolean(inst, "getIsPublic");
		if (v != null)
			return v;
		v = readBoolean(inst, "getPublic");
		return v;
	}

	private Object getObject(Object obj, String getter)
	{
		try
		{
			return obj.getClass().getMethod(getter).invoke(obj);
		} catch (Exception e)
		{
			return null;
		}
	}

	private Long readLong(Object obj, String getter)
	{
		try
		{
			Object v = obj.getClass().getMethod(getter).invoke(obj);
			if (v instanceof Number)
				return ((Number) v).longValue();
			return null;
		} catch (Exception e)
		{
			return null;
		}
	}

	private Boolean readBoolean(Object obj, String getter)
	{
		try
		{
			Object v = obj.getClass().getMethod(getter).invoke(obj);
			if (v instanceof Boolean)
				return (Boolean) v;
			return null;
		} catch (Exception e)
		{
			return null;
		}
	}

	private boolean setStringField(Object obj, String setter, String value)
	{
		try
		{
			obj.getClass().getMethod(setter, String.class).invoke(obj, value);
			return true;
		} catch (Exception e)
		{
			return false;
		}
	}

	private InstitutionEntity currentInstitution()
	{
		if (selected == null)
			return null;
		InstitutionEntity inst = selected.getResponsibleInstitution();
		if (inst == null)
			inst = selected.getInstitution();
		return inst;
	}

	public String getInstitutionType()
	{
		return institutionType;
	}

	public void setInstitutionType(String institutionType)
	{
		this.institutionType = institutionType;
	}

	public Long getSelectedCentralUnitId()
	{
		return selectedCentralUnitId;
	}

	public void setSelectedCentralUnitId(Long selectedCentralUnitId)
	{
		this.selectedCentralUnitId = selectedCentralUnitId;
	}

	public String getCustomInstitutionCode()
	{
		return customInstitutionCode;
	}

	public void setCustomInstitutionCode(String customInstitutionCode)
	{
		this.customInstitutionCode = customInstitutionCode;
	}

	public String getCustomInstitutionDescription()
	{
		return customInstitutionDescription;
	}

	public void setCustomInstitutionDescription(String customInstitutionDescription)
	{
		this.customInstitutionDescription = customInstitutionDescription;
	}

	// ------------------------------------------------------------------
	// VIEW - carrega programa + indicadores + objectivos
	// ------------------------------------------------------------------
	public String initView()
	{
		if (viewProgramId == null)
		{
			String param = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap().get("programId");
			if (param == null || param.isBlank())
				param = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap().get("id");
			if (param != null && !param.isBlank())
			{
				try
				{
					viewProgramId = Long.valueOf(param);
				} catch (NumberFormatException e)
				{
					viewProgramId = null;
				}
			}
		}
		if (viewProgramId == null)
			return null;

		selected = service.findById(viewProgramId).orElse(new ProgramEntity());
		if (selected == null || selected.getId() == null)
		{
			viewProductIndicators = new ArrayList<>();
			viewSpecificObjectives = new ArrayList<>();
			return null;
		}

		viewProductIndicators = programProductIndicatorService.findByProgramId(viewProgramId);
		if (viewProductIndicators == null)
			viewProductIndicators = new ArrayList<>();

		viewSpecificObjectives = programSpecificObjectiveService.findByProgramId(viewProgramId);
		if (viewSpecificObjectives == null)
			viewSpecificObjectives = new ArrayList<>();

		return null;
	}

	public String goBackFromView()
	{
		viewProgramId = null;
		viewProductIndicators = new ArrayList<>();
		viewSpecificObjectives = new ArrayList<>();
		selected = new ProgramEntity();
		return "/pages/planning/programs?faces-redirect=true";
	}

	public String getSelectedPillarLabel()
	{
		if (selected == null || selected.getPillar() == null)
			return "—";
		try
		{
			PillarEntity pillar = selected.getPillar();
			pillar = (PillarEntity) org.hibernate.Hibernate.unproxy(pillar);
			if (pillar.getId() != null)
			{
				pillar = pillarService.findById(pillar.getId());
				selected.setPillar(pillar);
			}
			String code = readString(pillar, "getCode");
			String desc = firstNonBlank(readString(pillar, "getDescription"), readString(pillar, "getDesignation"), readString(pillar, "getTitle"),
					readString(pillar, "getName"));
			if (code != null && desc != null)
				return code + " - " + desc;
			if (desc != null)
				return desc;
			if (code != null)
				return code;
			return "—";
		} catch (Exception e)
		{
			return "—";
		}
	}

	public String formatDate(java.time.LocalDate date)
	{
		if (date == null)
		{
			return "";
		}
		return date.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
	}

	public String getSelectedInstitutionLabel()
	{
		if (selected == null)
			return "—";
		InstitutionEntity inst = selected.getResponsibleInstitution();
		if (inst == null)
			inst = selected.getInstitution();
		if (inst == null)
		{
			// Privada digitada, ainda sem instituição persistida
			if ("PRIVATE".equals(institutionType) && customInstitutionCode != null && !customInstitutionCode.isBlank())
				return customInstitutionCode + " - " + (customInstitutionDescription != null ? customInstitutionDescription : "");
			return "—";
		}
		try
		{
			inst = (InstitutionEntity) org.hibernate.Hibernate.unproxy(inst);
			if (inst.getId() != null)
			{
				inst = institutionService.findById(inst.getId()).orElse(inst);
				if (selected.getResponsibleInstitution() != null)
					selected.setResponsibleInstitution(inst);
				else
					selected.setInstitution(inst);
			}
			String name = firstNonBlank(readString(inst, "getName"), readString(inst, "getDesignation"), readString(inst, "getDescription"),
					readString(inst, "getCode"));
			return name != null ? name : "—";
		} catch (Exception e)
		{
			return "—";
		}
	}

	private String readString(Object obj, String getter)
	{
		try
		{
			Object v = obj.getClass().getMethod(getter).invoke(obj);
			if (v == null)
				return null;
			String s = String.valueOf(v).trim();
			return s.isEmpty() ? null : s;
		} catch (Exception e)
		{
			return null;
		}
	}

	private String firstNonBlank(String... values)
	{
		for (String v : values)
		{
			if (v != null && !v.isBlank())
				return v;
		}
		return null;
	}

	public List<ProgramEntity> getItems()
	{
		if (items == null)
		{
			items = service.findAll();
		}
		return items;
	}

	public List<PillarEntity> getPillars()
	{
		// SEM CACHE - vai sempre buscar à BD, senão o pilar inactivado continua a
		// aparecer até ao logout
		return pillarService.findAll();
	}

	public List<InstitutionEntity> getInstitutions()
	{
		// SEM CACHE - mesmo motivo
		return institutionService.findAll();
	}

	public void load()
	{
		if (id != null)
		{
			selected = service.findById(id).orElse(new ProgramEntity());
		} else
		{
			selected = new ProgramEntity();
		}

		pendingSpecificObjectives = new ArrayList<>();
		newSpecificObjective = null;

		// NOVA ABORDAGEM - repõe o estado ao abrir novo / editar
		institutionType = "PUBLIC";
		selectedCentralUnitId = null;
		customInstitutionCode = null;
		customInstitutionDescription = null;
		if (selected != null && selected.getId() != null)
		{
			InstitutionEntity inst = currentInstitution();
			if (inst != null)
			{
				try
				{
					inst = (InstitutionEntity) org.hibernate.Hibernate.unproxy(inst);
					if (inst.getId() != null)
						inst = institutionService.findById(inst.getId()).orElse(inst);
				} catch (Exception e)
				{
					// mantém a instância que veio no programa
				}
				Boolean isPublic = readPublicFlag(inst);
				if (Boolean.FALSE.equals(isPublic))
				{
					// Veio uma privada: mostra os campos digitáveis
					institutionType = "PRIVATE";
					customInstitutionCode = readString(inst, "getCode");
					customInstitutionDescription = firstNonBlank(readString(inst, "getDescription"), readString(inst, "getName"));
				} else
				{
					// Pública: pré-selecciona a Unidade Central dela
					institutionType = "PUBLIC";
					Object central = getCentralUnitOf(inst);
					if (central != null)
						selectedCentralUnitId = readLong(central, "getId");
				}
			}
			for (ProgramSpecificObjectiveEntity e : programSpecificObjectiveService.findByProgramId(selected.getId()))
			{
				pendingSpecificObjectives.add(e.getDescription());
			}
		}
	}

	public void onRowDblSelect(org.primefaces.event.SelectEvent<ProgramEntity> event) throws java.io.IOException
	{
		ProgramEntity p = event.getObject();
		if (p != null && p.getId() != null)
		{
			FacesContext.getCurrentInstance().getExternalContext().redirect("programs-include.xhtml?id=" + p.getId());
		}
	}

	public String save()
	{
		if (selected.getPillar() == null)
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Cada programa deve estar associado a um pilar."));
			return null;
		}

		// NOVA ABORDAGEM - validação por tipo
		if ("PRIVATE".equals(institutionType))
		{
			if (customInstitutionCode == null || customInstitutionCode.isBlank())
			{
				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Digita o código da instituição (entidade privada)."));
				return null;
			}
			if (customInstitutionDescription == null || customInstitutionDescription.isBlank())
			{
				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Digita a descrição da instituição (entidade privada)."));
				return null;
			}
			// Instituição privada digitada: monta em memória e associa ao programa
			InstitutionEntity custom = currentInstitution();
			if (custom == null || custom.getId() != null)
				custom = new InstitutionEntity();
			setStringField(custom, "setCode", customInstitutionCode.trim().toUpperCase());
			if (!setStringField(custom, "setDescription", customInstitutionDescription.trim()))
				setStringField(custom, "setName", customInstitutionDescription.trim());
			setStringField(custom, "setName", customInstitutionDescription.trim());
			setStringField(custom, "setStatus", "ACTIVE");
			selected.setInstitution(custom);
			selected.setResponsibleInstitution(custom);
		} else
		{
			if (selectedCentralUnitId == null)
			{
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Selecione a Unidade Central."));
				return null;
			}
			if (selected.getInstitution() == null && selected.getResponsibleInstitution() == null)
			{
				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Cada programa deve estar associado a uma instituição."));
				return null;
			}
		}

		if (selected.getCode() != null)
		{
			selected.setCode(selected.getCode().trim().toUpperCase());
		}
		if (selected.getCode() == null || !selected.getCode().matches("^[A-Z]{3}(0[1-9]|[1-9][0-9])$"))
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro",
					"Código inválido. Use o formato ###NN: 3 letras maiúsculas + números de 01 a 99. Ex: ABC12"));
			return null;
		}

		if (selected.getId() == null)
		{
			if (selected.getCreated_by_id() == null)
			{
				selected.setCreated_by_id(1L);
			}
			if (selected.getCreated_at() == null)
			{
				selected.setCreated_at(java.time.LocalDateTime.now());
			}
			if (selected.getStatus() == null)
			{
				selected.setStatus("ACTIVE");
			}
		} else
		{
			selected.setUpdatedAt(java.time.LocalDateTime.now());
		}

		service.save(selected);
		saveSpecificObjectives();
		items = null;
		return "/pages/planning/programs?faces-redirect=true";
	}

	private void saveSpecificObjectives()
	{
		if (selected == null || selected.getId() == null)
		{
			return;
		}
		for (ProgramSpecificObjectiveEntity old : programSpecificObjectiveService.findByProgramId(selected.getId()))
		{
			programSpecificObjectiveService.delete(old.getId());
		}
		for (String desc : pendingSpecificObjectives)
		{
			ProgramSpecificObjectiveEntity e = new ProgramSpecificObjectiveEntity();
			e.setProgram(selected);
			e.setDescription(desc);
			e.setYear(java.time.OffsetDateTime.now().getYear());
			e.setStatus("ACTIVE");
			e.setCreatedAt(java.time.OffsetDateTime.now());
			programSpecificObjectiveService.save(e);
		}
		pendingSpecificObjectives.clear();
		newSpecificObjective = null;
	}

	public String getStartDateFormatted()
	{
		if (selected == null || selected.getStart_date() == null)
		{
			return "";
		}
		return selected.getStart_date().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
	}

	public String getEndDateFormatted()
	{
		if (selected == null || selected.getEnd_date() == null)
		{
			return "";
		}
		return selected.getEnd_date().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
	}

	public void goToIndicators() throws java.io.IOException
	{
		if (selected == null || selected.getId() == null)
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_WARN, "Atenção", "Clica primeiro numa linha para selecionar um programa."));
			return;
		}
		FacesContext.getCurrentInstance().getExternalContext().redirect("program-product-indicator.xhtml?programId=" + selected.getId());
	}

	public void goToObjectives() throws java.io.IOException
	{
		if (selected == null || selected.getId() == null)
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_WARN, "Atenção", "Clica primeiro numa linha para selecionar um programa."));
			return;
		}
		FacesContext.getCurrentInstance().getExternalContext().redirect("program-specific-objectives.xhtml?programId=" + selected.getId());
	}

	public void toggleStatus(ProgramEntity p)
	{
		if ("ACTIVE".equals(p.getStatus()))
		{
			p.setStatus("INACTIVE");
		} else
		{
			p.setStatus("ACTIVE");
		}
		p.setUpdatedAt(java.time.LocalDateTime.now());
		service.save(p);
		items = null;
		FacesContext.getCurrentInstance().addMessage(null,
				new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "ACTIVE".equals(p.getStatus()) ? "Programa ativado." : "Programa inativado."));
	}

	public String saved()
	{
		if (selected.getPillar() == null)
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Cada programa deve estar associado a um pilar."));
			return null;
		}
		if (selected.getInstitution() == null && selected.getResponsibleInstitution() == null)
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Cada programa deve estar associado a uma instituição."));
			return null;
		}

		service.save(selected);
		saveSpecificObjectives();
		items = null;
		return "/pages/planning/programs?faces-redirect=true";
	}

	public void delete(Long id)
	{
		if (id != null)
		{
			for (ProgramSpecificObjectiveEntity e : programSpecificObjectiveService.findByProgramId(id))
			{
				programSpecificObjectiveService.delete(e.getId());
			}
		}
		service.deleteById(id);
		items = null;
	}

	public void addSpecificObjective()
	{
		if (newSpecificObjective == null || newSpecificObjective.trim().isEmpty())
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_WARN, "Atenção", "Escreve o objectivo específico antes de adicionar."));
			return;
		}
		pendingSpecificObjectives.add(newSpecificObjective.trim());
		newSpecificObjective = null;
	}

	public void removeSpecificObjective(String objective)
	{
		pendingSpecificObjectives.remove(objective);
	}

	public long getActiveCount()
	{
		return getItems().stream().filter(p -> "ACTIVE".equals(p.getStatus())).count();
	}

	public List<PillarEntity> getActivePillars()
	{
		return getPillars().stream().filter(p -> "ACTIVE".equals(p.getStatus())).toList();
	}

	public List<InstitutionEntity> getActiveInstitutions()
	{
		return getInstitutions().stream().filter(i -> "ACTIVE".equals(i.getStatus())).toList();
	}

	public long getInactiveCount()
	{
		return getItems().size() - getActiveCount();
	}

	public long getTotalCount()
	{
		return getItems().size();
	}

	public ProgramEntity getSelected()
	{
		return selected;
	}

	public void setSelected(ProgramEntity selected)
	{
		this.selected = selected;
	}

	public Long getId()
	{
		return id;
	}

	public void setId(Long id)
	{
		this.id = id;
	}

	public String getNewSpecificObjective()
	{
		return newSpecificObjective;
	}

	public void setNewSpecificObjective(String newSpecificObjective)
	{
		this.newSpecificObjective = newSpecificObjective;
	}

	public List<String> getPendingSpecificObjectives()
	{
		return pendingSpecificObjectives;
	}

	public void setPendingSpecificObjectives(List<String> pendingSpecificObjectives)
	{
		this.pendingSpecificObjectives = pendingSpecificObjectives;
	}

	public Long getViewProgramId()
	{
		return viewProgramId;
	}

	public void setViewProgramId(Long viewProgramId)
	{
		this.viewProgramId = viewProgramId;
	}

	public List<ProgramProductIndicatorEntity> getViewProductIndicators()
	{
		return viewProductIndicators;
	}

	public void setViewProductIndicators(List<ProgramProductIndicatorEntity> viewProductIndicators)
	{
		this.viewProductIndicators = viewProductIndicators;
	}

	public List<ProgramSpecificObjectiveEntity> getViewSpecificObjectives()
	{
		return viewSpecificObjectives;
	}

	public void setViewSpecificObjectives(List<ProgramSpecificObjectiveEntity> viewSpecificObjectives)
	{
		this.viewSpecificObjectives = viewSpecificObjectives;
	}
}