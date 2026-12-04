package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.util.List;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import mz.co.biodiversity.model.entity.StrategicInstrumentEntity;
import mz.co.biodiversity.model.entity.TargetEntity;
import mz.co.biodiversity.service.IStrategicInstrumentService;
import mz.co.biodiversity.service.ITargetService;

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
	private boolean returningFromConfirm = false;

	public TargetBean(ITargetService targetService, IStrategicInstrumentService strategicInstrumentService)
	{
		this.targetService = targetService;
		this.strategicInstrumentService = strategicInstrumentService;
	}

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

	public long getActiveCount()
	{
		return getItems().stream().filter(t -> t.getActive() != null && t.getActive()).count();
	}

	public long getInactiveCount()
	{
		return getItems().size() - getActiveCount();
	}

	public void load()
	{
		if (returningFromConfirm)
		{
			returningFromConfirm = false;
			return;
		}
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
		}
		selectedStrategicInstrumentId = selected.getStrategic_instrument_id() != null ? selected.getStrategic_instrument_id().getId() : null;
	}

	public String prepareNew()
	{
		returningFromConfirm = false;
		resetForNew();
		return "/pages/strategy/targets-include?faces-redirect=true";
	}

	public String prepareEdit(TargetEntity item)
	{
		returningFromConfirm = false;
		resetForNew();
		this.id = item.getId();
		return "/pages/strategy/targets-include?faces-redirect=true&id=" + item.getId();
	}

	public String goToView(TargetEntity item)
	{
		return "/pages/strategy/targets-view?faces-redirect=true&id=" + item.getId();
	}

	private void resetForNew()
	{
		this.id = null;
		this.selected = new TargetEntity();
		this.selectedStrategicInstrumentId = null;
		this.strategicInstruments = null;
		selected.setActive(true);
	}

	public String goToConfirm()
	{
		if (selectedStrategicInstrumentId == null)
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Selecione o Instrumento Estratégico."));
			return null;
		}
		if (selected.getCode() == null || selected.getCode().trim().isEmpty())
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "O código é obrigatório."));
			return null;
		}
		if (selected.getDescription() == null || selected.getDescription().trim().isEmpty())
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "A descrição é obrigatória."));
			return null;
		}
		if (selected.getStart_date() != null && selected.getEnd_date() != null && selected.getEnd_date().isBefore(selected.getStart_date()))
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "A data de fim não pode ser antes da data de início."));
			return null;
		}
		applyStrategicInstrument();
		returningFromConfirm = true;
		return "/pages/strategy/targets-confirm?faces-redirect=true";
	}

	public String backToInclude()
	{
		returningFromConfirm = true;
		if (id != null)
		{
			return "/pages/strategy/targets-include?faces-redirect=true&id=" + id;
		}
		return "/pages/strategy/targets-include?faces-redirect=true";
	}

	public String save()
	{
		if (!doSave())
		{
			return null;
		}
		returningFromConfirm = false;
		return "/pages/strategy/targets?faces-redirect=true";
	}

	private boolean doSave()
	{
		if (selectedStrategicInstrumentId == null)
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Selecione o Instrumento Estratégico."));
			FacesContext.getCurrentInstance().validationFailed();
			return false;
		}
		if (selected.getCode() == null || selected.getCode().trim().isEmpty())
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "O código é obrigatório."));
			FacesContext.getCurrentInstance().validationFailed();
			return false;
		}
		if (selected.getDescription() == null || selected.getDescription().trim().isEmpty())
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "A descrição é obrigatória."));
			FacesContext.getCurrentInstance().validationFailed();
			return false;
		}
		applyStrategicInstrument();
		selected.setCode(selected.getCode().trim().toUpperCase());
		selected = targetService.save(selected);
		items = null;
		filteredItems = null;
		selectedStrategicInstrumentId = null;
		strategicInstruments = null;
		return true;
	}

	private void applyStrategicInstrument()
	{
		if (selectedStrategicInstrumentId != null)
		{
			selected.setStrategic_instrument_id(strategicInstrumentService.findById(selectedStrategicInstrumentId).orElse(null));
		} else
		{
			selected.setStrategic_instrument_id(null);
		}
	}

	public void onStrategicInstrumentChange()
	{
		applyStrategicInstrument();
	}

	public void toggleStatus(TargetEntity item)
	{
		if (item.getActive() != null && item.getActive())
		{
			item.setActive(false);
		} else
		{
			item.setActive(true);
		}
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
}