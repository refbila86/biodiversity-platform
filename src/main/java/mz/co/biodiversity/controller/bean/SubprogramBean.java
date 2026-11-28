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

	@PostConstruct
	public void init()
	{
		load();
	}

	public void load()
	{
		items = subprogramService.findAll();
		programs = programService.findAll();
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

	public void save()
	{
		try
		{
			subprogramService.save(selected);
			load();
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Subprograma guardado com sucesso."));
		} catch (Exception e)
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Erro ao guardar subprograma: " + e.getMessage()));
			FacesContext.getCurrentInstance().validationFailed();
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

	public void onRowDblSelect(SelectEvent<SubprogramEntity> event)
	{
		// duplo clique abre a view, igual ao programa
		// se o teu ProgramBean faz redirect, copia a mesma linha
	}

	public void toggleStatus(SubprogramEntity item)
	{
		item.setStatus("ACTIVE".equals(item.getStatus()) ? "INACTIVE" : "ACTIVE");
		subprogramService.save(item);
		load();
	}

	public String goToIndicators()
	{
		// igual ao ProgramBean.goToIndicators(), só muda o destino
		return "/pages/planning/subprogram-product-indicator?subprogramId=" + selected.getId() + "&faces-redirect=true";
	}

	public String goToObjectives()
	{
		// igual ao ProgramBean.goToObjectives(), só muda o destino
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
}