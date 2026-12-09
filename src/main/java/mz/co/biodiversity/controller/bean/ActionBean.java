package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import mz.co.biodiversity.model.entity.ActionBudgetEntity;
import mz.co.biodiversity.model.entity.ActionEntity;
import mz.co.biodiversity.model.entity.ActionPlannedEntity;
import mz.co.biodiversity.model.entity.ActionTargetEntity;
import mz.co.biodiversity.model.entity.InstitutionEntity;
import mz.co.biodiversity.model.entity.ProductIndicatorEntity;
import mz.co.biodiversity.model.entity.SubprogramEntity;
import mz.co.biodiversity.model.entity.SubprogramProductIndicatorEntity;
import mz.co.biodiversity.model.entity.SubprogramUnitEntity;
import mz.co.biodiversity.model.entity.UserAccountEntity;
import mz.co.biodiversity.model.enums.ActionEstadoEnum;
import mz.co.biodiversity.model.enums.ActionTypeEnum;
import mz.co.biodiversity.service.IActionBudgetService;
import mz.co.biodiversity.service.IActionPlannedService;
import mz.co.biodiversity.service.IActionService;
import mz.co.biodiversity.service.IActionTargetService;
import mz.co.biodiversity.service.IInstitutionService;
import mz.co.biodiversity.service.ISubprogramProductIndicatorService;
import mz.co.biodiversity.service.ISubprogramService;
import mz.co.biodiversity.service.ISubprogramUnitService;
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

	private ActionEntity estadoItem;
	private ActionEstadoEnum novoEstado;

	@Autowired
	private transient ActionPlannedBean actionPlannedBean;

	@Autowired
	private transient IActionPlannedService actionPlannedService;

	@Autowired
	private transient IActionBudgetService actionBudgetService;

	@Autowired
	private transient IActionTargetService actionTargetService;

	@Autowired
	private IUserAccountService userAccountService;

	private ActionEntity selectedAction;

	@Autowired
	private ActionBudgetBean actionBudgetBean;

	public ActionBean(IActionService actionService, ISubprogramService subprogramService, IInstitutionService institutionService,
			ISubprogramProductIndicatorService subprogramProductIndicatorService, ISubprogramUnitService subprogramUnitService)
	{
		this.actionService = actionService;
		this.subprogramService = subprogramService;
		this.institutionService = institutionService;
		this.subprogramProductIndicatorService = subprogramProductIndicatorService;
		this.subprogramUnitService = subprogramUnitService;
	}

	public String prepareNewActionPlanned()
	{
		if (selected == null || selected.getId() == null)
		{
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
			for (ActionPlannedEntity p : list)
			{
				if (p.getPlannedValue() != null && Boolean.TRUE.equals(p.getActive()) && p.getYear() != null && p.getYear() == year)
				{
					total = total.add(p.getPlannedValue());
				}
			}
		}
		return total;
	}

	public BigDecimal getBudgetedTotal()
	{
		BigDecimal total = BigDecimal.ZERO;
		List<ActionBudgetEntity> list = actionBudgetService.findAll();
		if (list != null)
		{
			for (ActionBudgetEntity b : list)
			{
				if (b != null && b.getApproved_amount() != null)
				{
					total = total.add(b.getApproved_amount());
				}
			}
		}
		return total;
	}

	public BigDecimal plannedTotalByAction(Long actionId)
	{
		if (actionId == null)
		{
			return BigDecimal.ZERO;
		}
		BigDecimal total = BigDecimal.ZERO;
		List<ActionPlannedEntity> list = actionPlannedService.findByActionId(actionId);
		if (list == null)
		{
			return BigDecimal.ZERO;
		}
		for (ActionPlannedEntity p : list)
		{
			if (p != null && p.getPlannedValue() != null)
			{
				total = total.add(p.getPlannedValue());
			}
		}
		return total;
	}

	public BigDecimal budgetedTotalByAction(Long actionId)
	{
		if (actionId == null)
		{
			return BigDecimal.ZERO;
		}
		BigDecimal total = BigDecimal.ZERO;
		List<ActionBudgetEntity> list = actionBudgetService.findByActionId(actionId);
		if (list == null)
		{
			return BigDecimal.ZERO;
		}
		for (ActionBudgetEntity b : list)
		{
			if (b != null && b.getApproved_amount() != null)
			{
				total = total.add(b.getApproved_amount());
			}
		}
		return total;
	}

	public void refreshItems()
	{
		items = null;
		filteredItems = null;
	}

	public List<ProductIndicatorEntity> getProductIndicators()
	{
		if (productIndicators == null)
		{
			productIndicators = new ArrayList<>();
			if (selectedUgbId == null)
			{
				return productIndicators;
			}
			List<SubprogramEntity> allSubprograms = subprogramService.findAll(currentYear);
			if (allSubprograms == null)
			{
				return productIndicators;
			}
			for (SubprogramEntity sub : allSubprograms)
			{
				if (sub == null || sub.getId() == null)
				{
					continue;
				}
				if (!isUgbAssociated(sub.getId()))
				{
					continue;
				}
				List<SubprogramProductIndicatorEntity> assocList = subprogramProductIndicatorService.findBySubprogram(sub.getId());
				if (assocList == null)
				{
					continue;
				}
				for (SubprogramProductIndicatorEntity assoc : assocList)
				{
					if (assoc == null || assoc.getProductIndicator() == null || assoc.getProductIndicator().getId() == null)
					{
						continue;
					}
					ProductIndicatorEntity pi = assoc.getProductIndicator();
					boolean jaExiste = false;
					for (ProductIndicatorEntity p : productIndicators)
					{
						if (p != null && p.getId() != null && p.getId().equals(pi.getId()))
						{
							jaExiste = true;
							break;
						}
					}
					if (!jaExiste)
					{
						productIndicators.add(pi);
					}
				}
			}
		}
		return productIndicators;
	}

	private boolean isUgbAssociated(Long subprogramId)
	{
		if (selectedUgbId == null || subprogramId == null)
		{
			return false;
		}
		List<SubprogramUnitEntity> units = subprogramUnitService.findBySubprogramId(subprogramId);
		if (units == null)
		{
			return false;
		}
		for (SubprogramUnitEntity u : units)
		{
			if (u == null || u.getInstitution() == null || u.getInstitution().getId() == null)
			{
				continue;
			}
			if (selectedUgbId.equals(u.getInstitution().getId()))
			{
				return true;
			}
		}
		return false;
	}

	private SubprogramEntity findSubprogramByIndicator(Long productIndicatorId)
	{
		if (productIndicatorId == null || selectedUgbId == null)
		{
			return null;
		}
		List<SubprogramEntity> allSubprograms = subprogramService.findAll(currentYear);
		if (allSubprograms == null)
		{
			return null;
		}
		for (SubprogramEntity sub : allSubprograms)
		{
			if (sub == null || sub.getId() == null)
			{
				continue;
			}
			if (!isUgbAssociated(sub.getId()))
			{
				continue;
			}
			List<SubprogramProductIndicatorEntity> assocList = subprogramProductIndicatorService.findBySubprogram(sub.getId());
			if (assocList == null)
			{
				continue;
			}
			for (SubprogramProductIndicatorEntity assoc : assocList)
			{
				if (assoc != null && assoc.getProductIndicator() != null && productIndicatorId.equals(assoc.getProductIndicator().getId()))
				{
					return sub;
				}
			}
		}
		return null;
	}

	private ProductIndicatorEntity findProductIndicatorById(Long productIndicatorId)
	{
		if (productIndicatorId == null)
		{
			return null;
		}
		for (ProductIndicatorEntity p : getProductIndicators())
		{
			if (p != null && productIndicatorId.equals(p.getId()))
			{
				return p;
			}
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
			items = actionService.findAll();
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
		{
			subprograms = subprogramService.findAll(currentYear);
		}
		return subprograms;
	}

	public List<InstitutionEntity> getUgbs()
	{
		if (ugbs == null)
		{
			ugbs = institutionService.findAll();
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
		} else
		{
			if (selected == null)
			{
				selected = new ActionEntity();
			}
			if (selected.getId() == null && selected.getCode() == null && selected.getDescription() == null)
			{
				sectorAcronym = null;
				if ("ACTIVIDADE".equalsIgnoreCase(typeParam))
				{
					selected.setType(ActionTypeEnum.ACTIVIDADE);
				} else if ("PROJECTO".equalsIgnoreCase(typeParam))
				{
					selected.setType(ActionTypeEnum.PROJECTO);
				}
			}
		}
		selectedSubprogramId = selected.getSubprogram() != null ? selected.getSubprogram().getId() : null;
		selectedUgbId = selected.getUgb() != null ? selected.getUgb().getId() : null;
		selectedProductIndicatorId = selected.getProductIndicator() != null ? selected.getProductIndicator().getId() : null;
		if (selectedUgbId != null)
		{
			productIndicators = null;
			getProductIndicators();
		}
		if (selectedUgbId != null)
		{
			InstitutionEntity ugb = institutionService.findById(selectedUgbId).orElse(null);
			if (ugb != null)
			{
				sectorAcronym = resolveSectorAcronym(ugb);
			}
		}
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
		returningFromConfirm = false;
		resetForNew(null);
		this.id = item.getId();
		this.typeParam = null;
		return "/pages/monitoring/action-include?faces-redirect=true&id=" + item.getId();
	}

	public String goToView(ActionEntity item)
	{
		return "/pages/monitoring/action-view?faces-redirect=true&id=" + item.getId();
	}

	public String getSubprogramLabel()
	{
		if (selected == null || selected.getSubprogram() == null)
		{
			return null;
		}
		return selected.getSubprogram().getCode() + " - " + selected.getSubprogram().getName();
	}

	public String getProgramLabel()
	{
		if (selected == null || selected.getSubprogram() == null || selected.getSubprogram().getProgram() == null)
		{
			return null;
		}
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
		if ("ACTIVIDADE".equalsIgnoreCase(type))
		{
			selected.setType(ActionTypeEnum.ACTIVIDADE);
		} else if ("PROJECTO".equalsIgnoreCase(type))
		{
			selected.setType(ActionTypeEnum.PROJECTO);
		}
		selected.setStatus("ACTIVE");
		selected.setActive(true);
	}

	public String goToConfirm()
	{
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
		{
			return "/pages/monitoring/action-include?faces-redirect=true&id=" + id;
		}
		if (selected.getType() != null)
		{
			return "/pages/monitoring/action-include?faces-redirect=true&type=" + selected.getType();
		}
		return "/pages/monitoring/action-include?faces-redirect=true";
	}

	public String save()
	{
		if (!doSave())
		{
			return null;
		}
		returningFromConfirm = false;
		return "/pages/monitoring/action?faces-redirect=true";
	}

	private Long getCurrentUserId()
	{
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal()))
		{
			return null;
		}
		String login = auth.getName();
		UserAccountEntity user = userAccountService.findByEmail(login).orElse(null);
		if (user == null)
		{
			user = userAccountService.findByUsername(login).orElse(null);
		}
		return user != null ? user.getId() : null;
	}

	public void toggleStatus(ActionEntity item)
	{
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
		{
			generateCode();
		}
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
		{
			selected.setUgb(institutionService.findById(selectedUgbId).orElse(null));
		} else
		{
			selected.setUgb(null);
		}
		if (selected.getYear() == null)
		{
			selected.setYear(currentYear);
		}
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
			{
				return ugb.getMainUnit().getSector().getAcronym().trim().toUpperCase();
			}
		} catch (Exception e)
		{
		}
		if (ugb.getCode() != null && ugb.getCode().length() >= 3)
		{
			return ugb.getCode().substring(0, 3).toUpperCase();
		}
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
		for (ActionEntity a : getItems())
		{
			if (a == null || a.getCode() == null)
			{
				continue;
			}
			if (a.getUgb() == null || !selectedUgbId.equals(a.getUgb().getId()))
			{
				continue;
			}
			if (a.getType() != type)
			{
				continue;
			}
			if (!a.getCode().startsWith(prefix))
			{
				continue;
			}
			if (selected.getId() != null && selected.getId().equals(a.getId()))
			{
				continue;
			}
			String suffix = a.getCode().substring(prefix.length());
			try
			{
				int n;
				if (type == ActionTypeEnum.PROJECTO)
				{
					n = Integer.parseInt(suffix);
				} else
				{
					n = Integer.parseInt(suffix.replace("OF", ""));
				}
				if (n > max)
				{
					max = n;
				}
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
		return "/pages/monitoring/action-target?faces-redirect=true&actionId=" + selected.getId();
	}

	public void saveEstado(ActionEntity item)
	{
		if (item == null || item.getId() == null)
		{
			return;
		}
		item.setUpdated_by_id(getCurrentUserId());
		item.applyAudit(getCurrentUserId(), false);
		actionService.save(item);
		items = null;
		filteredItems = null;
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso",
				"Estado da acção " + item.getCode() + " alterado para " + (item.getEstado() != null ? item.getEstado().getLabel() : "-") + "."));
	}

	public long getConcluidoCount()
	{
		return getItems().stream().filter(a -> a.getEstado() == ActionEstadoEnum.CONCLUIDO).count();
	}

	public ActionEntity getEstadoItem()
	{
		return estadoItem;
	}

	public void setEstadoItem(ActionEntity estadoItem)
	{
		this.estadoItem = estadoItem;
	}

	public ActionEstadoEnum getNovoEstado()
	{
		return novoEstado;
	}

	public void setNovoEstado(ActionEstadoEnum novoEstado)
	{
		this.novoEstado = novoEstado;
	}

	public void openChangeEstado(ActionEntity item)
	{
		this.estadoItem = item;
		this.novoEstado = item != null ? item.getEstado() : null;
	}

	public void confirmChangeEstado()
	{
		if (estadoItem == null || novoEstado == null)
		{
			return;
		}
		estadoItem.setEstado(novoEstado);
		saveEstado(estadoItem);
		estadoItem = null;
		novoEstado = null;
	}

	public long getEmCursoCount()
	{
		return getItems().stream().filter(a -> a.getEstado() == ActionEstadoEnum.EM_CURSO).count();
	}

	public long getPlanificadaCount()
	{
		return getItems().stream().filter(a -> a.getEstado() == ActionEstadoEnum.PLANIFICADA).count();
	}

	public long getAtrasadaCount()
	{
		return getItems().stream().filter(a -> a.getEstado() == ActionEstadoEnum.ATRASADA).count();
	}

	public String fundingSourceByAction(Long actionId)
	{
		if (actionId == null)
		{
			return "-";
		}
		List<ActionBudgetEntity> budgets = actionBudgetService.findByActionId(actionId);
		if (budgets == null || budgets.isEmpty())
		{
			return "-";
		}
		ActionBudgetEntity first = budgets.get(0);
		if (first == null || first.getFunding_source() == null)
		{
			return "-";
		}

		if (first.getFunding_source().getName() != null)
		{
			return first.getFunding_source().getName();
		}
		return "-";
	}

	public String prepareNewActionPlanneds()
	{
		if (selected == null || selected.getId() == null)
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Seleccione primeiro uma acção."));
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
		return "/pages/monitoring/action-budget?faces-redirect=true&actionId=" + selected.getId();
	}

	public String prepareActionBudget()
	{
		if (selected == null || selected.getId() == null)
		{
			return null;
		}
		return actionBudgetBean.prepareForAction(selected.getId());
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

	public ActionEstadoEnum[] getEstados()
	{
		return ActionEstadoEnum.values();
	}

}