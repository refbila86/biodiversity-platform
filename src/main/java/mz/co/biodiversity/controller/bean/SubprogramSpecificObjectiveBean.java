package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import mz.co.biodiversity.model.entity.SubprogramSpecificObjectiveEntity;
import mz.co.biodiversity.model.entity.SubprogramEntity;
import mz.co.biodiversity.service.ISubprogramSpecificObjectiveService;
import mz.co.biodiversity.service.ISubprogramService;

@Component("subprogramSpecificObjectiveBean")
@Scope("session")
public class SubprogramSpecificObjectiveBean implements Serializable
{

	private static final long serialVersionUID = 1L;

	@Autowired
	private ISubprogramSpecificObjectiveService service;

	@Autowired
	private ISubprogramService subprogramService;

	private SubprogramEntity subprogram;
	private Long subprogramId;

	// Lista em memória — só grava no Confirmar
	private List<DisplayItem> displayItems = new ArrayList<>();

	// Campos do form de novo objectivo
	private String newDescription;
	private Integer newYear;

	public static class DisplayItem implements Serializable
	{
		private static final long serialVersionUID = 1L;
		private Long id; // null = novo, ainda não gravado
		private String description;
		private Integer year;
		private String status = "ACTIVE";
		private boolean pending;

		public Long getId()
		{
			return id;
		}

		public void setId(Long id)
		{
			this.id = id;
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

		public boolean isPending()
		{
			return pending;
		}

		public void setPending(boolean pending)
		{
			this.pending = pending;
		}
	}

	public int getTotalCount()
	{
		return getAssociatedCount();
	}

	public String goBack()
	{
		return closeForm();
	}

	public void init()
	{
		if (subprogram != null && subprogramId != null && subprogram.getId().equals(subprogramId) && displayItems != null && !displayItems.isEmpty())
			return; // Voltar da confirmação sem perder o que ainda não gravou

		if (subprogramId != null)
			subprogram = subprogramService.findById(subprogramId);
		else
			subprogram = null;

		displayItems = new ArrayList<>();
		if (subprogram != null)
		{
			for (SubprogramSpecificObjectiveEntity e : service.findBySubprogram(subprogram.getId()))
			{
				DisplayItem item = new DisplayItem();
				item.setId(e.getId());
				item.setDescription(e.getDescription());
				item.setYear(e.getYear());
				item.setStatus(e.getStatus() != null ? e.getStatus() : "ACTIVE");
				item.setPending(false);
				displayItems.add(item);
			}
		}
		newDescription = null;
		newYear = LocalDate.now().getYear();
	}

	// Adiciona à lista — NÃO grava
	public void add()
	{
		if (newDescription == null || newDescription.isBlank())
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, "Atenção", "Escreve a descrição do objectivo."));
			return;
		}
		DisplayItem item = new DisplayItem();
		item.setDescription(newDescription.trim());
		item.setYear(newYear != null ? newYear : LocalDate.now().getYear());
		item.setStatus("ACTIVE");
		item.setPending(true);
		displayItems.add(item);
		newDescription = null;
		newYear = LocalDate.now().getYear();
	}

	public void toggleStatus(DisplayItem row)
	{
		if (row == null)
			return;
		row.setStatus("ACTIVE".equals(row.getStatus()) ? "INACTIVE" : "ACTIVE");
	}

	public void delete(DisplayItem row)
	{
		if (row != null)
			displayItems.remove(row);
	}

	public String goToConfirm()
	{
		if (displayItems == null || displayItems.isEmpty())
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_WARN, "Atenção", "Adiciona pelo menos um objectivo antes de continuar."));
			return null;
		}
		return "/pages/planning/subprogram-specific-objectives-confirm?subprogramId=" + subprogramId + "&faces-redirect=true";
	}

	public String goBackToObjectives()
	{
		if (subprogramId == null && subprogram != null)
			subprogramId = subprogram.getId();
		return "/pages/planning/subprogram-specific-objectives?subprogramId=" + subprogramId + "&faces-redirect=true";
	}

	public String closeForm()
	{
		return "/pages/planning/subprograms?faces-redirect=true";
	}

	// SÓ AQUI grava — igual ao do Indicador
	public String confirm()
	{
		if (subprogram == null)
			return null;
		try
		{
			List<SubprogramSpecificObjectiveEntity> existing = service.findBySubprogram(subprogram.getId());

			// Apaga os removidos
			for (SubprogramSpecificObjectiveEntity e : existing)
			{
				boolean stillThere = displayItems.stream().anyMatch(i -> e.getId().equals(i.getId()));
				if (!stillThere)
					service.deleteById(e.getId());
			}

			// Grava novos + actualiza status dos existentes
			for (DisplayItem item : displayItems)
			{
				if (item.getId() == null)
				{
					SubprogramSpecificObjectiveEntity e = new SubprogramSpecificObjectiveEntity();
					e.setSubprogram(subprogram);
					e.setDescription(item.getDescription());
					e.setYear(item.getYear());
					e.setStatus(item.getStatus());
					e.setActive("ACTIVE".equals(item.getStatus()));
					service.save(e);
				} else
				{
					SubprogramSpecificObjectiveEntity e = service.findById(item.getId()).orElse(null);
					if (e != null)
					{
						e.setDescription(item.getDescription());
						e.setYear(item.getYear());
						e.setStatus(item.getStatus());
						e.setActive("ACTIVE".equals(item.getStatus()));
						service.save(e);
					}
				}
			}
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Objectivos gravados com sucesso."));
			return "/pages/planning/subprograms?faces-redirect=true";
		} catch (Exception e)
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Erro ao gravar: " + e.getMessage()));
			return null;
		}
	}

	public String formatDate(java.time.LocalDate date)
	{
		if (date == null)
			return "—";
		return date.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
	}

	public int getAssociatedCount()
	{
		return displayItems == null ? 0 : displayItems.size();
	}

	public int getActiveCount()
	{
		return (int) displayItems.stream().filter(i -> "ACTIVE".equals(i.getStatus())).count();
	}

	public int getInactiveCount()
	{
		return (int) displayItems.stream().filter(i -> !"ACTIVE".equals(i.getStatus())).count();
	}

	public SubprogramEntity getSubprogram()
	{
		return subprogram;
	}

	public void setSubprogram(SubprogramEntity subprogram)
	{
		this.subprogram = subprogram;
	}

	public Long getSubprogramId()
	{
		return subprogramId;
	}

	public void setSubprogramId(Long subprogramId)
	{
		this.subprogramId = subprogramId;
	}

	public List<DisplayItem> getDisplayItems()
	{
		return displayItems;
	}

	public void setDisplayItems(List<DisplayItem> displayItems)
	{
		this.displayItems = displayItems;
	}

	public String getNewDescription()
	{
		return newDescription;
	}

	public void setNewDescription(String newDescription)
	{
		this.newDescription = newDescription;
	}

	public Integer getNewYear()
	{
		return newYear;
	}

	public void setNewYear(Integer newYear)
	{
		this.newYear = newYear;
	}
}