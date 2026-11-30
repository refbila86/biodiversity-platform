package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.time.Year;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import mz.co.biodiversity.model.entity.InstitutionEntity;
import mz.co.biodiversity.model.entity.PillarEntity;
import mz.co.biodiversity.model.entity.ProgramEntity;
import mz.co.biodiversity.model.entity.ProgramResultIndicatorEntity;
import mz.co.biodiversity.model.entity.ProgramSpecificObjectiveEntity;
import mz.co.biodiversity.model.entity.UserAccountEntity;
import mz.co.biodiversity.service.IInstitutionService;
import mz.co.biodiversity.service.IPillarService;
import mz.co.biodiversity.service.IProgramResultIndicatorService;
import mz.co.biodiversity.service.IProgramService;
import mz.co.biodiversity.service.IProgramSpecificObjectiveService;
import mz.co.biodiversity.service.IUserAccountService;

@Component("programBean")
@Scope("session")
public class ProgramBean implements Serializable
{
	private static final long serialVersionUID = 1L;

	private final IProgramService programService;
	private final IPillarService pillarService;
	private final IInstitutionService institutionService;
	private final IProgramSpecificObjectiveService programSpecificObjectiveService;
	private final IProgramResultIndicatorService programProductIndicatorService;

	private List<ProgramEntity> items;

	private ProgramEntity selected = new ProgramEntity();
	private Long id;

	private String newSpecificObjective;
	private List<String> pendingSpecificObjectives = new ArrayList<>();

	// Unidade Central (filtro das instituições)
	private Long selectedCentralUnitId;

	// VIEW
	private Long viewProgramId;
	private List<ProgramResultIndicatorEntity> viewProductIndicators = new ArrayList<>();
	private List<ProgramSpecificObjectiveEntity> viewSpecificObjectives = new ArrayList<>();

	@Autowired
	private IUserAccountService userAccountService;

	public ProgramBean(IProgramService service, IPillarService pillarService, IInstitutionService institutionService,
			IProgramSpecificObjectiveService programSpecificObjectiveService, IProgramResultIndicatorService programProductIndicatorService)
	{
		this.programService = service;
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
	// Unidade Central
	// ------------------------------------------------------------------

	/** Opção da combo de Unidade Central, montada a partir das instituições. */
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

	private Long getCurrentUserId()
	{
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal()))
			return null;

		String login = auth.getName();
		UserAccountEntity user = userAccountService.findByEmail(login).orElse(null);
		if (user == null)
			user = userAccountService.findByUsername(login).orElse(null);
		return user != null ? user.getId() : null;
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

	/** Instituições activas que pertencem à Unidade Central seleccionada. */
	public List<InstitutionEntity> getFilteredInstitutionss()
	{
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
		return getObject(inst, "getUnidadeCentral");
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

	public Long getSelectedCentralUnitId()
	{
		return selectedCentralUnitId;
	}

	public void setSelectedCentralUnitId(Long selectedCentralUnitId)
	{
		this.selectedCentralUnitId = selectedCentralUnitId;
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

		selected = programService.findById(viewProgramId).orElse(new ProgramEntity());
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
			return "—";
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

	public List<ProgramEntity> getItems()
	{
		if (items == null)
		{
			items = programService.findAll();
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
			selected = programService.findById(id).orElse(new ProgramEntity());
		} else
		{
			selected = new ProgramEntity();
		}

		pendingSpecificObjectives = new ArrayList<>();
		newSpecificObjective = null;
		selectedCentralUnitId = null;

		if (selected != null && selected.getId() != null)
		{
			InstitutionEntity inst = selected.getInstitution();
			if (inst == null)
				inst = selected.getResponsibleInstitution();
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
				// pré-selecciona a Unidade Central da instituição
				Object central = getCentralUnitOf(inst);
				if (central != null)
					selectedCentralUnitId = readLong(central, "getId");
				// garante que a combo de instituição tem valor
				if (selected.getInstitution() == null)
					selected.setInstitution(inst);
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

		if (selected.getInstitution() == null)
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Cada programa deve estar associado a uma instituição."));
			return null;
		}
		// mantém as duas colunas sincronizadas
		selected.setResponsibleInstitution(selected.getInstitution());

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

		// Código tem de ser único (ignora o próprio registo ao editar)
		boolean codigoDuplicado = programService.findAll().stream().anyMatch(p -> p.getCode() != null && p.getCode().trim().equalsIgnoreCase(selected.getCode())
				&& (p.getId() == null || !p.getId().equals(selected.getId())));
		if (codigoDuplicado)
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro",
					"Já existe um programa com o código " + selected.getCode() + ". Escolhe outro código."));
			return null;
		}

		if (selected.getId() == null)
		{
			if (selected.getCreated_by_id() == null)
			{
				selected.setCreated_by_id(getCurrentUserId());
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
		selected.setYear(getCurrentYear());

		try
		{
			programService.save(selected);
			saveSpecificObjectives();
			items = null;
			return "/pages/planning/programs?faces-redirect=true";
		} catch (Exception e)
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Erro ao guardar programa: " + e.getMessage()));
			return null;
		}
	}

	public int getCurrentYear()
	{
		return Year.now().getValue();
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
		FacesContext.getCurrentInstance().getExternalContext().redirect("program-result-indicator.xhtml?programId=" + selected.getId());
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
		programService.save(p);
		items = null;
		FacesContext.getCurrentInstance().addMessage(null,
				new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "ACTIVE".equals(p.getStatus()) ? "Programa ativado." : "Programa inativado."));
	}

	public String saved()
	{
		return save();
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
		programService.deleteById(id);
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

	public List<ProgramResultIndicatorEntity> getViewProductIndicators()
	{
		return viewProductIndicators;
	}

	public void setViewProductIndicators(List<ProgramResultIndicatorEntity> viewProductIndicators)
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