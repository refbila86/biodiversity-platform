package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.util.List;

import org.primefaces.PrimeFaces;
import org.springframework.context.annotation.Scope;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import mz.co.biodiversity.model.entity.SectorEntity;
import mz.co.biodiversity.service.ISectorService;

@Component
@Scope("view")
public class SectorBean implements Serializable
{
	private static final long serialVersionUID = 1L;

	private final ISectorService service;
	private List<SectorEntity> items;
	private SectorEntity selected = new SectorEntity();

	public SectorBean(ISectorService service)
	{
		this.service = service;
	}

	@PostConstruct
	public void init()
	{
		loadItems();
	}

	private void loadItems()
	{
		items = service.findAll();
	}

	public List<SectorEntity> getItems()
	{
		if (items == null)
			loadItems();
		return items;
	}

	public SectorEntity getSelected()
	{
		if (selected == null)
			selected = new SectorEntity();
		return selected;
	}

	public void setSelected(SectorEntity selected)
	{
		this.selected = selected;
	}

	// ---------- Contadores ----------
	public int getTotalCount()
	{
		return getItems().size();
	}

	public long getActiveCount()
	{
		return getItems().stream().filter(s -> s != null && Boolean.TRUE.equals(s.getActive())).count();
	}

	public long getInactiveCount()
	{
		return getTotalCount() - getActiveCount();
	}

	// ---------- Acções ----------
	public void prepareNew()
	{
		selected = new SectorEntity();
		selected.setActive(true);
	}

	public void prepareEdit(SectorEntity item)
	{
		// edita uma cópia: se cancelar, a tabela não fica alterada
		SectorEntity copy = new SectorEntity();
		copy.setId(item.getId());
		copy.setCode(item.getCode());
		copy.setName(item.getName());
		copy.setDescription(item.getDescription());
		copy.setActive(item.getActive());
		selected = copy;
	}

	public void save()
	{
		try
		{
			selected = service.save(selected);
			loadItems();
			addMessage(FacesMessage.SEVERITY_INFO, "Sector guardado com sucesso.");
		} catch (IllegalArgumentException e)
		{
			fail(e.getMessage()); // ex.: código duplicado, vindo do service
		} catch (DataIntegrityViolationException e)
		{
			fail("Já existe um sector com este código.");
		} catch (Exception e)
		{
			fail("Não foi possível guardar o sector.");
		}
	}

	public void delete(Long id)
	{
		try
		{
			service.deleteById(id);
			loadItems();
			addMessage(FacesMessage.SEVERITY_INFO, "Sector eliminado com sucesso.");
		} catch (DataIntegrityViolationException e)
		{
			addMessage(FacesMessage.SEVERITY_ERROR, "Este sector está associado a instituições e não pode ser eliminado.");
		} catch (Exception e)
		{
			addMessage(FacesMessage.SEVERITY_ERROR, "Não foi possível eliminar o sector.");
		}
	}

	// ---------- Helpers ----------
	private void fail(String msg)
	{
		PrimeFaces.current().ajax().addCallbackParam("saveFailed", true);
		addMessage(FacesMessage.SEVERITY_ERROR, msg);
	}

	private void addMessage(FacesMessage.Severity severity, String summary)
	{
		FacesContext ctx = FacesContext.getCurrentInstance();
		if (ctx != null)
			ctx.addMessage(null, new FacesMessage(severity, summary, null));
	}
}