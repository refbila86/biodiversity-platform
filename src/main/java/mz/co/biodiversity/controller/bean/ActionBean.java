package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import mz.co.biodiversity.model.entity.ActionBudgetEntity;
import mz.co.biodiversity.model.entity.ActionEntity;
import mz.co.biodiversity.model.entity.ActionPlannedEntity;
import mz.co.biodiversity.model.entity.ActionTargetEntity;
import mz.co.biodiversity.model.entity.FundingSourceEntity;
import mz.co.biodiversity.model.entity.InstitutionEntity;
import mz.co.biodiversity.model.entity.ProductIndicatorEntity;
import mz.co.biodiversity.model.entity.StrategicInstrumentEntity;
import mz.co.biodiversity.model.entity.SubprogramEntity;
import mz.co.biodiversity.model.entity.SubprogramProductIndicatorEntity;
import mz.co.biodiversity.model.entity.SubprogramUnitEntity;
import mz.co.biodiversity.model.entity.TargetEntity;
import mz.co.biodiversity.model.entity.UserAccountEntity;
import mz.co.biodiversity.model.enums.ActionEstadoEnum;
import mz.co.biodiversity.model.enums.ActionTypeEnum;
import mz.co.biodiversity.service.IActionBudgetService;
import mz.co.biodiversity.service.IActionPlannedService;
import mz.co.biodiversity.service.IActionService;
import mz.co.biodiversity.service.IActionTargetService;
import mz.co.biodiversity.service.IInstitutionService;
import mz.co.biodiversity.service.IStrategicInstrumentService;
import mz.co.biodiversity.service.ISubprogramProductIndicatorService;
import mz.co.biodiversity.service.ISubprogramService;
import mz.co.biodiversity.service.ISubprogramUnitService;
import mz.co.biodiversity.service.ITerritoryService;
import mz.co.biodiversity.service.ITargetService;
import mz.co.biodiversity.service.IUserAccountService;

@Component("actionBean")
@Scope("session")
public class ActionBean implements Serializable
{
	private static final long serialVersionUID = 1L;
	private final IActionService actionService;
	private final ISubprogramService subprogramService;
	private final IInstitutionService institutionService;
	private final ISubprogramProductIndicatorService subprogramProductIndicatorService;
	private final ISubprogramUnitService subprogramUnitService;
	private ActionEntity selected = new ActionEntity();
	private Long id;
	private String typeParam;
	private List<ActionEntity> items;
	private List<ActionEntity> filteredItems;
	private List<SubprogramEntity> subprograms;
	private List<InstitutionEntity> ugbs;
	private boolean returningFromConfirm = false;
	private Long selectedSubprogramId;
	private Long selectedUgbId;
	private String sectorAcronym;
	private int currentYear = java.time.LocalDate.now().getYear();
	private List<ProductIndicatorEntity> productIndicators;
	private Long selectedProductIndicatorId;
	private Long loggedInstitutionId;
	private String loggedInstitutionCode;
	private String loggedRoleCode;
	private boolean loggedAdmin = false;
	private boolean loggedInstitutionLoaded = false;
	private ActionEntity estadoItem = new ActionEntity();
	private ActionEstadoEnum novoEstado;
	@Autowired
	private transient ActionPlannedBean actionPlannedBean;
	@Autowired
	private transient IActionPlannedService actionPlannedService;
	@Autowired
	private transient IActionTargetService actionTargetService;
	@Autowired
	private transient IUserAccountService userAccountService;
	@Autowired
	private transient LoggedUserBean loggedUserBean;
	private ActionEntity selectedAction;
	@Autowired
	private transient ActionBudgetBean actionBudgetBean;
	@Autowired
	private transient IActionBudgetService actionBudgetService;
	@Autowired
	private transient ITargetService targetService;
	@Autowired
	private transient IStrategicInstrumentService strategicInstrumentService;

	@Autowired
	private transient ITerritoryService territoryService;

	// Localização em cascata (província > distrito > posto > localidade)
	private String selectedProvinceCode;
	private String selectedDistrictCode;
	private String selectedPostCode;
	private String selectedLocalityCode;
	private java.util.List<mz.co.biodiversity.model.entity.ProvinceEntity> provinces;
	private java.util.List<mz.co.biodiversity.model.entity.DistrictEntity> districts;
	private java.util.List<mz.co.biodiversity.model.entity.AdministrativePostEntity> administrativePosts;
	private java.util.List<mz.co.biodiversity.model.entity.LocalityEntity> localities;

	public ActionBean(IActionService actionService, ISubprogramService subprogramService, IInstitutionService institutionService,
			ISubprogramProductIndicatorService subprogramProductIndicatorService, ISubprogramUnitService subprogramUnitService)
	{
		this.actionService = actionService;
		this.subprogramService = subprogramService;
		this.institutionService = institutionService;
		this.subprogramProductIndicatorService = subprogramProductIndicatorService;
		this.subprogramUnitService = subprogramUnitService;
	}

	private void loadLoggedUser()
	{
		if (loggedInstitutionLoaded)
			return;
		loggedInstitutionLoaded = true;
		try
		{
			Authentication auth = SecurityContextHolder.getContext().getAuthentication();
			if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal()))
				return;
			String login = auth.getName();
			UserAccountEntity me = userAccountService.findByEmail(login).orElse(null);
			if (me == null)
				me = userAccountService.findByUsername(login).orElse(null);
			if (me == null)
				return;
			loggedInstitutionId = me.getInstitution_id();
			if (loggedInstitutionId != null)
			{
				InstitutionEntity inst = institutionService.findById(loggedInstitutionId).orElse(null);
				if (inst != null && inst.getCode() != null)
					loggedInstitutionCode = inst.getCode().trim();
			}
			// Papel: prioriza EDITOR_INSTITUCIONAL / ADMIN se houver varias authorities
			if (auth.getAuthorities() != null)
			{
				String first = null;
				String editor = null;
				for (GrantedAuthority ga : auth.getAuthorities())
				{
					String a = ga.getAuthority();
					if (a == null || a.trim().isEmpty())
						continue;
					String clean = a.trim().toUpperCase().replace("ROLE_", "");
					if (first == null)
						first = clean;
					if ("EDITOR_INSTITUCIONAL".equals(clean))
						editor = clean;
				}
				loggedRoleCode = editor != null ? editor : first;
			}
			// Administrador = perfil ADMINISTRADOR e instituição 35A000141
			loggedAdmin = loggedUserBean != null && loggedUserBean.isLoggedAdmin();
		} catch (Exception e)
		{
		}
	}

	// ===== EDITOR_INSTITUCIONAL — Regista e actualiza os dados da sua instituição
	// =====
	public boolean isEditorInstitucional()
	{
		loadLoggedUser();
		return loggedRoleCode != null && "EDITOR_INSTITUCIONAL".equalsIgnoreCase(loggedRoleCode.trim());
	}

	public boolean getEditorInstitucional()
	{
		return isEditorInstitucional();
	}

	/**
	 * Admin 35A000141 -> pode tudo. EDITOR_INSTITUCIONAL e resto -> só a sua UGB.
	 */
	public boolean canAccess(ActionEntity action)
	{
		loadLoggedUser();
		if (loggedAdmin)
			return true;
		if (action == null)
			return false;
		if (loggedInstitutionId == null)
			return false;
		// UGB pode vir null em acções antigas — nesse caso bloqueia para não-admin
		if (action.getUgb() == null || action.getUgb().getId() == null)
			return false;
		return loggedInstitutionId.equals(action.getUgb().getId());
	}

	private boolean canAccessById(Long actionId)
	{
		if (actionId == null)
			return false;
		return canAccess(actionService.findById(actionId).orElse(null));
	}

	private void addAccessDeniedMessage()
	{
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Acesso negado",
				"Esta acção pertence a outra instituição. Só podes registar e actualizar dados da tua instituição."));
	}

	private void applyResponsibleFromUgb()
	{
		if (selected == null)
			return;
		loadLoggedUser();
		if (!loggedAdmin)
		{
			if (loggedInstitutionId != null)
			{
				InstitutionEntity mine = institutionService.findById(loggedInstitutionId).orElse(null);
				if (mine != null)
					selected.setResponsible(mine.getName());
			}
			return;
		}
		if (selectedUgbId != null)
		{
			InstitutionEntity ugb = institutionService.findById(selectedUgbId).orElse(null);
			if (ugb != null)
				selected.setResponsible(ugb.getName());
		} else
			selected.setResponsible(null);
	}

	public ActionEntity getEstadoItem()
	{
		return estadoItem;
	}

	public void setEstadoItem(ActionEntity estadoItem)
	{
		this.estadoItem = estadoItem;
	}

	private Long getInstrumentId(TargetEntity target)
	{
		if (target == null)
			return null;
		try
		{
			Object ref = target.getStrategic_instrument_id();
			if (ref == null)
				return null;
			if (ref instanceof Long)
				return (Long) ref;
			if (ref instanceof StrategicInstrumentEntity)
				return ((StrategicInstrumentEntity) ref).getId();
			return null;
		} catch (Exception e)
		{
			return null;
		}
	}

	private String resolveInstrumentLabel(StrategicInstrumentEntity inst)
	{
		if (inst == null)
			return "Sem Instrumento";
		if (inst.getAcronym() != null && !inst.getAcronym().trim().isEmpty())
			return inst.getAcronym().trim();
		if (inst.getName() != null && !inst.getName().trim().isEmpty())
			return inst.getName().trim();
		if (inst.getDescription() != null && !inst.getDescription().trim().isEmpty())
			return inst.getDescription().trim();
		return "Instrumento " + inst.getId();
	}

	private String escapeJson(String value)
	{
		if (value == null)
			return "";
		return value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ").replace("\r", " ");
	}

	public String getTargetsByInstrumentLabelsJson()
	{
		StringBuilder sb = new StringBuilder("[");
		boolean first = true;
		for (String name : getTargetsByInstrument().keySet())
		{
			if (!first)
				sb.append(",");
			first = false;
			sb.append("\"").append(escapeJson(name)).append("\"");
		}
		sb.append("]");
		return sb.toString();
	}

	public String getTargetsByInstrumentDataJson()
	{
		StringBuilder sb = new StringBuilder("[");
		boolean first = true;
		for (Long count : getTargetsByInstrument().values())
		{
			if (!first)
				sb.append(",");
			first = false;
			sb.append(count == null ? 0 : count);
		}
		sb.append("]");
		return sb.toString();
	}

	private java.util.Map<String, Long> getTargetsByInstrument()
	{
		java.util.Map<String, Long> byInstrument = new java.util.LinkedHashMap<>();
		java.util.Map<Long, String> instrumentNames = new java.util.HashMap<>();
		try
		{
			for (StrategicInstrumentEntity inst : strategicInstrumentService.findAll())
			{
				if (inst != null && inst.getId() != null)
					instrumentNames.put(inst.getId(), resolveInstrumentLabel(inst));
			}
		} catch (Exception ignored)
		{
		}
		try
		{
			for (TargetEntity target : targetService.findAll())
			{
				if (target == null)
					continue;
				Long instrumentId = getInstrumentId(target);
				String name = instrumentId != null ? instrumentNames.get(instrumentId) : null;
				if (name == null || name.trim().isEmpty())
					name = "Sem Instrumento";
				byInstrument.put(name, byInstrument.getOrDefault(name, 0L) + 1L);
			}
		} catch (Exception ignored)
		{
		}
		return byInstrument;
	}

	public String getChartLabelsJson()
	{
		StringBuilder sb = new StringBuilder("[");
		boolean first = true;
		for (String ugb : getUgbLabels())
		{
			if (!first)
				sb.append(",");
			first = false;
			sb.append("\"").append(escapeJson(ugb)).append("\"");
		}
		sb.append("]");
		return sb.toString();
	}

	public String getChartDatasetsJson()
	{
		List<String> ugbs = getUgbLabels();
		Map<String, List<Long>> byInstrument = getActionsByUgbByInstrument(ugbs);
		String[] colors =
		{ "#16a34a", "#ea580c", "#1d4ed8", "#7c3aed", "#0f766e", "#dc2626", "#ca8a04", "#db2777", "#0891b2", "#65a30d" };
		StringBuilder sb = new StringBuilder("[");
		boolean firstDataset = true;
		int colorIndex = 0;
		for (Map.Entry<String, List<Long>> entry : byInstrument.entrySet())
		{
			if (!firstDataset)
				sb.append(",");
			firstDataset = false;
			String color = colors[colorIndex % colors.length];
			colorIndex++;
			sb.append("{\"label\":\"").append(escapeJson(entry.getKey())).append("\"");
			sb.append(",\"data\":[");
			boolean firstValue = true;
			for (Long v : entry.getValue())
			{
				if (!firstValue)
					sb.append(",");
				firstValue = false;
				sb.append(v == null ? 0 : v);
			}
			sb.append("]");
			sb.append(",\"fill\":false");
			sb.append(",\"borderColor\":\"").append(color).append("\"");
			sb.append(",\"backgroundColor\":\"").append(color).append("\"");
			sb.append(",\"borderWidth\":3");
			sb.append(",\"pointBackgroundColor\":\"").append(color).append("\"");
			sb.append(",\"pointBorderColor\":\"#fff\"");
			sb.append(",\"pointRadius\":5");
			sb.append(",\"tension\":0.35");
			sb.append("}");
		}
		sb.append("]");
		return sb.toString();
	}

	public String getChartDataJson()
	{
		List<String> ugbs = getUgbLabels();
		Map<String, List<Long>> byInstrument = getActionsByUgbByInstrument(ugbs);
		StringBuilder sb = new StringBuilder("[");
		for (int i = 0; i < ugbs.size(); i++)
		{
			if (i > 0)
				sb.append(",");
			long total = 0;
			for (List<Long> values : byInstrument.values())
				total += values.get(i);
			sb.append(total);
		}
		sb.append("]");
		return sb.toString();
	}

	private List<String> getUgbLabels()
	{
		java.util.Set<String> ugbs = new java.util.TreeSet<>();
		for (ActionEntity a : getItems())
		{
			if (a == null)
				continue;
			String ugb = a.getUgb() != null ? a.getUgb().getCode() : null;
			if (ugb == null || ugb.trim().isEmpty())
				ugb = "Sem UGB";
			ugbs.add(ugb.trim());
		}
		return new ArrayList<>(ugbs);
	}

	private Map<String, List<Long>> getActionsByUgbByInstrument(List<String> ugbs)
	{
		Map<String, List<Long>> result = new java.util.LinkedHashMap<>();
		Map<Long, String> instrumentNames = new java.util.HashMap<>();
		try
		{
			for (StrategicInstrumentEntity inst : strategicInstrumentService.findAll())
			{
				if (inst == null || inst.getId() == null)
					continue;
				instrumentNames.put(inst.getId(), resolveInstrumentLabel(inst));
			}
		} catch (Exception ignored)
		{
		}
		Map<Long, String> targetInstrument = new java.util.HashMap<>();
		try
		{
			for (TargetEntity t : targetService.findAll())
			{
				if (t == null || t.getId() == null)
					continue;
				Long instrumentId = getInstrumentId(t);
				String name = instrumentId != null ? instrumentNames.get(instrumentId) : null;
				if (name == null || name.trim().isEmpty())
					name = "Sem Instrumento";
				targetInstrument.put(t.getId(), name);
			}
		} catch (Exception ignored)
		{
		}
		Map<Long, java.util.Set<String>> actionInstruments = new java.util.HashMap<>();
		try
		{
			for (ActionTargetEntity at : actionTargetService.findAll())
			{
				if (at == null || at.getAction() == null || at.getAction().getId() == null)
					continue;
				if (at.getTarget() == null || at.getTarget().getId() == null)
					continue;
				String name = targetInstrument.getOrDefault(at.getTarget().getId(), "Sem Instrumento");
				actionInstruments.computeIfAbsent(at.getAction().getId(), k -> new java.util.HashSet<>()).add(name);
			}
		} catch (Exception ignored)
		{
		}
		for (ActionEntity a : getItems())
		{
			if (a == null || a.getId() == null)
				continue;
			String ugb = a.getUgb() != null && a.getUgb().getCode() != null ? a.getUgb().getCode().trim() : "Sem UGB";
			int ugbIndex = ugbs.indexOf(ugb);
			if (ugbIndex < 0)
				continue;
			java.util.Set<String> instruments = actionInstruments.get(a.getId());
			if (instruments == null || instruments.isEmpty())
				instruments = java.util.Collections.singleton("Sem Instrumento");
			for (String instrument : instruments)
			{
				List<Long> values = result.computeIfAbsent(instrument, k ->
				{
					List<Long> list = new ArrayList<>();
					for (int i = 0; i < ugbs.size(); i++)
						list.add(0L);
					return list;
				});
				values.set(ugbIndex, values.get(ugbIndex) + 1);
			}
		}
		return result;
	}

	public void prepareEstadoChange(ActionEntity item)
	{
		if (item != null && !canAccess(item))
		{
			addAccessDeniedMessage();
			this.estadoItem = new ActionEntity();
			this.novoEstado = null;
			return;
		}
		this.estadoItem = item;
		this.novoEstado = item != null ? item.getEstado() : null;
	}

	public String confirmChangeEstado()
	{
		try
		{
			if (estadoItem == null || estadoItem.getId() == null)
			{
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Nenhuma acção seleccionada."));
				return null;
			}
			if (!canAccess(estadoItem))
			{
				addAccessDeniedMessage();
				return null;
			}
			if (novoEstado != null)
				estadoItem.setEstado(novoEstado);
			actionService.save(estadoItem);
			items = null;
			filteredItems = null;
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso",
					"Estado da acção " + estadoItem.getCode() + " alterado para " + estadoItem.getEstado()));
			novoEstado = null;
		} catch (Exception e)
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro ao gravar estado", e.getMessage()));
		}
		return null;
	}

	public String openChangeEstado(ActionEntity item)
	{
		if (item != null && !canAccess(item))
		{
			addAccessDeniedMessage();
			return null;
		}
		this.estadoItem = item;
		this.novoEstado = item != null ? item.getEstado() : null;
		return null;
	}

	public String confirmChasngeEstado()
	{
		return confirmChangeEstado();
	}

	public void saveEstado()
	{
		if (estadoItem == null || estadoItem.getId() == null)
			return;
		if (!canAccess(estadoItem))
		{
			addAccessDeniedMessage();
			return;
		}
		if (novoEstado != null)
			estadoItem.setEstado(novoEstado);
		actionService.save(estadoItem);
		items = null;
		filteredItems = null;
		novoEstado = null;
	}

	public void prepareEstadoChanges(ActionEntity item)
	{
		if (item != null && !canAccess(item))
		{
			addAccessDeniedMessage();
			this.estadoItem = new ActionEntity();
			return;
		}
		this.estadoItem = item;
	}

	public ActionEstadoEnum[] getEstados()
	{
		return ActionEstadoEnum.values();
	}

	public void saveEstados()
	{
		if (estadoItem == null || estadoItem.getId() == null)
			return;
		if (!canAccess(estadoItem))
		{
			addAccessDeniedMessage();
			return;
		}
		actionService.save(estadoItem);
		items = null;
		filteredItems = null;
	}

	private Set<Long> getVisibleActionIds()
	{
		Set<Long> ids = new HashSet<>();
		for (ActionEntity a : getItems())
		{
			if (a != null && a.getId() != null)
				ids.add(a.getId());
		}
		return ids;
	}

	public boolean isLoggedAdmin()
	{
		loadLoggedUser();
		return loggedAdmin;
	}

	public boolean getLoggedAdmin()
	{
		return isLoggedAdmin();
	}

	public Long getLoggedInstitutionId()
	{
		loadLoggedUser();
		return loggedInstitutionId;
	}

	public String getLoggedInstitutionCode()
	{
		loadLoggedUser();
		return loggedInstitutionCode;
	}

	public String getLoggedRoleCode()
	{
		loadLoggedUser();
		return loggedRoleCode;
	}

	public String getLoggedDebug()
	{
		loadLoggedUser();
		return "UGB=" + loggedInstitutionCode + " | id=" + loggedInstitutionId + " | Perfil=" + loggedRoleCode + " | SuperAdmin=" + loggedAdmin;
	}

	public String prepareNewActionPlanned()
	{
		if (selected == null || selected.getId() == null)
			return null;
		if (!canAccess(selected))
		{
			addAccessDeniedMessage();
			return null;
		}
		return actionPlannedBean.prepareNew(selected);
	}

	public BigDecimal getPlannedTotal()
	{
		int year = getCurrentYear();
		BigDecimal total = BigDecimal.ZERO;
		List<ActionPlannedEntity> list = actionPlannedService.findAll();
		if (list != null)
		{
			Set<Long> visibleIds = getVisibleActionIds();
			for (ActionPlannedEntity pl : list)
			{
				if (pl.getPlannedValue() != null && Boolean.TRUE.equals(pl.getActive()) && pl.getYear() != null && pl.getYear() == year)
				{
					if (!loggedAdmin && loggedInstitutionId != null)
					{
						if (pl.getAction() == null || pl.getAction().getId() == null || !visibleIds.contains(pl.getAction().getId()))
							continue;
					}
					total = total.add(pl.getPlannedValue());
				}
			}
		}
		return total;
	}

	public BigDecimal plannedValue(ActionEntity item)
	{
		if (item == null || item.getId() == null)
			return BigDecimal.ZERO;
		BigDecimal total = BigDecimal.ZERO;
		try
		{
			List<ActionPlannedEntity> list = actionPlannedService.findByActionId(item.getId());
			if (list != null)
				for (ActionPlannedEntity pl : list)
				{
					if (pl == null || pl.getPlannedValue() == null || !Boolean.TRUE.equals(pl.getActive()))
						continue;
					if (pl.getYear() != null && pl.getYear() != currentYear)
						continue;
					total = total.add(pl.getPlannedValue());
				}
		} catch (Exception ignored)
		{
		}
		return total;
	}

	public BigDecimal budgetedValue(ActionEntity item)
	{
		if (item == null || item.getId() == null)
			return BigDecimal.ZERO;
		BigDecimal total = BigDecimal.ZERO;
		try
		{
			List<ActionBudgetEntity> budgets = actionBudgetService.findByActionId(item.getId());
			if (budgets != null)
				for (ActionBudgetEntity b : budgets)
				{
					if (b != null && b.getApproved_amount() != null)
						total = total.add(b.getApproved_amount());
				}
		} catch (Exception ignored)
		{
		}
		return total;
	}

	public BigDecimal approvedValue(ActionEntity item)
	{
		return budgetedValue(item);
	}

	public BigDecimal getApprovedTotal()
	{
		BigDecimal total = BigDecimal.ZERO;
		List<ActionEntity> list = getItems();
		if (list != null)
			for (ActionEntity item : list)
				total = total.add(approvedValue(item));
		return total;
	}

	public BigDecimal getTotalApproved()
	{
		return getApprovedTotal();
	}

	public BigDecimal remainingApprovedValue(ActionEntity item)
	{
		if (item == null || item.getId() == null)
			return BigDecimal.ZERO;
		BigDecimal total = BigDecimal.ZERO;
		try
		{
			List<ActionBudgetEntity> budgets = actionBudgetService.findByActionId(item.getId());
			if (budgets != null)
				for (ActionBudgetEntity b : budgets)
				{
					if (b == null)
						continue;
					BigDecimal rem = null;
					try
					{
						rem = b.getRemaining_approved_amount();
					} catch (Exception ignored)
					{
						rem = null;
					}
					if (rem == null)
						rem = b.getApproved_amount();
					if (rem != null)
						total = total.add(rem);
				}
		} catch (Exception ignored)
		{
		}
		return total;
	}

	public BigDecimal getRemainingApprovedTotal()
	{
		BigDecimal total = BigDecimal.ZERO;
		List<ActionEntity> list = getItems();
		if (list != null)
			for (ActionEntity item : list)
				total = total.add(remainingApprovedValue(item));
		return total;
	}

	public BigDecimal getRemainingTotal()
	{
		return getRemainingApprovedTotal();
	}

	public BigDecimal metaValue(ActionEntity item)
	{
		if (item == null || item.getId() == null)
			return BigDecimal.ZERO;
		BigDecimal total = BigDecimal.ZERO;
		try
		{
			List<ActionTargetEntity> list = actionTargetService.findAll();
			if (list != null)
				for (ActionTargetEntity at : list)
				{
					if (at == null || at.getAction() == null || at.getAction().getId() == null || !at.getAction().getId().equals(item.getId()))
						continue;
					if (at.getFinancialTarget() != null)
						total = total.add(at.getFinancialTarget());
				}
		} catch (Exception ignored)
		{
		}
		return total;
	}

	public BigDecimal definedBudgetValue(ActionEntity action)
	{
		return budgetedValue(action);
	}

	public BigDecimal getMetaTotal()
	{
		BigDecimal total = BigDecimal.ZERO;
		try
		{
			if (items != null)
				for (ActionEntity item : items)
					total = total.add(metaValue(item));
		} catch (Exception ignored)
		{
		}
		return total;
	}

	public BigDecimal targetValue(ActionEntity item)
	{
		if (item == null || item.getId() == null)
			return BigDecimal.ZERO;
		BigDecimal total = BigDecimal.ZERO;
		try
		{
			List<ActionTargetEntity> list = actionTargetService.findByActionId(item.getId());
			if (list != null)
				for (ActionTargetEntity t : list)
				{
					if (t != null && t.getFinancialTarget() != null)
						total = total.add(t.getFinancialTarget());
				}
		} catch (Exception ignored)
		{
		}
		return total;
	}

	public BigDecimal revisedBudgetValue(ActionEntity item)
	{
		if (item == null || item.getId() == null)
			return BigDecimal.ZERO;
		BigDecimal total = BigDecimal.ZERO;
		try
		{
			List<ActionBudgetEntity> budgets = actionBudgetService.findByActionId(item.getId());
			if (budgets != null)
				for (ActionBudgetEntity b : budgets)
				{
					if (b != null && b.getBiodiversity_amount() != null)
						total = total.add(b.getBiodiversity_amount());
				}
		} catch (Exception ignored)
		{
		}
		return total;
	}

	public BigDecimal getTargetTotal()
	{
		BigDecimal total = BigDecimal.ZERO;
		List<ActionEntity> list = getItems();
		if (list != null)
			for (ActionEntity item : list)
				total = total.add(targetValue(item));
		return total;
	}

	public BigDecimal getRevisedBudgetTotal()
	{
		BigDecimal total = BigDecimal.ZERO;
		List<ActionEntity> list = getItems();
		if (list != null)
			for (ActionEntity item : list)
				total = total.add(revisedBudgetValue(item));
		return total;
	}

	public String fundingSourceByAction(Long actionId)
	{
		if (actionId == null || actionBudgetService == null)
			return "-";
		try
		{
			List<ActionBudgetEntity> budgets = actionBudgetService.findAll();
			if (budgets == null || budgets.isEmpty())
				return "-";
			Set<String> names = new HashSet<>();
			for (ActionBudgetEntity b : budgets)
			{
				if (b == null || b.getAction_id() == null)
					continue;
				if (!actionId.equals(b.getAction_id()))
					continue;
				FundingSourceEntity fundingSource = b.getFunding_source();
				if (fundingSource == null)
					continue;
				String name = fundingSource.getName();
				if (name == null || name.trim().isEmpty())
					name = fundingSource.getDescription();
				if (name != null && !name.trim().isEmpty())
					names.add(name.trim());
			}
			if (names.isEmpty())
				return "-";
			return String.join(", ", names);
		} catch (Exception e)
		{
			return "-";
		}
	}

	public BigDecimal getBudgetedTotal()
	{
		BigDecimal total = BigDecimal.ZERO;
		List<ActionTargetEntity> list = actionTargetService.findAll();
		if (list != null)
		{
			Set<Long> visibleIds = getVisibleActionIds();
			for (ActionTargetEntity t : list)
			{
				if (t.getFinancialTarget() != null)
				{
					if (!loggedAdmin && loggedInstitutionId != null)
					{
						if (t.getAction() == null || t.getAction().getId() == null || !visibleIds.contains(t.getAction().getId()))
							continue;
					}
					total = total.add(t.getFinancialTarget());
				}
			}
		}
		return total;
	}

	public List<ProductIndicatorEntity> getProductIndicators()
	{
		if (productIndicators == null)
		{
			productIndicators = new ArrayList<>();
			if (selectedUgbId == null)
				return productIndicators;
			List<SubprogramEntity> allSubprograms = subprogramService.findAll(currentYear);
			if (allSubprograms == null)
				return productIndicators;
			for (SubprogramEntity sub : allSubprograms)
			{
				if (sub == null || sub.getId() == null)
					continue;
				if (!isUgbAssociated(sub.getId()))
					continue;
				List<SubprogramProductIndicatorEntity> assocList = subprogramProductIndicatorService.findBySubprogram(sub.getId());
				if (assocList == null)
					continue;
				for (SubprogramProductIndicatorEntity assoc : assocList)
				{
					if (assoc == null || assoc.getProductIndicator() == null || assoc.getProductIndicator().getId() == null)
						continue;
					ProductIndicatorEntity pi = assoc.getProductIndicator();
					boolean jaExiste = false;
					for (ProductIndicatorEntity pp : productIndicators)
					{
						if (pp != null && pp.getId() != null && pp.getId().equals(pi.getId()))
						{
							jaExiste = true;
							break;
						}
					}
					if (!jaExiste)
						productIndicators.add(pi);
				}
			}
		}
		return productIndicators;
	}

	private boolean isUgbAssociated(Long subprogramId)
	{
		if (selectedUgbId == null || subprogramId == null)
			return false;
		List<SubprogramUnitEntity> units = subprogramUnitService.findBySubprogramId(subprogramId);
		if (units == null)
			return false;
		for (SubprogramUnitEntity u : units)
		{
			if (u == null || u.getInstitution() == null || u.getInstitution().getId() == null)
				continue;
			if (selectedUgbId.equals(u.getInstitution().getId()))
				return true;
		}
		return false;
	}

	private SubprogramEntity findSubprogramByIndicator(Long productIndicatorId)
	{
		if (productIndicatorId == null || selectedUgbId == null)
			return null;
		List<SubprogramEntity> allSubprograms = subprogramService.findAll(currentYear);
		if (allSubprograms == null)
			return null;
		for (SubprogramEntity sub : allSubprograms)
		{
			if (sub == null || sub.getId() == null)
				continue;
			if (!isUgbAssociated(sub.getId()))
				continue;
			List<SubprogramProductIndicatorEntity> assocList = subprogramProductIndicatorService.findBySubprogram(sub.getId());
			if (assocList == null)
				continue;
			for (SubprogramProductIndicatorEntity assoc : assocList)
			{
				if (assoc != null && assoc.getProductIndicator() != null && productIndicatorId.equals(assoc.getProductIndicator().getId()))
					return sub;
			}
		}
		return null;
	}

	private ProductIndicatorEntity findProductIndicatorById(Long productIndicatorId)
	{
		if (productIndicatorId == null)
			return null;
		for (ProductIndicatorEntity pp : getProductIndicators())
		{
			if (pp != null && productIndicatorId.equals(pp.getId()))
				return pp;
		}
		return null;
	}

	public void onProductIndicatorChange()
	{
		if (selectedProductIndicatorId == null)
		{
			selected.setProductIndicator(null);
			selected.setSubprogram(null);
			selectedSubprogramId = null;
			return;
		}
		selected.setProductIndicator(findProductIndicatorById(selectedProductIndicatorId));
		SubprogramEntity sub = findSubprogramByIndicator(selectedProductIndicatorId);
		selected.setSubprogram(sub);
		selectedSubprogramId = sub != null ? sub.getId() : null;
	}

	private void applyProductIndicator()
	{
		if (selectedProductIndicatorId != null)
		{
			selected.setProductIndicator(findProductIndicatorById(selectedProductIndicatorId));
			SubprogramEntity sub = findSubprogramByIndicator(selectedProductIndicatorId);
			selected.setSubprogram(sub);
			selectedSubprogramId = sub != null ? sub.getId() : null;
		} else
		{
			selected.setProductIndicator(null);
			selected.setSubprogram(null);
			selectedSubprogramId = null;
		}
	}

	public List<ActionEntity> getItems()
	{
		if (items == null)
		{
			loadLoggedUser();
			if (loggedAdmin || loggedInstitutionId == null)
				items = actionService.findAll();
			else
				items = actionService.findByUgbId(loggedInstitutionId);
			if (items == null)
				items = new ArrayList<>();
		}
		return items;
	}

	public List<ActionEntity> getFilteredItems()
	{
		return filteredItems;
	}

	public void setFilteredItems(List<ActionEntity> filteredItems)
	{
		this.filteredItems = filteredItems;
	}

	public List<SubprogramEntity> getSubprograms()
	{
		if (subprograms == null)
			subprograms = subprogramService.findAll(currentYear);
		return subprograms;
	}

	// ===================== LOCALIZAÇÃO (CASCATA) =====================

	public java.util.List<mz.co.biodiversity.model.entity.ProvinceEntity> getProvinces()
	{
		if (provinces == null)
		{
			provinces = territoryService.listProvinces();
		}
		return provinces;
	}

	public java.util.List<mz.co.biodiversity.model.entity.DistrictEntity> getDistricts()
	{
		if (districts == null)
		{
			districts = selectedProvinceCode == null ? java.util.Collections.emptyList() : territoryService.listDistricts(selectedProvinceCode);
		}
		return districts;
	}

	public java.util.List<mz.co.biodiversity.model.entity.AdministrativePostEntity> getAdministrativePosts()
	{
		if (administrativePosts == null)
		{
			administrativePosts = selectedDistrictCode == null ? java.util.Collections.emptyList() : territoryService.listPosts(selectedDistrictCode);
		}
		return administrativePosts;
	}

	public java.util.List<mz.co.biodiversity.model.entity.LocalityEntity> getLocalities()
	{
		if (localities == null)
		{
			localities = selectedPostCode == null ? java.util.Collections.emptyList() : territoryService.listLocalities(selectedPostCode);
		}
		return localities;
	}

	public void onProvinceChange()
	{
		selectedDistrictCode = null;
		selectedPostCode = null;
		selectedLocalityCode = null;
		districts = null;
		administrativePosts = null;
		localities = null;
		selected.setLocality(null);
		syncLocationLabel();
	}

	public void onDistrictChange()
	{
		selectedPostCode = null;
		selectedLocalityCode = null;
		administrativePosts = null;
		localities = null;
		selected.setLocality(null);
		syncLocationLabel();
	}

	public void onPostChange()
	{
		selectedLocalityCode = null;
		localities = null;
		selected.setLocality(null);
		syncLocationLabel();
	}

	public void onLocalityChange()
	{
		applySelectedLocality();
		syncLocationLabel();
	}

	private void applySelectedLocality()
	{
		if (selectedLocalityCode == null || selectedLocalityCode.trim().isEmpty())
		{
			selected.setLocality(null);
			return;
		}
		// garante que a localidade pertence ao posto seleccionado
		mz.co.biodiversity.model.entity.LocalityEntity loc = getLocalities().stream().filter(l -> selectedLocalityCode.equals(l.getCode())).findFirst()
				.orElse(null);
		if (loc == null)
		{
			// tenta carregar directamente (ex.: edição)
			loc = getLocalities().stream().filter(l -> selectedLocalityCode.equals(l.getCode())).findFirst().orElse(null);
		}
		if (loc == null)
		{
			// fallback: cria referência por código
			loc = new mz.co.biodiversity.model.entity.LocalityEntity();
			loc.setCode(selectedLocalityCode);
		}
		selected.setLocality(loc);
	}

	private void syncLocationLabel()
	{
		// guarda também um texto legível no campo location (compatibilidade)
		if (selectedLocalityCode == null)
		{
			return;
		}
		String prov = findProvinceName(provinces, selectedProvinceCode);
		String dist = findDistrictName(districts, selectedDistrictCode);
		String post = findPostName(administrativePosts, selectedPostCode);
		String loc = findLocalityName(localities, selectedLocalityCode);
		StringBuilder sb = new StringBuilder();
		appendPart(sb, prov);
		appendPart(sb, dist);
		appendPart(sb, post);
		appendPart(sb, loc);
		if (sb.length() > 0)
		{
			selected.setLocation(sb.toString());
		}
	}

	private void appendPart(StringBuilder sb, String part)
	{
		if (part == null || part.trim().isEmpty())
			return;
		if (sb.length() > 0)
			sb.append(" > ");
		sb.append(part.trim());
	}

	private String findProvinceName(java.util.List<mz.co.biodiversity.model.entity.ProvinceEntity> list, String code)
	{
		if (list == null || code == null)
			return code;
		return list.stream().filter(p -> code.equals(p.getCode())).map(mz.co.biodiversity.model.entity.ProvinceEntity::getName).findFirst().orElse(code);
	}

	private String findDistrictName(java.util.List<mz.co.biodiversity.model.entity.DistrictEntity> list, String code)
	{
		if (list == null || code == null)
			return code;
		return list.stream().filter(p -> code.equals(p.getCode())).map(mz.co.biodiversity.model.entity.DistrictEntity::getName).findFirst().orElse(code);
	}

	private String findPostName(java.util.List<mz.co.biodiversity.model.entity.AdministrativePostEntity> list, String code)
	{
		if (list == null || code == null)
			return code;
		return list.stream().filter(p -> code.equals(p.getCode())).map(mz.co.biodiversity.model.entity.AdministrativePostEntity::getName).findFirst()
				.orElse(code);
	}

	private String findLocalityName(java.util.List<mz.co.biodiversity.model.entity.LocalityEntity> list, String code)
	{
		if (list == null || code == null)
			return code;
		return list.stream().filter(p -> code.equals(p.getCode())).map(mz.co.biodiversity.model.entity.LocalityEntity::getName).findFirst().orElse(code);
	}

	private void clearLocationCascade()
	{
		selectedProvinceCode = null;
		selectedDistrictCode = null;
		selectedPostCode = null;
		selectedLocalityCode = null;
		districts = null;
		administrativePosts = null;
		localities = null;
	}

	private void preloadLocationCascade()
	{
		clearLocationCascade();
		if (selected == null || selected.getLocality() == null || selected.getLocality().getCode() == null)
		{
			return;
		}
		String code = selected.getLocality().getCode().trim();
		if (code.length() < 8)
			return;
		selectedProvinceCode = code.substring(0, 2);
		selectedDistrictCode = code.substring(0, 4);
		selectedPostCode = code.substring(0, 6);
		selectedLocalityCode = code;
		// pré-carrega listas para os selects mostrarem valores
		districts = territoryService.listDistricts(selectedProvinceCode);
		administrativePosts = territoryService.listPosts(selectedDistrictCode);
		localities = territoryService.listLocalities(selectedPostCode);
	}

	public String getSelectedProvinceCode()
	{
		return selectedProvinceCode;
	}

	public void setSelectedProvinceCode(String selectedProvinceCode)
	{
		this.selectedProvinceCode = selectedProvinceCode;
	}

	public String getSelectedDistrictCode()
	{
		return selectedDistrictCode;
	}

	public void setSelectedDistrictCode(String selectedDistrictCode)
	{
		this.selectedDistrictCode = selectedDistrictCode;
	}

	public String getSelectedPostCode()
	{
		return selectedPostCode;
	}

	public void setSelectedPostCode(String selectedPostCode)
	{
		this.selectedPostCode = selectedPostCode;
	}

	public String getSelectedLocalityCode()
	{
		return selectedLocalityCode;
	}

	public void setSelectedLocalityCode(String selectedLocalityCode)
	{
		this.selectedLocalityCode = selectedLocalityCode;
	}

	public List<InstitutionEntity> getUgbs()
	{
		if (ugbs == null)
		{
			loadLoggedUser();
			List<InstitutionEntity> all = institutionService.findAll();
			if (all == null)
				all = new ArrayList<>();
			if (loggedAdmin || loggedInstitutionId == null)
				ugbs = all;
			else
			{
				ugbs = new ArrayList<>();
				for (InstitutionEntity i : all)
				{
					if (loggedInstitutionId.equals(i.getId()))
						ugbs.add(i);
				}
			}
		}
		return ugbs;
	}

	public ActionTypeEnum[] getTypes()
	{
		return ActionTypeEnum.values();
	}

	public boolean isActive(ActionEntity item)
	{
		String s = item.getStatus();
		return s != null && (s.equalsIgnoreCase("ACTIVE") || s.equalsIgnoreCase("ACTIVO"));
	}

	public long getTotalCount()
	{
		return getItems().size();
	}

	public long getProjectCount()
	{
		return getItems().stream().filter(a -> a.getType() == ActionTypeEnum.PROJECTO).count();
	}

	public long getActivityCount()
	{
		return getItems().stream().filter(a -> a.getType() == ActionTypeEnum.ACTIVIDADE).count();
	}

	public long getActiveCount()
	{
		return getItems().stream().filter(this::isActive).count();
	}

	public long getInactiveCount()
	{
		return getItems().size() - getActiveCount();
	}

	public void load()
	{
		items = null;
		filteredItems = null;
		if (returningFromConfirm)
		{
			returningFromConfirm = false;
			return;
		}
		subprograms = null;
		ugbs = null;
		productIndicators = null;
		if (id != null)
		{
			selected = actionService.findById(id).orElse(new ActionEntity());
			// Trava URL directa: EDITOR_INSTITUCIONAL não abre acção de outra UGB
			if (selected.getId() != null && !canAccess(selected))
			{
				addAccessDeniedMessage();
				selected = new ActionEntity();
				id = null;
				selectedUgbId = null;
				selectedProductIndicatorId = null;
				selectedSubprogramId = null;
				return;
			}
		} else
		{
			if (selected == null)
				selected = new ActionEntity();
			if (selected.getId() == null && selected.getCode() == null && selected.getDescription() == null)
			{
				sectorAcronym = null;
				if ("ACTIVIDADE".equalsIgnoreCase(typeParam))
					selected.setType(ActionTypeEnum.ACTIVIDADE);
				else if ("PROJECTO".equalsIgnoreCase(typeParam))
					selected.setType(ActionTypeEnum.PROJECTO);
			}
		}
		selectedSubprogramId = selected.getSubprogram() != null ? selected.getSubprogram().getId() : null;
		selectedUgbId = selected.getUgb() != null ? selected.getUgb().getId() : null;
		selectedProductIndicatorId = selected.getProductIndicator() != null ? selected.getProductIndicator().getId() : null;
		preloadLocationCascade();
		if (selectedUgbId != null)
		{
			productIndicators = null;
			getProductIndicators();
		}
		if (selectedUgbId != null)
		{
			InstitutionEntity ugb = institutionService.findById(selectedUgbId).orElse(null);
			if (ugb != null)
				sectorAcronym = resolveSectorAcronym(ugb);
		}
		applyResponsibleFromUgb();
	}

	public String prepareNew()
	{
		returningFromConfirm = false;
		resetForNew(null);
		return "/pages/monitoring/action-include?faces-redirect=true";
	}

	public String prepareNewActividade()
	{
		returningFromConfirm = false;
		resetForNew("ACTIVIDADE");
		return "/pages/monitoring/action-include?faces-redirect=true&type=ACTIVIDADE";
	}

	public String prepareNewProjecto()
	{
		returningFromConfirm = false;
		resetForNew("PROJECTO");
		return "/pages/monitoring/action-include?faces-redirect=true&type=PROJECTO";
	}

	public String prepareEdit(ActionEntity item)
	{
		if (item != null && !canAccess(item))
		{
			addAccessDeniedMessage();
			return null;
		}
		returningFromConfirm = false;
		resetForNew(null);
		this.id = item.getId();
		this.typeParam = null;
		return "/pages/monitoring/action-include?faces-redirect=true&id=" + item.getId();
	}

	public String goToView(ActionEntity item)
	{
		if (item != null && !canAccess(item))
		{
			addAccessDeniedMessage();
			return null;
		}
		return "/pages/monitoring/action-view?faces-redirect=true&id=" + item.getId();
	}

	public String getSubprogramLabel()
	{
		if (selected == null || selected.getSubprogram() == null)
			return null;
		return selected.getSubprogram().getCode() + " - " + selected.getSubprogram().getName();
	}

	public String getProgramLabel()
	{
		if (selected == null || selected.getSubprogram() == null || selected.getSubprogram().getProgram() == null)
			return null;
		return selected.getSubprogram().getProgram().getCode() + " - " + selected.getSubprogram().getProgram().getName();
	}

	private void resetForNew(String type)
	{
		this.id = null;
		this.typeParam = type;
		this.selected = new ActionEntity();
		this.selectedSubprogramId = null;
		this.selectedUgbId = null;
		this.selectedProductIndicatorId = null;
		this.productIndicators = null;
		this.sectorAcronym = null;
		this.subprograms = null;
		this.ugbs = null;
		clearLocationCascade();
		if ("ACTIVIDADE".equalsIgnoreCase(type))
			selected.setType(ActionTypeEnum.ACTIVIDADE);
		else if ("PROJECTO".equalsIgnoreCase(type))
			selected.setType(ActionTypeEnum.PROJECTO);
		selected.setStatus("ACTIVE");
		selected.setActive(true);
		loadLoggedUser();
		if (!loggedAdmin && loggedInstitutionId != null)
		{
			this.selectedUgbId = loggedInstitutionId;
			InstitutionEntity ugb = institutionService.findById(loggedInstitutionId).orElse(null);
			if (ugb != null)
			{
				selected.setUgb(ugb);
				sectorAcronym = resolveSectorAcronym(ugb);
			}
		}
		applyResponsibleFromUgb();
	}

	public String goToConfirm()
	{
		loadLoggedUser();
		// EDITOR_INSTITUCIONAL: força sempre a sua UGB antes de confirmar
		if (!loggedAdmin && loggedInstitutionId != null)
			selectedUgbId = loggedInstitutionId;
		if (selectedProductIndicatorId == null)
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Selecione o indicador de produto."));
			return null;
		}
		if (selectedUgbId == null)
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Selecione a UGB."));
			return null;
		}
		if (selected.getCode() == null || selected.getCode().trim().isEmpty())
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "O código é obrigatório."));
			return null;
		}
		if (selected.getType() == null)
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Selecione o tipo."));
			return null;
		}
		if (selected.getDescription() == null || selected.getDescription().trim().isEmpty())
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "A descrição é obrigatória."));
			return null;
		}
		if (selected.getStartDate() != null && selected.getEndDate() != null && selected.getEndDate().isBefore(selected.getStartDate()))
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "A data de fim não pode ser antes da data de início."));
			return null;
		}
		applyProductIndicator();
		returningFromConfirm = true;
		return "/pages/monitoring/action-confirm?faces-redirect=true";
	}

	public String backToInclude()
	{
		returningFromConfirm = true;
		if (id != null)
			return "/pages/monitoring/action-include?faces-redirect=true&id=" + id;
		if (selected.getType() != null)
			return "/pages/monitoring/action-include?faces-redirect=true&type=" + selected.getType();
		return "/pages/monitoring/action-include?faces-redirect=true";
	}

	public String save()
	{
		if (!doSave())
			return null;
		returningFromConfirm = false;
		return "/pages/monitoring/action?faces-redirect=true";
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

	public void toggleStatus(ActionEntity item)
	{
		if (item != null && !canAccess(item))
		{
			addAccessDeniedMessage();
			return;
		}
		if (isActive(item))
		{
			item.setStatus("INACTIVE");
			item.setActive(false);
		} else
		{
			item.setStatus("ACTIVE");
			item.setActive(true);
		}
		actionService.save(item);
		items = null;
		filteredItems = null;
	}

	private boolean doSave()
	{
		loadLoggedUser();
		applyResponsibleFromUgb();
		if (!loggedAdmin && loggedInstitutionId != null)
			selectedUgbId = loggedInstitutionId;
		if (selectedProductIndicatorId == null)
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Selecione o indicador de produto."));
			FacesContext.getCurrentInstance().validationFailed();
			return false;
		}
		if (selectedUgbId == null)
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Selecione a UGB."));
			FacesContext.getCurrentInstance().validationFailed();
			return false;
		}
		// Trava final: não-admin nunca grava noutra UGB, mesmo que mude o id no
		// formulário
		if (!loggedAdmin && loggedInstitutionId != null && !loggedInstitutionId.equals(selectedUgbId))
		{
			addAccessDeniedMessage();
			FacesContext.getCurrentInstance().validationFailed();
			return false;
		}
		// Se está a editar, confirma que a acção original é da sua UGB
		if (selected.getId() != null && !canAccess(selected))
		{
			addAccessDeniedMessage();
			FacesContext.getCurrentInstance().validationFailed();
			return false;
		}
		if (selected.getType() == null)
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Selecione o tipo."));
			FacesContext.getCurrentInstance().validationFailed();
			return false;
		}
		if (selected.getDescription() == null || selected.getDescription().trim().isEmpty())
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "A descrição é obrigatória."));
			FacesContext.getCurrentInstance().validationFailed();
			return false;
		}
		if (selected.getStartDate() != null && selected.getEndDate() != null && selected.getEndDate().isBefore(selected.getStartDate()))
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "A data de fim não pode ser antes da data de início."));
			FacesContext.getCurrentInstance().validationFailed();
			return false;
		}
		if (selected.getCode() == null || selected.getCode().trim().isEmpty())
			generateCode();
		if (selected.getCode() == null || selected.getCode().trim().isEmpty())
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Selecione a UGB e o tipo para gerar o código."));
			FacesContext.getCurrentInstance().validationFailed();
			return false;
		}
		selected.setCode(selected.getCode().trim().toUpperCase());
		applyProductIndicator();
		if (selectedUgbId != null)
			selected.setUgb(institutionService.findById(selectedUgbId).orElse(null));
		else
			selected.setUgb(null);
		// Localidade (cascata)
		if (selectedLocalityCode != null && !selectedLocalityCode.trim().isEmpty())
		{
			mz.co.biodiversity.model.entity.LocalityEntity loc = new mz.co.biodiversity.model.entity.LocalityEntity();
			loc.setCode(selectedLocalityCode.trim());
			selected.setLocality(loc);
			syncLocationLabel();
		} else
		{
			selected.setLocality(null);
		}
		applyResponsibleFromUgb();
		if (selected.getYear() == null)
			selected.setYear(currentYear);
		boolean isNew = selected.getId() == null;
		selected.applyAudit(getCurrentUserId(), isNew);
		selected.setEstado(ActionEstadoEnum.CRIADA);
		selected = actionService.save(selected);
		items = null;
		filteredItems = null;
		selectedSubprogramId = null;
		selectedUgbId = null;
		selectedProductIndicatorId = null;
		productIndicators = null;
		sectorAcronym = null;
		return true;
	}

	public void delete(Long id)
	{
		if (id != null && !canAccessById(id))
		{
			addAccessDeniedMessage();
			return;
		}
		actionService.deleteById(id);
		items = null;
		filteredItems = null;
	}

	public String getSectorAcronym()
	{
		return sectorAcronym;
	}

	public void setSectorAcronym(String sectorAcronym)
	{
		this.sectorAcronym = sectorAcronym;
	}

	public int getCurrentYear()
	{
		return currentYear;
	}

	public Long getSelectedProductIndicatorId()
	{
		return selectedProductIndicatorId;
	}

	public void setSelectedProductIndicatorId(Long selectedProductIndicatorId)
	{
		this.selectedProductIndicatorId = selectedProductIndicatorId;
	}

	public void onUgbChange()
	{
		loadLoggedUser();
		// EDITOR_INSTITUCIONAL não pode trocar de UGB no formulário
		if (!loggedAdmin && loggedInstitutionId != null)
		{
			selectedUgbId = loggedInstitutionId;
		}
		sectorAcronym = null;
		selectedProductIndicatorId = null;
		productIndicators = null;
		selected.setProductIndicator(null);
		selected.setSubprogram(null);
		selectedSubprogramId = null;
		if (selectedUgbId != null)
		{
			InstitutionEntity ugb = institutionService.findById(selectedUgbId).orElse(null);
			if (ugb != null)
			{
				selected.setUgb(ugb);
				sectorAcronym = resolveSectorAcronym(ugb);
			}
		}
		applyResponsibleFromUgb();
		generateCode();
	}

	public void onTypeChange()
	{
		generateCode();
	}

	private String resolveSectorAcronym(InstitutionEntity ugb)
	{
		try
		{
			if (ugb.getMainUnit() != null && ugb.getMainUnit().getSector() != null && ugb.getMainUnit().getSector().getAcronym() != null)
				return ugb.getMainUnit().getSector().getAcronym().trim().toUpperCase();
		} catch (Exception e)
		{
		}
		if (ugb.getCode() != null && ugb.getCode().length() >= 3)
			return ugb.getCode().substring(0, 3).toUpperCase();
		return null;
	}

	private void generateCode()
	{
		if (sectorAcronym == null || sectorAcronym.trim().isEmpty() || selected.getType() == null)
		{
			selected.setCode(null);
			return;
		}
		String acronym = sectorAcronym.trim().toUpperCase();
		int year = java.time.LocalDate.now().getYear();
		int next = nextSequence(acronym, year, selected.getType());
		if (selected.getType() == ActionTypeEnum.PROJECTO)
		{
			if (next > 9999)
			{
				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Já existem 9999 projectos para esta UGB neste ano."));
				selected.setCode(null);
				return;
			}
			selected.setCode(acronym + year + String.format("%04d", next));
		} else
		{
			if (next > 99)
			{
				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Já existem 99 actividades para esta UGB neste ano."));
				selected.setCode(null);
				return;
			}
			selected.setCode(acronym + year + "OF" + String.format("%02d", next));
		}
	}

	private int nextSequence(String acronym, int year, ActionTypeEnum type)
	{
		String prefix = acronym + year;
		int max = 0;
		if (selectedUgbId == null)
			return 1;
		List<ActionEntity> ugbActions = actionService.findByUgbId(selectedUgbId);
		if (ugbActions == null)
			return 1;
		for (ActionEntity a : ugbActions)
		{
			if (a == null || a.getCode() == null)
				continue;
			if (a.getType() != type)
				continue;
			if (!a.getCode().startsWith(prefix))
				continue;
			if (selected.getId() != null && selected.getId().equals(a.getId()))
				continue;
			String suffix = a.getCode().substring(prefix.length());
			try
			{
				int n;
				if (type == ActionTypeEnum.PROJECTO)
					n = Integer.parseInt(suffix);
				else
					n = Integer.parseInt(suffix.replace("OF", ""));
				if (n > max)
					max = n;
			} catch (NumberFormatException ignored)
			{
			}
		}
		return max + 1;
	}

	public String prepareNewActionTarget()
	{
		if (selected == null || selected.getId() == null)
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Seleccione primeiro uma acção."));
			return null;
		}
		if (!canAccess(selected))
		{
			addAccessDeniedMessage();
			return null;
		}
		return "/pages/monitoring/action-target?faces-redirect=true&actionId=" + selected.getId();
	}

	public String prepareNewActionPlanneds()
	{
		if (selected == null || selected.getId() == null)
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Seleccione primeiro uma acção."));
			return null;
		}
		if (!canAccess(selected))
		{
			addAccessDeniedMessage();
			return null;
		}
		return "/pages/monitoring/action-planned?faces-redirect=true&actionId=" + selected.getId();
	}

	public String prepareActionBudgets()
	{
		if (selected == null || selected.getId() == null)
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Seleccione primeiro uma acção."));
			return null;
		}
		if (!canAccess(selected))
		{
			addAccessDeniedMessage();
			return null;
		}
		return "/pages/monitoring/action-budget?faces-redirect=true&actionId=" + selected.getId();
	}

	public BigDecimal biodiversityValue(ActionEntity item)
	{
		if (item == null || item.getId() == null)
			return BigDecimal.ZERO;
		BigDecimal total = BigDecimal.ZERO;
		try
		{
			List<ActionBudgetEntity> budgets = actionBudgetService.findByActionId(item.getId());
			if (budgets != null)
				for (ActionBudgetEntity b : budgets)
				{
					if (b == null || b.getBiodiversity_amount() == null)
						continue;
					if (!Boolean.TRUE.equals(b.getBiodiversity()))
						continue;
					total = total.add(b.getBiodiversity_amount());
				}
		} catch (Exception ignored)
		{
		}
		return total;
	}

	public BigDecimal getBiodiversityTotal()
	{
		BigDecimal total = BigDecimal.ZERO;
		List<ActionEntity> list = getItems();
		if (list != null)
			for (ActionEntity item : list)
				total = total.add(biodiversityValue(item));
		return total;
	}

	public String prepareActionBudget()
	{
		if (selected == null || selected.getId() == null)
			return null;
		if (!canAccess(selected))
		{
			addAccessDeniedMessage();
			return null;
		}
		return actionBudgetBean.prepareForAction(selected.getId());
	}

	private long countByEstado(ActionEstadoEnum estado)
	{
		if (estado == null)
			return 0;
		return getItems().stream().filter(a -> a != null && estado.equals(a.getEstado())).count();
	}

	public long getCriadaCount()
	{
		return countByEstado(ActionEstadoEnum.CRIADA);
	}

	public long getEmCursoCount()
	{
		return countByEstado(ActionEstadoEnum.EM_CURSO);
	}

	public long getPlanificadaCount()
	{
		return countByEstado(ActionEstadoEnum.PLANIFICADA);
	}

	public long getAtrasadaCount()
	{
		return countByEstado(ActionEstadoEnum.ATRASADA);
	}

	public long getConcluidoCount()
	{
		return countByEstado(ActionEstadoEnum.CONCLUIDO);
	}

	public long getConcluidasCount()
	{
		return getConcluidoCount();
	}

	public long getOrcamentadaCount()
	{
		return countByEstado(ActionEstadoEnum.ORÇAMENTADA);
	}

	public long getExecutadaCount()
	{
		return countByEstado(ActionEstadoEnum.EXECUTADA);
	}

	public long getExecutadoCount()
	{
		return getExecutadaCount();
	}

	public ActionEntity getSelected()
	{
		return selected;
	}

	public void setSelected(ActionEntity selected)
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

	public String getTypeParam()
	{
		return typeParam;
	}

	public void setTypeParam(String typeParam)
	{
		this.typeParam = typeParam;
	}

	public Long getSelectedSubprogramId()
	{
		return selectedSubprogramId;
	}

	public void setSelectedSubprogramId(Long selectedSubprogramId)
	{
		this.selectedSubprogramId = selectedSubprogramId;
	}

	public Long getSelectedUgbId()
	{
		return selectedUgbId;
	}

	public void setSelectedUgbId(Long selectedUgbId)
	{
		this.selectedUgbId = selectedUgbId;
	}

	public ActionEstadoEnum getNovoEstado()
	{
		return novoEstado;
	}

	public void setNovoEstado(ActionEstadoEnum novoEstado)
	{
		this.novoEstado = novoEstado;
	}
}