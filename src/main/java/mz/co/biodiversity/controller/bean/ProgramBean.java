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
	private Long selectedCentralUnitId;
	private Long viewProgramId;
	private List<ProgramResultIndicatorEntity> viewProductIndicators = new ArrayList<>();
	private List<ProgramSpecificObjectiveEntity> viewSpecificObjectives = new ArrayList<>();

	@Autowired
	private IUserAccountService userAccountService;

	@Autowired
	private LoggedUserBean loggedUserBean;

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

	// ===== FILTRO POR INSTITUIÇÃO =====
	private boolean isAdmin()
	{
		if (loggedUserBean == null)
			return false;

		// REGRA DE OURO:
		// Editor Institucional NUNCA vê tudo, nem mesmo se for da 35A000141
		if (loggedUserBean.isEditorInstitucional())
			return false;

		String role = loggedUserBean.getLoggedRoleCode();
		if (role != null)
		{
			role = role.trim().toUpperCase();

			if ("EDITOR_INSTITUCIONAL".equals(role))
				return false;

			// Só Administrador vê todos os programas
			if (role.equals("ADMINISTRADOR") || role.equals("ADMIN"))
				return true;
		}

		// Se não tem perfil de Administrador, não vê tudo
		// mesmo pertencendo à 35A000141
		return false;
	}

	private Long getMyInstitutionId()
	{
		return loggedUserBean != null ? loggedUserBean.getInstitutionId() : null;
	}

	private Long getProgramInstitutionId(ProgramEntity p)
	{
		if (p == null)
			return null;
		InstitutionEntity inst = p.getResponsibleInstitution();
		if (inst == null)
			inst = p.getInstitution();
		if (inst == null)
			return null;
		try
		{
			inst = (InstitutionEntity) org.hibernate.Hibernate.unproxy(inst);
		} catch (Exception e)
		{
		}
		return inst.getId();
	}

	private boolean belongsToMyInstitution(ProgramEntity p)
	{
		if (isAdmin())
			return true;
		Long myId = getMyInstitutionId();
		if (myId == null)
			return false;
		return myId.equals(getProgramInstitutionId(p));
	}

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

	public List<CentralUnitOption> getCentralUnits()
	{
		Map<Long, CentralUnitOption> map = new LinkedHashMap<>();
		for (InstitutionEntity inst : getActiveInstitutions())
		{
			Object central = getCentralUnitOf(inst);
			if (central == null)
				continue;
			Long centralId = readLong(central, "getId");
			if (centralId == null || map.containsKey(centralId))
				continue;
			map.put(centralId, new CentralUnitOption(centralId, readString(central, "getCode"),
					firstNonBlank(readString(central, "getDescription"), readString(central, "getName"), readString(central, "getDesignation"))));
		}
		return new ArrayList<>(map.values());
	}

	public List<InstitutionEntity> getFilteredInstitutionss()
	{
		if (selectedCentralUnitId == null)
			return new ArrayList<>();
		List<InstitutionEntity> result = new ArrayList<>();
		for (InstitutionEntity inst : getActiveInstitutions())
		{
			Object central = getCentralUnitOf(inst);
			if (central != null && selectedCentralUnitId.equals(readLong(central, "getId")))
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

	private Object getCentralUnitOf(InstitutionEntity inst)
	{
		if (inst == null)
			return null;
		Object c = getObject(inst, "getMainUnit");
		if (c != null)
			return c;
		c = getObject(inst, "getCentralUnit");
		if (c != null)
			return c;
		c = getObject(inst, "getMain_unit");
		if (c != null)
			return c;
		return getObject(inst, "getUnidadeCentral");
	}

	private Object getObject(Object o, String g)
	{
		try
		{
			return o.getClass().getMethod(g).invoke(o);
		} catch (Exception e)
		{
			return null;
		}
	}

	private Long readLong(Object o, String g)
	{
		try
		{
			Object v = o.getClass().getMethod(g).invoke(o);
			return v instanceof Number ? ((Number) v).longValue() : null;
		} catch (Exception e)
		{
			return null;
		}
	}

	private String readString(Object o, String g)
	{
		try
		{
			Object v = o.getClass().getMethod(g).invoke(o);
			if (v == null)
				return null;
			String s = String.valueOf(v).trim();
			return s.isEmpty() ? null : s;
		} catch (Exception e)
		{
			return null;
		}
	}

	private String firstNonBlank(String... vs)
	{
		for (String v : vs)
			if (v != null && !v.isBlank())
				return v;
		return null;
	}

	public Long getSelectedCentralUnitId()
	{
		return selectedCentralUnitId;
	}

	public void setSelectedCentralUnitId(Long v)
	{
		this.selectedCentralUnitId = v;
	}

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
		if (selected == null || selected.getId() == null || !belongsToMyInstitution(selected))
		{
			selected = new ProgramEntity();
			viewProductIndicators = new ArrayList<>();
			viewSpecificObjectives = new ArrayList<>();
			if (!isAdmin())
				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Acesso negado", "Este programa não pertence à sua instituição."));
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
			PillarEntity pillar = (PillarEntity) org.hibernate.Hibernate.unproxy(selected.getPillar());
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
			return desc != null ? desc : (code != null ? code : "—");
		} catch (Exception e)
		{
			return "—";
		}
	}

	public String formatDate(java.time.LocalDate date)
	{
		return date == null ? "" : date.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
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
			List<ProgramEntity> all = programService.findAll();
			if (all == null)
				all = new ArrayList<>();
			// AQUI ESTÁ O FILTRO PRINCIPAL
			items = isAdmin() ? all : all.stream().filter(this::belongsToMyInstitution).toList();
		}
		return items;
	}

	public List<PillarEntity> getPillars()
	{
		return pillarService.findAll();
	}

	public List<InstitutionEntity> getInstitutions()
	{
		List<InstitutionEntity> all = institutionService.findAll();
		if (isAdmin())
			return all;
		Long myId = getMyInstitutionId();
		if (myId == null)
			return new ArrayList<>();
		return all.stream().filter(i -> myId.equals(i.getId())).toList();
	}

	public void load()
	{
		if (id != null)
			selected = programService.findById(id).orElse(new ProgramEntity());
		else
			selected = new ProgramEntity();

		// bloqueia edição de programa de outra instituição
		if (selected.getId() != null && !belongsToMyInstitution(selected))
		{
			selected = new ProgramEntity();
			id = null;
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Acesso negado", "Este programa não pertence à sua instituição."));
		}
		// novo programa: já nasce com a instituição do logado
		if (selected.getId() == null && !isAdmin() && getMyInstitutionId() != null)
		{
			InstitutionEntity mine = institutionService.findById(getMyInstitutionId()).orElse(null);
			if (mine != null)
			{
				selected.setInstitution(mine);
				selected.setResponsibleInstitution(mine);
			}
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
				}
				Object central = getCentralUnitOf(inst);
				if (central != null)
					selectedCentralUnitId = readLong(central, "getId");
				if (selected.getInstitution() == null)
					selected.setInstitution(inst);
			}
			for (ProgramSpecificObjectiveEntity e : programSpecificObjectiveService.findByProgramId(selected.getId()))
				pendingSpecificObjectives.add(e.getDescription());
		}
	}

	public void onRowDblSelect(org.primefaces.event.SelectEvent<ProgramEntity> event) throws java.io.IOException
	{
		ProgramEntity p = event.getObject();
		if (p != null && p.getId() != null && belongsToMyInstitution(p))
			FacesContext.getCurrentInstance().getExternalContext().redirect("programs-include.xhtml?id=" + p.getId());
	}

	public String save()
	{
		// força a instituição do logado
		if (!isAdmin())
		{
			if (getMyInstitutionId() == null)
			{
				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Utilizador sem instituição associada."));
				return null;
			}
			InstitutionEntity mine = institutionService.findById(getMyInstitutionId()).orElse(null);
			selected.setInstitution(mine);
			selected.setResponsibleInstitution(mine);
		}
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
		selected.setResponsibleInstitution(selected.getInstitution());
		if (selected.getCode() != null)
			selected.setCode(selected.getCode().trim().toUpperCase());
		if (selected.getCode() == null || !selected.getCode().matches("^[A-Z]{3}(0[1-9]|[1-9][0-9])$"))
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro",
					"Código inválido. Use o formato ###NN: 3 letras maiúsculas + números de 01 a 99. Ex: ABC12"));
			return null;
		}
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
				selected.setCreated_by_id(getCurrentUserId());
			if (selected.getCreated_at() == null)
				selected.setCreated_at(java.time.LocalDateTime.now());
			if (selected.getStatus() == null)
				selected.setStatus("ACTIVE");
		} else
			selected.setUpdatedAt(java.time.LocalDateTime.now());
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
			return;
		for (ProgramSpecificObjectiveEntity old : programSpecificObjectiveService.findByProgramId(selected.getId()))
			programSpecificObjectiveService.delete(old.getId());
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
		return selected == null || selected.getStart_date() == null ? ""
				: selected.getStart_date().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
	}

	public String getEndDateFormatted()
	{
		return selected == null || selected.getEnd_date() == null ? ""
				: selected.getEnd_date().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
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
		if (!belongsToMyInstitution(p))
			return;
		p.setStatus("ACTIVE".equals(p.getStatus()) ? "INACTIVE" : "ACTIVE");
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
			ProgramEntity p = programService.findById(id).orElse(null);
			if (p != null && !belongsToMyInstitution(p))
				return;
			for (ProgramSpecificObjectiveEntity e : programSpecificObjectiveService.findByProgramId(id))
				programSpecificObjectiveService.delete(e.getId());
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

	public void removeSpecificObjective(String o)
	{
		pendingSpecificObjectives.remove(o);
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

	public void setSelected(ProgramEntity s)
	{
		this.selected = s;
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

	public void setNewSpecificObjective(String v)
	{
		this.newSpecificObjective = v;
	}

	public List<String> getPendingSpecificObjectives()
	{
		return pendingSpecificObjectives;
	}

	public void setPendingSpecificObjectives(List<String> v)
	{
		this.pendingSpecificObjectives = v;
	}

	public Long getViewProgramId()
	{
		return viewProgramId;
	}

	public void setViewProgramId(Long v)
	{
		this.viewProgramId = v;
	}

	public List<ProgramResultIndicatorEntity> getViewProductIndicators()
	{
		return viewProductIndicators;
	}

	public void setViewProductIndicators(List<ProgramResultIndicatorEntity> v)
	{
		this.viewProductIndicators = v;
	}

	public List<ProgramSpecificObjectiveEntity> getViewSpecificObjectives()
	{
		return viewSpecificObjectives;
	}

	public void setViewSpecificObjectives(List<ProgramSpecificObjectiveEntity> v)
	{
		this.viewSpecificObjectives = v;
	}
}