package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.util.List;

import org.primefaces.PrimeFaces;
import org.springframework.context.annotation.Scope;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import mz.co.biodiversity.model.entity.MainUnitEntity;
import mz.co.biodiversity.model.entity.SectorEntity;
import mz.co.biodiversity.service.IMainUnitService;
import mz.co.biodiversity.service.ISectorService;

@Component
@Scope("view")
public class MainUnitBean implements Serializable
{
	private static final long serialVersionUID = 1L;

	private final IMainUnitService service;
	private final ISectorService sectorService;

	private List<MainUnitEntity> list;
	private List<SectorEntity> sectors;
	private MainUnitEntity selected = new MainUnitEntity();
	private String searchTerm;

	private String codeSuffix;

	private static final String LIST_PAGE = "/pages/administration/main-unit?faces-redirect=true";
	private static final String FORM_PAGE = "/pages/administration/main-unit-include?faces-redirect=true";

	private Long id;

	public MainUnitBean(IMainUnitService service, ISectorService sectorService)
	{
		this.service = service;
		this.sectorService = sectorService;
	}

	@PostConstruct
	public void init()
	{
		composeSectorPrefix();
		loadList();
	}

	public void composeSectorPrefix()
	{
		if (id != null)
			selected = service.findById(id).orElse(new MainUnitEntity());
		else
			selected = new MainUnitEntity();

		String prefix = getSectorPrefix();
		String code = selected.getCode();
		codeSuffix = (code != null && !prefix.isEmpty() && code.startsWith(prefix)) ? code.substring(prefix.length()) : code;
	}

	private void loadList()
	{
		list = service.searchAll(searchTerm);
	}

	public String prepareNew()
	{
		return FORM_PAGE;
	}

	public String prepareEdit(MainUnitEntity m)
	{
		return FORM_PAGE + "&id=" + m.getId();
	}

	// ---------- Getters / setters ----------
	public List<MainUnitEntity> getList()
	{
		if (list == null)
			loadList();
		return list;
	}

	public List<SectorEntity> getSectors()
	{
		if (sectors == null)
			sectors = sectorService.findAll();
		return sectors;
	}

	public MainUnitEntity getSelected()
	{
		if (selected == null)
			selected = new MainUnitEntity();
		return selected;
	}

	public void setSelected(MainUnitEntity selected)
	{
		this.selected = selected;
	}

	public String getSearchTerm()
	{
		return searchTerm;
	}

	public void setSearchTerm(String searchTerm)
	{
		this.searchTerm = searchTerm;
	}

	// ---------- Contadores ----------
	public int getTotalCount()
	{
		return getList().size();
	}

	public long getActiveCount()
	{
		return getList().stream().filter(m -> m.getStatus() == MainUnitEntity.Status.ACTIVE).count();
	}

	public long getInactiveCount()
	{
		return getTotalCount() - getActiveCount();
	}

	// ---------- Pesquisa ----------
	public void search()
	{
		loadList();
	}

	public void clearSearch()
	{
		searchTerm = null;
		loadList();
	}

	// Chamado pelo f:viewAction da página do formulário
	public void load()
	{
		if (id != null)
			selected = service.findById(id).orElse(new MainUnitEntity());
		else
			selected = new MainUnitEntity();
	}

	public String getSectorPrefix()
	{
		SectorEntity s = getSelected().getSector();
		if (s == null || s.getCode() == null || s.getCode().length() < 7)
			return "";
		return s.getCode().substring(5, 7); // posições 6 e 7
	}

	public String getCodeSuffix()
	{
		return codeSuffix;
	}

	public void setCodeSuffix(String codeSuffix)
	{
		this.codeSuffix = codeSuffix;
	}

	// ---------- Acções ----------
	public void prepareNews()
	{
		selected = new MainUnitEntity();
	}

	public void prepareEdits(MainUnitEntity m)
	{
		// edita uma cópia: se cancelar, a tabela não fica alterada
		MainUnitEntity c = new MainUnitEntity();
		c.setId(m.getId());
		c.setCode(m.getCode());
		c.setDescription(m.getDescription());
		c.setSector(m.getSector());
		c.setRemarks(m.getRemarks());
		selected = c;
	}
	
	// MainUnitBean
	public Converter<SectorEntity> getSectorConverter()
	{
		return new Converter<SectorEntity>()
		{
			@Override
			public SectorEntity getAsObject(FacesContext ctx, UIComponent c, String v)
			{
				if (v == null || v.isBlank() || v.equals("null"))
					return null;
				try
				{
					return sectorService.findById(Long.valueOf(v)).orElse(null);
				} catch (NumberFormatException e)
				{
					return null;
				}
			}

			@Override
			public String getAsString(FacesContext ctx, UIComponent c, SectorEntity s)
			{
				return (s == null || s.getId() == null) ? "" : String.valueOf(s.getId());
			}
		};
	}

	public String save()
	{
		try
		{

			String prefix = getSectorPrefix();
			if (prefix.isEmpty())
				throw new IllegalArgumentException("Seleccione um sector válido para gerar o prefixo.");
			selected.setCode(prefix + (codeSuffix == null ? "" : codeSuffix.trim()));

			if (selected.getId() == null)
				service.create(selected, currentUser());
			else
				service.update(selected.getId(), selected, currentUser());

			addMessage(FacesMessage.SEVERITY_INFO, "Unidade principal guardada com sucesso.");
			return LIST_PAGE;
		} catch (IllegalArgumentException e)
		{
			addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
		} catch (Exception e)
		{
			addMessage(FacesMessage.SEVERITY_ERROR, "Não foi possível guardar a unidade principal.");
		}
		return null; // fica na página com a mensagem de erro
	}

	public void activate(MainUnitEntity m)
	{
		run(() -> service.activate(m.getId(), currentUser()), "Unidade principal activada.");
	}

	public void deactivate(MainUnitEntity m)
	{
		run(() -> service.deactivate(m.getId(), currentUser()), "Unidade principal desactivada.");
	}

	public void delete(MainUnitEntity m)
	{
		run(() -> service.delete(m.getId(), currentUser(), "Eliminada pelo utilizador"), "Unidade principal eliminada.");
	}

	// ---------- Helpers ----------
	private void run(Runnable action, String okMsg)
	{
		try
		{
			action.run();
			loadList();
			addMessage(FacesMessage.SEVERITY_INFO, okMsg);
		} catch (Exception e)
		{
			loadList();
			addMessage(FacesMessage.SEVERITY_ERROR, "Não foi possível concluir a operação.");
		}
	}

	private String currentUser()
	{
		Authentication a = SecurityContextHolder.getContext().getAuthentication();
		return (a != null && a.isAuthenticated() && !(a instanceof AnonymousAuthenticationToken)) ? a.getName() : "system";
	}

	private void fail(String msg)
	{
		PrimeFaces.current().ajax().addCallbackParam("saveFailed", true);
		addMessage(FacesMessage.SEVERITY_ERROR, msg);
	}

	public Long getId()
	{
		return id;
	}

	public void setId(Long id)
	{
		this.id = id;
	}

	private void addMessage(FacesMessage.Severity severity, String summary)
	{
		FacesContext ctx = FacesContext.getCurrentInstance();
		if (ctx != null)
			ctx.addMessage(null, new FacesMessage(severity, summary, null));
	}
}