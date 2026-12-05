package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import mz.co.biodiversity.model.entity.StrategicInstrumentEntity;
import mz.co.biodiversity.model.entity.TargetEntity;
import mz.co.biodiversity.model.entity.UserAccountEntity;
import mz.co.biodiversity.service.IStrategicInstrumentService;
import mz.co.biodiversity.service.ITargetService;
import mz.co.biodiversity.service.IUserAccountService;

@Component("targetBean")
@Scope("session")
public class TargetBean implements Serializable
{
	private static final long serialVersionUID = 1L;

	private final ITargetService targetService;
	private final IStrategicInstrumentService strategicInstrumentService;

	private TargetEntity selected = new TargetEntity();
	private Long id;
	private List<TargetEntity> items;
	private List<TargetEntity> filteredItems;
	private List<StrategicInstrumentEntity> strategicInstruments;

	private Long selectedStrategicInstrumentId;
	private int currentYear = java.time.LocalDate.now().getYear();

	@Autowired
	private IUserAccountService userAccountService;

	public TargetBean(ITargetService targetService, IStrategicInstrumentService strategicInstrumentService)
	{
		this.targetService = targetService;
		this.strategicInstrumentService = strategicInstrumentService;
	}

	// ================= LOAD =================

	public void load()
	{
		strategicInstruments = null;
		if (id != null)
		{
			selected = targetService.findById(id).orElse(new TargetEntity());
		} else
		{
			if (selected == null)
			{
				selected = new TargetEntity();
			}
			if (selected.getId() == null && selected.getCode() == null && selected.getDescription() == null)
			{
				selected.setActive(true);
			}
		}
		selectedStrategicInstrumentId = selected.getStrategic_instrument_id() != null
				? selected.getStrategic_instrument_id().getId()
				: null;
	}

	// ================= NAVEGAÇÃO =================

	public String prepareNew()
	{
		this.id = null;
		this.selected = new TargetEntity();
		this.selectedStrategicInstrumentId = null;
		this.strategicInstruments = null;
		selected.setActive(true);
		return "/pages/strategy/targets-include?faces-redirect=true";

	}

	public String prepareEdit(TargetEntity item)
	{
		this.id = item.getId();
		this.selected = new TargetEntity();
		return "/pages/strategy/targets-include?faces-redirect=true&id=" + item.getId();

	}

	public String goToView(TargetEntity item)
	{
		return "/pages/strategy/targets-view?faces-redirect=true&id=" + item.getId();

	}

	// ================= LISTA / CONTADORES =================

	public List<TargetEntity> getItems()
	{
		if (items == null)
		{
			items = targetService.findAll();
		}
		return items;
	}

	public List<TargetEntity> getFilteredItems()
	{
		return filteredItems;
	}

	public void setFilteredItems(List<TargetEntity> filteredItems)
	{
		this.filteredItems = filteredItems;
	}

	public List<StrategicInstrumentEntity> getStrategicInstruments()
	{
		if (strategicInstruments == null)
		{
			strategicInstruments = strategicInstrumentService.findAll();
		}
		return strategicInstruments;
	}

	public long getTotalCount()
	{
		return getItems().size();
	}

	public boolean isActive(TargetEntity item)
	{
		return item != null && Boolean.TRUE.equals(item.getActive());
	}

	public long getActiveCount()
	{
		return getItems().stream().filter(this::isActive).count();
	}

	public long getInactiveCount()
	{
		return getItems().size() - getActiveCount();
	}

	// ================= CÓDIGO AUTOMÁTICO =================

	public void onStrategicInstrumentChange()
	{
		if (selectedStrategicInstrumentId != null)
		{
			selected.setStrategic_instrument_id(
					strategicInstrumentService.findById(selectedStrategicInstrumentId).orElse(null));
		} else
		{
			selected.setStrategic_instrument_id(null);
		}
		generateCode();
	}

	private void generateCode()
	{
		if (selected.getStrategic_instrument_id() == null
				|| selected.getStrategic_instrument_id().getAcronym() == null
				|| selected.getStrategic_instrument_id().getAcronym().trim().isEmpty())
		{
			selected.setCode(null);
			return;
		}
		String acronym = selected.getStrategic_instrument_id().getAcronym().trim().toUpperCase();
		int year = java.time.LocalDate.now().getYear();
		int next = nextSequence(acronym, year);
		// Ex: META + 2026 + 001 -> META2026001
		selected.setCode(acronym + year + String.format("%03d", next));
	}

	private int nextSequence(String acronym, int year)
	{
		String prefix = acronym + year;
		int max = 0;
		for (TargetEntity t : getItems())
		{
			if (t == null || t.getCode() == null)
			{
				continue;
			}
			if (!t.getCode().startsWith(prefix))
			{
				continue;
			}
			if (selected.getId() != null && selected.getId().equals(t.getId()))
			{
				continue;
			}
			try
			{
				String suffix = t.getCode().substring(prefix.length());
				int n = Integer.parseInt(suffix);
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

	// ================= SAVE =================

	public String save()
	{
		if (!doSave())
		{
			return null;
		}
		return "/pages/strategy/targets?faces-redirect=true";

	}

	private boolean doSave()
	{
		if (selectedStrategicInstrumentId == null)
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Seleccione o instrumento estratégico."));
			FacesContext.getCurrentInstance().validationFailed();
			return false;
		}
		if (selected.getDescription() == null || selected.getDescription().trim().isEmpty())
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "A descrição é obrigatória."));
			FacesContext.getCurrentInstance().validationFailed();
			return false;
		}
		if (selected.getStart_date() != null && selected.getEnd_date() != null && selected.getEnd_date().isBefore(selected.getStart_date()))
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "A data de fim não pode ser antes da data de início."));
			FacesContext.getCurrentInstance().validationFailed();
			return false;
		}

		// Aplica o instrumento escolhido
		if (selectedStrategicInstrumentId != null)
		{
			selected.setStrategic_instrument_id(
					strategicInstrumentService.findById(selectedStrategicInstrumentId).orElse(null));
		}

		// Código: sempre gerado, nunca digitado
		// Se já existe (edição), mantém. Se é novo ou vazio, gera.
		if (selected.getId() == null || selected.getCode() == null || selected.getCode().trim().isEmpty())
		{
			generateCode();
		}
		if (selected.getCode() == null || selected.getCode().trim().isEmpty())
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Seleccione o instrumento estratégico para gerar o código."));
			FacesContext.getCurrentInstance().validationFailed();
			return false;
		}
		selected.setCode(selected.getCode().trim().toUpperCase());

		// Estado
		if (selected.getActive() == null)
		{
			selected.setActive(true);
		}

		// === GRAVAR ANO E ID DO USER — IGUAL À ACÇÃO ===
		if (selected.getYear() == null)
		{
			selected.setYear(currentYear);
		}
		Long userId = getCurrentUserId();
		selected.setCreated_by_id(selected.getCreated_by_id() != null ? selected.getCreated_by_id() : userId);
		selected.setUpdated_by_id(userId);
		selected.applyAudit(userId, selected.getId() == null);

		selected = targetService.save(selected);
		items = null;
		filteredItems = null;
		selectedStrategicInstrumentId = null;
		strategicInstruments = null;
		return true;
	}

	public void toggleStatus(TargetEntity item)
	{
		if (isActive(item))
		{
			item.setActive(false);
		} else
		{
			item.setActive(true);
		}
		// Grava quem alterou
		item.applyAudit(getCurrentUserId(), false);
		targetService.save(item);
		items = null;
		filteredItems = null;
	}

	public void delete(Long id)
	{
		targetService.deleteById(id);
		items = null;
		filteredItems = null;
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

	// ================= GETTERS / SETTERS =================

	public TargetEntity getSelected()
	{
		return selected;
	}

	public void setSelected(TargetEntity selected)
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

	public Long getSelectedStrategicInstrumentId()
	{
		return selectedStrategicInstrumentId;
	}

	public void setSelectedStrategicInstrumentId(Long selectedStrategicInstrumentId)
	{
		this.selectedStrategicInstrumentId = selectedStrategicInstrumentId;
	}

	public int getCurrentYear()
	{
		return currentYear;
	}
}