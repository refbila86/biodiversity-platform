package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.Year;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.primefaces.event.SelectEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ComponentSystemEvent;
import mz.co.biodiversity.model.entity.InstitutionEntity;
import mz.co.biodiversity.model.entity.ProgramEntity;
import mz.co.biodiversity.model.entity.SubprogramEntity;
import mz.co.biodiversity.model.entity.SubprogramProductIndicatorEntity;
import mz.co.biodiversity.model.entity.SubprogramSpecificObjectiveEntity;
import mz.co.biodiversity.model.entity.SubprogramUnitEntity;
import mz.co.biodiversity.model.entity.UserAccountEntity;
import mz.co.biodiversity.model.enums.SubprogramTypeEnum;
import mz.co.biodiversity.service.IProgramService;
import mz.co.biodiversity.service.ISubprogramProductIndicatorService;
import mz.co.biodiversity.service.ISubprogramService;
import mz.co.biodiversity.service.ISubprogramSpecificObjectiveService;
import mz.co.biodiversity.service.ISubprogramUnitService;
import mz.co.biodiversity.service.IUserAccountService;

@Component
@Scope("session")
public class SubprogramBean implements Serializable
{
	private static final long serialVersionUID = 1L;

	@Autowired
	private ISubprogramService subprogramService;

	@Autowired
	private IProgramService programService;

	@Autowired
	private IUserAccountService userAccountService;

	@Autowired
	private ISubprogramSpecificObjectiveService subprogramSpecificObjectiveService;

	@Autowired
	private ISubprogramProductIndicatorService subprogramProductIndicatorService;

	@Autowired
	private ISubprogramUnitService subprogramUnitService;

	@Autowired
	private LoggedUserBean loggedUserBean;

	private List<SubprogramEntity> items;
	private List<ProgramEntity> programs;
	private SubprogramEntity selected;
	private Long id;

	private Long viewSubprogramId;

	private List<SubprogramSpecificObjectiveEntity> viewSpecificObjectives = new ArrayList<>();
	private List<SubprogramProductIndicatorEntity> viewProductIndicators = new ArrayList<>();
	private List<SubprogramUnitEntity> viewSubprogramUnits = new ArrayList<>();

	private LocalDate programStartDate;
	private LocalDate programEndDate;

	private String subprogramCodeSuffix;

	private Integer currentYear;

	private Long selectedProgramId;

	// =====================================================
	// AUTORIZAÇÃO — regra central, no LoggedUserBean
	// =====================================================

	// Administrador da 35A000141 vê tudo e de todos.
	// Editor da 35A000141 e os demais vêem só deles.
	private boolean isAdmin()
	{
		return loggedUserBean != null && loggedUserBean.isLoggedAdmin();
	}

	private Long getMyInstitutionId()
	{
		return loggedUserBean != null ? loggedUserBean.getInstitutionId() : null;
	}

	// Instituição do programa. Não há getInstitution_id() no ProgramEntity
	private Long getProgramInstitutionId(ProgramEntity program)
	{
		if (program == null)
			return null;
		InstitutionEntity inst = program.getResponsibleInstitution();
		if (inst == null)
			inst = program.getInstitution();
		if (inst == null)
			return null;
		try
		{
			inst = (InstitutionEntity) org.hibernate.Hibernate.unproxy(inst);
		} catch (Exception ignored)
		{
		}
		return inst.getId();
	}

	// Programa pertence à minha instituição?
	private boolean programBelongsToMe(ProgramEntity program)
	{
		if (program == null)
			return false;
		if (isAdmin())
			return true;
		Long myId = getMyInstitutionId();
		return myId != null && myId.equals(getProgramInstitutionId(program));
	}

	// Subprograma herda a instituição do Programa
	private boolean belongsToMyInstitution(SubprogramEntity subprogram)
	{
		if (subprogram == null)
			return false;
		return programBelongsToMe(subprogram.getProgram());
	}

	private List<SubprogramEntity> filterItems(List<SubprogramEntity> all)
	{
		if (all == null)
			return new ArrayList<>();
		if (isAdmin())
			return all;
		return all.stream().filter(this::belongsToMyInstitution).toList();
	}

	private List<ProgramEntity> filterPrograms(List<ProgramEntity> all)
	{
		if (all == null)
			return new ArrayList<>();
		if (isAdmin())
			return new ArrayList<>(all);
		return all.stream().filter(this::programBelongsToMe).toList();
	}

	@PostConstruct
	public void init()
	{
		currentYear = Year.now().getValue();
		load();
	}

	public void load()
	{
		if (currentYear == null)
			currentYear = Year.now().getValue();

		items = filterItems(subprogramService.findAll(currentYear));
		programs = filterPrograms(programService.findOnlyActive());
	}

	// ================= VISUALIZAR =================

	public void initView(ComponentSystemEvent event)
	{
		if (viewSubprogramId == null)
		{
			String param = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap().get("subprogramId");
			if (param != null && !param.isBlank())
			{
				try
				{
					viewSubprogramId = Long.valueOf(param);
				} catch (NumberFormatException e)
				{
					viewSubprogramId = null;
				}
			}
		}
		if (viewSubprogramId == null)
			return;

		selected = subprogramService.findById(viewSubprogramId);
		if (selected == null || selected.getId() == null || !belongsToMyInstitution(selected))
		{
			selected = null;
			viewProductIndicators = new ArrayList<>();
			viewSpecificObjectives = new ArrayList<>();
			viewSubprogramUnits = new ArrayList<>();
			return;
		}

		if (selected.getProgram() != null)
			loadProgramValidity();

		viewProductIndicators = subprogramProductIndicatorService.findBySubprogram(viewSubprogramId);
		if (viewProductIndicators == null)
			viewProductIndicators = new ArrayList<>();

		viewSpecificObjectives = subprogramSpecificObjectiveService.findBySubprogram(viewSubprogramId);
		if (viewSpecificObjectives == null)
			viewSpecificObjectives = new ArrayList<>();

		loadViewSubprogramUnits();
	}

	private void loadViewSubprogramUnits()
	{
		viewSubprogramUnits = new ArrayList<>();
		if (viewSubprogramId == null)
			return;

		List<SubprogramUnitEntity> list = subprogramUnitService.findBySubprogramId(viewSubprogramId);
		if (list != null)
			viewSubprogramUnits = new ArrayList<>(list);
	}

	public List<SubprogramUnitEntity> getViewSubprogramUnits()
	{
		return viewSubprogramUnits;
	}

	public String goToUnits()
	{
		if (selected == null || selected.getId() == null || !belongsToMyInstitution(selected))
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_WARN, "Atenção", "Clica primeiro numa linha para selecionar um subprograma."));
			return null;
		}
		return "/pages/planning/subprogram-units?subprogramId=" + selected.getId() + "&faces-redirect=true";
	}

	public String goToView(SubprogramEntity item)
	{
		if (item == null || item.getId() == null || !belongsToMyInstitution(item))
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_WARN, "Atenção", "Clica primeiro numa linha para selecionar um subprograma."));
			return null;
		}
		return "/pages/planning/subprograms-view?subprogramId=" + item.getId() + "&faces-redirect=true";
	}

	public String goBackFromView()
	{
		viewSubprogramId = null;
		viewProductIndicators = new ArrayList<>();
		viewSpecificObjectives = new ArrayList<>();
		viewSubprogramUnits = new ArrayList<>();
		selected = null;
		load();
		return "/pages/planning/subprograms?faces-redirect=true";
	}

	public String loadSelected()
	{
		if (id != null)
		{
			selected = subprogramService.findById(id);
			if (selected == null || !belongsToMyInstitution(selected))
				selected = new SubprogramEntity();
		} else
		{
			selected = new SubprogramEntity();
			selected.setActive(true);
			programStartDate = null;
			programEndDate = null;
			subprogramCodeSuffix = null;
			selectedProgramId = null;
		}

		programs = filterPrograms(programService.findOnlyActive());

		if (selected != null && selected.getProgram() != null && selected.getProgram().getId() != null)
		{
			selectedProgramId = selected.getProgram().getId();
			boolean jaEsta = programs.stream().anyMatch(p -> p.getId() != null && p.getId().equals(selected.getProgram().getId()));
			if (!jaEsta)
				programs.add(selected.getProgram());
		} else
		{
			selectedProgramId = null;
		}

		if (selected != null && selected.getProgram() != null)
		{
			loadProgramValidity();
			extractSuffixFromFullCode();
		}

		return null;
	}

	private void extractSuffixFromFullCode()
	{
		subprogramCodeSuffix = null;
		if (selected == null || selected.getCode() == null || selected.getCode().isBlank())
			return;
		String full = selected.getCode().trim().toUpperCase();
		String programCode = selected.getProgram() != null && selected.getProgram().getCode() != null
				? selected.getProgram().getCode().trim().toUpperCase() : "";
		if (!programCode.isBlank() && full.startsWith(programCode) && full.length() > programCode.length())
		{
			subprogramCodeSuffix = full.substring(programCode.length());
		} else if (full.length() == 2)
		{
			subprogramCodeSuffix = full;
		} else if (full.length() > 2)
		{
			subprogramCodeSuffix = full.substring(full.length() - 2);
		}
	}

	public void loadProgramValidity()
	{
		programStartDate = null;
		programEndDate = null;
		if (selected == null || selected.getProgram() == null || selected.getProgram().getId() == null)
			return;
		ProgramEntity prog = programService.findById(selected.getProgram().getId()).orElse(null);
		if (prog == null)
			return;
		selected.setProgram(prog);
		programStartDate = prog.getStart_date();
		programEndDate = prog.getEnd_date();
	}

	public void onProgramChange()
	{
		if (selectedProgramId != null)
		{
			ProgramEntity prog = programService.findById(selectedProgramId).orElse(null);
			if (prog != null && programBelongsToMe(prog))
			{
				if (selected == null)
					selected = new SubprogramEntity();
				selected.setProgram(prog);
			} else
			{
				selectedProgramId = null;
				if (selected != null)
					selected.setProgram(null);
			}
		} else
		{
			if (selected != null)
				selected.setProgram(null);
		}
		loadProgramValidity();
		if (selected != null)
		{
			selected.setStartDate(programStartDate);
			selected.setEndDate(programEndDate);
		}
		subprogramCodeSuffix = null;
	}

	public String getProgramPeriodLabel()
	{
		if (programStartDate == null || programEndDate == null)
			return "";
		return formatDate(programStartDate) + " até " + formatDate(programEndDate);
	}

	public String getProgramCodePrefix()
	{
		if (selected == null || selected.getProgram() == null || selected.getProgram().getCode() == null)
			return "";
		return selected.getProgram().getCode().trim().toUpperCase();
	}

	public String getFullCodePreview()
	{
		String prefix = getProgramCodePrefix();
		if (prefix.isBlank())
			return subprogramCodeSuffix != null ? subprogramCodeSuffix : "";
		if (subprogramCodeSuffix == null || subprogramCodeSuffix.isBlank())
			return prefix;
		return prefix + subprogramCodeSuffix.trim();
	}

	public void prepareNew()
	{
		selected = new SubprogramEntity();
		selected.setActive(true);
		selectedProgramId = null;
		programStartDate = null;
		programEndDate = null;
		subprogramCodeSuffix = null;
		programs = filterPrograms(programService.findOnlyActive());
	}

	public void prepareEdit(SubprogramEntity item)
	{
		if (item == null || item.getId() == null)
			return;

		SubprogramEntity found = subprogramService.findById(item.getId());
		if (found == null || !belongsToMyInstitution(found))
			return;

		selected = found;
		if (selected.getProgram() != null)
		{
			selectedProgramId = selected.getProgram().getId();
			loadProgramValidity();
			extractSuffixFromFullCode();
		}
	}

	public String save()
	{
		// Editar subprograma de outra instituição: bloqueia pelo registo da base,
		// antes de trocar o programa
		if (selected != null && selected.getId() != null)
		{
			SubprogramEntity existing = subprogramService.findById(selected.getId());
			if (existing == null || !belongsToMyInstitution(existing))
			{
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
						"Acesso negado", "Este subprograma não pertence à sua instituição."));
				return null;
			}
		}

		if (selectedProgramId != null)
		{
			ProgramEntity prog = programService.findById(selectedProgramId).orElse(null);
			if (selected == null)
				selected = new SubprogramEntity();
			selected.setProgram(prog);
		} else
		{
			if (selected != null)
				selected.setProgram(null);
		}

		if (selected == null || selected.getProgram() == null)
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Cada subprograma deve estar associado a um programa."));
			return null;
		}

		// Não pode criar/editar subprograma em programa de outra instituição
		if (!programBelongsToMe(selected.getProgram()))
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Este programa não pertence à sua instituição."));
			return null;
		}

		if (selected.getSubprogramType() == null)
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Selecione o tipo de subprograma."));
			return null;
		}

		if (subprogramCodeSuffix != null)
			subprogramCodeSuffix = subprogramCodeSuffix.trim();

		if (subprogramCodeSuffix == null || !subprogramCodeSuffix.matches("^(0[1-9]|[1-9][0-9])$"))
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro",
					"Código inválido. Digita só 2 números de 01 a 99. Ex: 01 — o código completo fica AGR0101."));
			return null;
		}

		String prefix = getProgramCodePrefix();
		selected.setCode(prefix + subprogramCodeSuffix);

		boolean codigoDuplicado = subprogramService.findAll(currentYear).stream().anyMatch(s -> s.getCode() != null
				&& s.getCode().trim().equalsIgnoreCase(selected.getCode())
				&& (s.getId() == null || !s.getId().equals(selected.getId())));
		if (codigoDuplicado)
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro",
					"Já existe um subprograma com o código " + selected.getCode() + ". Escolhe outro número."));
			return null;
		}

		if (programStartDate != null && selected.getStartDate() != null && selected.getStartDate().isBefore(programStartDate))
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro",
					"A data de início do subprograma não pode ser antes de " + formatDate(programStartDate) + " (início do programa)."));
			return null;
		}
		if (programEndDate != null && selected.getEndDate() != null && selected.getEndDate().isAfter(programEndDate))
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro",
					"A data de fim do subprograma não pode ser depois de " + formatDate(programEndDate) + " (fim do programa)."));
			return null;
		}
		if (selected.getStartDate() != null && selected.getEndDate() != null && selected.getEndDate().isBefore(selected.getStartDate()))
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "A data de fim não pode ser antes da data de início."));
			return null;
		}

		try
		{
			if (selected.getStatus() == null)
				selected.setStatus("ACTIVE");
			if (selected.getCreatedById() == null)
				selected.setCreatedById(getCurrentUserId());
			selected.setYear(getCurrentYear());
			subprogramService.save(selected);
			load();
			return "/pages/planning/subprograms?faces-redirect=true";
		} catch (Exception e)
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Erro ao guardar subprograma: " + e.getMessage()));
			return null;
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

	public void delete(Long id)
	{
		try
		{
			SubprogramEntity found = id != null ? subprogramService.findById(id) : null;
			if (found == null || !belongsToMyInstitution(found))
				return;

			subprogramService.delete(id);
			load();
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Subprograma eliminado com sucesso."));
		} catch (Exception e)
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Erro ao eliminar subprograma: " + e.getMessage()));
		}
	}

	public long getTotalCount()
	{
		List<SubprogramEntity> list = getItems();
		return list == null ? 0 : list.size();
	}

	public long getActiveCount()
	{
		List<SubprogramEntity> list = getItems();
		if (list == null)
			return 0;
		return list.stream().filter(i -> Boolean.TRUE.equals(i.getActive())).count();
	}

	public long getInactiveCount()
	{
		List<SubprogramEntity> list = getItems();
		if (list == null)
			return 0;
		return list.stream().filter(i -> !Boolean.TRUE.equals(i.getActive())).count();
	}

	public String formatDate(LocalDate date)
	{
		return date == null ? "—" : date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
	}

	public void onRowDblSelect(SelectEvent<SubprogramEntity> event) throws java.io.IOException
	{
		SubprogramEntity s = event.getObject();
		if (s != null && s.getId() != null && belongsToMyInstitution(s))
			FacesContext.getCurrentInstance().getExternalContext().redirect("subprogram-include.xhtml?id=" + s.getId());
	}

	public void toggleStatus(SubprogramEntity item)
	{
		if (item == null || !belongsToMyInstitution(item))
			return;

		item.setStatus("ACTIVE".equals(item.getStatus()) ? "INACTIVE" : "ACTIVE");
		subprogramService.save(item);
		load();
	}

	public String goToIndicators()
	{
		if (selected == null || selected.getId() == null || !belongsToMyInstitution(selected))
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_WARN, "Atenção", "Clica primeiro numa linha para selecionar um subprograma."));
			return null;
		}
		return "/pages/planning/subprogram-product-indicator?subprogramId=" + selected.getId() + "&faces-redirect=true";
	}

	public String goToObjectives()
	{
		if (selected == null || selected.getId() == null || !belongsToMyInstitution(selected))
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_WARN, "Atenção", "Clica primeiro numa linha para selecionar um subprograma."));
			return null;
		}
		return "/pages/planning/subprogram-specific-objectives?subprogramId=" + selected.getId() + "&faces-redirect=true";
	}

	public SubprogramTypeEnum[] getSubprogramTypes()
	{
		return SubprogramTypeEnum.values();
	}

	public int getCurrentYear()
	{
		return Year.now().getValue();
	}

	public List<SubprogramEntity> getItems()
	{
		if (items == null)
		{
			if (currentYear == null)
				currentYear = Year.now().getValue();
			items = filterItems(subprogramService.findAll(currentYear));
		}
		return items;
	}

	public void setItems(List<SubprogramEntity> items) { this.items = items; }

	public List<ProgramEntity> getPrograms()
	{
		if (programs == null)
			programs = filterPrograms(programService.findOnlyActive());
		return programs;
	}

	public void setPrograms(List<ProgramEntity> programs) { this.programs = programs; }
	public SubprogramEntity getSelected() { return selected; }
	public void setSelected(SubprogramEntity selected) { this.selected = selected; }
	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public Long getViewSubprogramId() { return viewSubprogramId; }
	public void setViewSubprogramId(Long viewSubprogramId) { this.viewSubprogramId = viewSubprogramId; }
	public List<SubprogramSpecificObjectiveEntity> getViewSpecificObjectives() { return viewSpecificObjectives; }
	public void setViewSpecificObjectives(List<SubprogramSpecificObjectiveEntity> viewSpecificObjectives) { this.viewSpecificObjectives = viewSpecificObjectives; }
	public List<SubprogramProductIndicatorEntity> getViewProductIndicators() { return viewProductIndicators; }
	public void setViewProductIndicators(List<SubprogramProductIndicatorEntity> viewProductIndicators) { this.viewProductIndicators = viewProductIndicators; }
	public void setViewSubprogramUnits(List<SubprogramUnitEntity> viewSubprogramUnits) { this.viewSubprogramUnits = viewSubprogramUnits; }
	public LocalDate getProgramStartDate() { return programStartDate; }
	public void setProgramStartDate(LocalDate programStartDate) { this.programStartDate = programStartDate; }
	public LocalDate getProgramEndDate() { return programEndDate; }
	public void setProgramEndDate(LocalDate programEndDate) { this.programEndDate = programEndDate; }
	public String getSubprogramCodeSuffix() { return subprogramCodeSuffix; }
	public void setSubprogramCodeSuffix(String subprogramCodeSuffix) { this.subprogramCodeSuffix = subprogramCodeSuffix; }
	public Long getSelectedProgramId() { return selectedProgramId; }
	public void setSelectedProgramId(Long selectedProgramId) { this.selectedProgramId = selectedProgramId; }
}