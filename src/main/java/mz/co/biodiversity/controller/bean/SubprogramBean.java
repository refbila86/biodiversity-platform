package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.primefaces.event.SelectEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import mz.co.biodiversity.model.entity.ProgramEntity;
import mz.co.biodiversity.model.enums.SubprogramTypeEnum;
import mz.co.biodiversity.model.entity.SubprogramEntity;
import mz.co.biodiversity.service.IProgramService;
import mz.co.biodiversity.service.ISubprogramService;

@Component
@Scope("session")
public class SubprogramBean implements Serializable
{

	private static final long serialVersionUID = 1L;

	@Autowired
	private ISubprogramService subprogramService;

	@Autowired
	private IProgramService programService;

	private List<SubprogramEntity> items;
	private List<ProgramEntity> programs;
	private SubprogramEntity selected;
	private Long id;

	@PostConstruct
	public void init()
	{
		load();
	}

	public void load()
	{
		items = subprogramService.findAll();
		programs = programService.findOnlyActive();
	}

	// ------------------------------------------------------------------
	// Chamado pelo subprogram-include.xhtml
	// ------------------------------------------------------------------
	public String loadSelected()
	{
		if (id != null)
		{
			selected = subprogramService.findById(id);
			if (selected == null)
				selected = new SubprogramEntity();
		} else
		{
			selected = new SubprogramEntity();
			selected.setActive(true);
		}

		// ✅ SEMPRE vai buscar os activos — sem cache, senão o inactivado continua a
		programs = programService.findOnlyActive();

		// ✅ Mas se estás a EDITAR um subprograma cujo programa entretanto foi

		if (selected != null && selected.getProgram() != null && selected.getProgram().getId() != null)
		{
			boolean jaEsta = programs.stream().anyMatch(p -> p.getId() != null && p.getId().equals(selected.getProgram().getId()));
			if (!jaEsta)
				programs.add(selected.getProgram());
		}

		return null;
	}

	public void prepareNew()
	{
		selected = new SubprogramEntity();
		selected.setActive(true);
	}

	public void prepareEdit(SubprogramEntity item)
	{
		selected = subprogramService.findById(item.getId());
	}

	// ------------------------------------------------------------------
	// SÓ SUBPROGRAMA - sem objectivos, sem indicadores aqui
	// ------------------------------------------------------------------
	public String save()
	{
		// Validação igual ao ProgramBean
		if (selected == null || selected.getProgram() == null)
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Cada subprograma deve estar associado a um programa."));
			return null;
		}

		if (selected.getCode() != null)
			selected.setCode(selected.getCode().trim().toUpperCase());

		if (selected.getCode() == null || !selected.getCode().matches("^[A-Z]{3}(0[1-9]|[1-9][0-9])$"))
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro",
					"Código inválido. Use o formato ###NN: 3 letras maiúsculas + números de 01 a 99. Ex: ABC12"));
			return null;
		}

		try
		{
			if (selected.getStatus() == null)
				selected.setStatus("ACTIVE");

			subprogramService.save(selected);
			items = null;
			return "/pages/planning/subprograms?faces-redirect=true";
		} catch (Exception e)
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Erro ao guardar subprograma: " + e.getMessage()));
			return null;
		}
	}

	public void delete(Long id)
	{
		try
		{
			subprogramService.delete(id);
			load();
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Subprograma eliminado com sucesso."));
		} catch (Exception e)
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Erro ao eliminar subprograma: " + e.getMessage()));
		}
	}

	public long getTotalCount()
	{
		return items == null ? 0 : items.size();
	}

	public long getActiveCount()
	{
		if (items == null)
			return 0;
		return items.stream().filter(i -> Boolean.TRUE.equals(i.getActive())).count();
	}

	public long getInactiveCount()
	{
		if (items == null)
			return 0;
		return items.stream().filter(i -> !Boolean.TRUE.equals(i.getActive())).count();
	}

	public String formatDate(LocalDate date)
	{
		return date == null ? "—" : date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
	}

	public void onRowDblSelect(SelectEvent<SubprogramEntity> event) throws java.io.IOException
	{
		SubprogramEntity s = event.getObject();
		if (s != null && s.getId() != null)
		{
			FacesContext.getCurrentInstance().getExternalContext().redirect("subprogram-include.xhtml?id=" + s.getId());
		}
	}

	public void toggleStatus(SubprogramEntity item)
	{
		item.setStatus("ACTIVE".equals(item.getStatus()) ? "INACTIVE" : "ACTIVE");
		subprogramService.save(item);
		load();
	}

	public String goToIndicators()
	{
		if (selected == null || selected.getId() == null)
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_WARN, "Atenção", "Clica primeiro numa linha para selecionar um subprograma."));
			return null;
		}
		return "/pages/planning/subprogram-product-indicator?subprogramId=" + selected.getId() + "&faces-redirect=true";
	}

	public String goToObjectives()
	{
		if (selected == null || selected.getId() == null)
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

	public List<SubprogramEntity> getItems()
	{
		return items;
	}

	public void setItems(List<SubprogramEntity> items)
	{
		this.items = items;
	}

	public List<ProgramEntity> getPrograms()
	{
		return programs;
	}

	public void setPrograms(List<ProgramEntity> programs)
	{
		this.programs = programs;
	}

	public SubprogramEntity getSelected()
	{
		return selected;
	}

	public void setSelected(SubprogramEntity selected)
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
}