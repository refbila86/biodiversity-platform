package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import mz.co.biodiversity.model.entity.InstitutionEntity;
import mz.co.biodiversity.model.entity.RoleEntity;
import mz.co.biodiversity.model.entity.UserAccountEntity;
import mz.co.biodiversity.service.IInstitutionService;
import mz.co.biodiversity.service.IRoleService;
import mz.co.biodiversity.service.IUserAccountService;

@Component
@Scope("session")
public class UserAccountBean implements Serializable
{
	private static final long serialVersionUID = 1L;
	private static final String LIST_PAGE = "/pages/administration/user-account?faces-redirect=true";
	private static final String FORM_PAGE = "/pages/administration/user-account-include?faces-redirect=true";

	@Autowired
	private IUserAccountService userAccountService;
	@Autowired
	private IInstitutionService institutionService;
	@Autowired
	private IRoleService roleService;

	private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

	private List<UserAccountEntity> users = new ArrayList<>();
	private List<UserAccountEntity> visibleUsers = new ArrayList<>();
	private List<UserAccountEntity> filteredItems = new ArrayList<>();
	private List<InstitutionEntity> institutions = new ArrayList<>();
	private List<RoleEntity> roles = new ArrayList<>();

	private UserAccountEntity selected;
	private InstitutionEntity selectedInstitution;
	private Long filterRoleId;
	private String plainPassword;
	// REMOVIDO: confirmPassword — só há 1 campo de senha, não há nada para comparar

	private Long searchInstitutionId;
	private Long searchRoleId;
	private String searchResultText;
	private String institutionFilter;
	private String roleFilter;
	private String institutionStatusFilter;

	private long activeCount;
	private long inactiveCount;
	private Map<Long, Long> roleCounts = new HashMap<>();
	private Map<Long, Long> institutionCounts = new HashMap<>();

	private Long loggedInstitutionId;
	private String loggedRoleCode;
	private boolean loggedAdmin = false;
	private boolean loggedInstitutionLoaded = false;

	@PostConstruct
	public void init()
	{
		load();
	}

	public void load()
	{
		try
		{
			institutions = institutionService.findAll();
			roles = roleService.findAll();
		} catch (Exception e)
		{
			institutions = new ArrayList<>();
			roles = new ArrayList<>();
		}
		if (institutions == null)
			institutions = new ArrayList<>();
		if (roles == null)
			roles = new ArrayList<>();
		loadLoggedUser();
		filter();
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
			{
				return;
			}
			String login = auth.getName();
			UserAccountEntity me = userAccountService.findByEmail(login).orElse(null);
			if (me == null)
			{
				me = userAccountService.findByUsername(login).orElse(null);
			}
			if (me == null)
				return;

			loggedInstitutionId = me.getInstitution_id();

			if (me.getRole_id() != null)
			{
				for (RoleEntity r : roles)
				{
					if (me.getRole_id().equals(r.getId()))
					{
						loggedRoleCode = r.getCode();
						break;
					}
				}
				if (loggedRoleCode == null)
				{
					try
					{
						RoleEntity r = roleService.findById(me.getRole_id()).orElse(null);
						if (r != null)
							loggedRoleCode = r.getCode();
					} catch (Exception e)
					{
					}
				}
			}

			loggedAdmin = isAdminRoleCode(loggedRoleCode);

			if (!loggedAdmin && loggedInstitutionId != null)
			{
				searchInstitutionId = loggedInstitutionId;
				selectedInstitution = institutions.stream().filter(i -> loggedInstitutionId.equals(i.getId())).findFirst().orElse(null);
				institutions = institutions.stream().filter(i -> loggedInstitutionId.equals(i.getId())).collect(Collectors.toList());
			}
		} catch (Exception e)
		{
		}
	}

	// ===== REGRA: SÓ O PRÓPRIO ADMINISTRADOR CRIA ADMINISTRADOR =====

	private static boolean isAdminRoleCode(String code)
	{
		return code != null && ("ADMINISTRADOR".equalsIgnoreCase(code.trim()) || "ADMIN".equalsIgnoreCase(code.trim()));
	}

	private boolean isAdminRoleId(Long roleId)
	{
		if (roleId == null)
			return false;
		for (RoleEntity r : roles)
		{
			if (roleId.equals(r.getId()))
				return isAdminRoleCode(r.getCode());
		}
		try
		{
			RoleEntity r = roleService.findById(roleId).orElse(null);
			return r != null && isAdminRoleCode(r.getCode());
		} catch (Exception e)
		{
			return false;
		}
	}

	/** Perfis que o utilizador logado pode atribuir. Não-admin nunca vê Administrador. */
	public List<RoleEntity> getAvailableRoles()
	{
		if (loggedAdmin)
			return roles;
		List<RoleEntity> out = new ArrayList<>();
		for (RoleEntity r : roles)
		{
			if (!isAdminRoleCode(r.getCode()))
				out.add(r);
		}
		return out;
	}

	private void enforceLoggedInstitution()
	{
		if (!loggedAdmin && loggedInstitutionId != null)
		{
			searchInstitutionId = loggedInstitutionId;
			selectedInstitution = institutions.stream().filter(i -> loggedInstitutionId.equals(i.getId())).findFirst().orElse(selectedInstitution);
		}
	}

	// ===== LISTA / FILTRO =====

	public void filter()
	{
		enforceLoggedInstitution();
		List<UserAccountEntity> base = new ArrayList<>();
		try
		{
			Long instId = selectedInstitution != null ? selectedInstitution.getId() : null;
			// Admin com instituição escolhida no filtro: só essa instituição.
			// Admin sem filtro: todas. Não-admin: sempre a sua (enforceLoggedInstitution garante).
			if (instId != null)
			{
				base = userAccountService.findByInstitutionId(instId);
			} else
			{
				base = userAccountService.findAll();
			}
		} catch (Exception e)
		{
			base = new ArrayList<>();
		}
		if (base == null)
			base = new ArrayList<>();

		// Lista visível = base (sem filtro de perfil). É sobre ela que contam os cards.
		visibleUsers = new ArrayList<>(base);
		calcCounts(visibleUsers);

		// Lista da tabela = base + filtro de perfil, se houver
		if (filterRoleId != null)
		{
			users = base.stream().filter(u -> u != null && filterRoleId.equals(u.getRole_id())).collect(Collectors.toList());
		} else
		{
			users = new ArrayList<>(base);
		}
		filteredItems = new ArrayList<>(users);
	}

	/**
	 * Conta SÓ a lista visível. Admin = todas as instituições.
	 * Não-admin = só a sua instituição.
	 */
	private void calcCounts(List<UserAccountEntity> visible)
	{
		activeCount = 0;
		inactiveCount = 0;
		roleCounts = new HashMap<>();
		institutionCounts = new HashMap<>();
		if (visible == null)
			return;
		for (UserAccountEntity u : visible)
		{
			if (u == null)
				continue;
			if ("ACTIVE".equalsIgnoreCase(u.getStatus()))
				activeCount++;
			else
				inactiveCount++;
			if (u.getRole_id() != null)
				roleCounts.merge(u.getRole_id(), 1L, Long::sum);
			if (u.getInstitution_id() != null)
				institutionCounts.merge(u.getInstitution_id(), 1L, Long::sum);
		}
	}

	public void filterByRole(Long roleId)
	{
		searchRoleId = roleId;
		search();
	}

	public void filterByInstitution(InstitutionEntity institution)
	{
		selectedInstitution = institution;
		searchInstitutionId = institution != null ? institution.getId() : null;
		filterRoleId = null;
		searchRoleId = null;
		filter();
		searchResultText = "A mostrar " + users.size() + " utilizador(es) da instituição " + (institution != null ? institution.getName() : "");
	}

	public void search()
	{
		selectedInstitution = institutions.stream().filter(i -> i.getId() != null && i.getId().equals(searchInstitutionId)).findFirst().orElse(null);
		// Não-admin: o filtro de instituição está bloqueado, nunca deixa trocar
		enforceLoggedInstitution();
		filterRoleId = searchRoleId;
		filter();
		if (selectedInstitution == null && filterRoleId == null)
		{
			searchResultText = null;
			return;
		}
		String instName = selectedInstitution != null ? selectedInstitution.getName() : "todas as instituições";
		String roleName = filterRoleId != null ? getRoleName(filterRoleId) : "todos os perfis";
		searchResultText = "A mostrar " + users.size() + " utilizador(es) de " + instName + " · " + roleName;
	}

	public void clearSearch()
	{
		searchRoleId = null;
		filterRoleId = null;
		searchResultText = null;
		if (loggedAdmin)
		{
			searchInstitutionId = null;
			selectedInstitution = null;
		}
		filter();
	}

	public void filterInstitutionStatus(String status)
	{
		this.institutionStatusFilter = status;
	}

	public void clearInstitutionStatusFilter()
	{
		this.institutionStatusFilter = null;
	}

	// ===== LISTAS FILTRADAS =====

	public List<InstitutionEntity> getFilteredInstitutions()
	{
		String f = institutionFilter == null ? "" : institutionFilter.trim().toLowerCase();
		boolean byStatus = institutionStatusFilter != null && !institutionStatusFilter.isEmpty();
		List<InstitutionEntity> out = new ArrayList<>();
		for (InstitutionEntity inst : institutions)
		{
			if (byStatus && !institutionStatusFilter.equals(inst.getStatus()))
				continue;
			String hay = (nz(inst.getCode()) + " " + nz(inst.getName()) + " " + nz(inst.getAcronym())).toLowerCase();
			if (f.isEmpty() || hay.contains(f))
				out.add(inst);
		}
		return out;
	}

	public List<RoleEntity> getFilteredRoles()
	{
		// Base já é só o que o logado pode atribuir — não-admin nunca vê Administrador
		List<RoleEntity> base = getAvailableRoles();
		if (roleFilter == null || roleFilter.trim().isEmpty())
			return base;
		String f = roleFilter.trim().toLowerCase();
		return base.stream().filter(r -> (nz(r.getCode()) + " " + nz(r.getName())).toLowerCase().contains(f)).collect(Collectors.toList());
	}

	private static String nz(String s)
	{
		return s == null ? "" : s;
	}

	// ===== CONTAGENS — SÓ LISTA VISÍVEL =====

	public long getVisibleTotalCount()
	{
		return activeCount + inactiveCount;
	}

	public long getVisibleActiveCount()
	{
		return activeCount;
	}

	public long getVisibleInactiveCount()
	{
		return inactiveCount;
	}

	public long countUsersByInstitution(Long institutionId)
	{
		return institutionId == null ? 0 : institutionCounts.getOrDefault(institutionId, 0L);
	}

	public long countUsersByRole(Long roleId)
	{
		return roleId == null ? 0 : roleCounts.getOrDefault(roleId, 0L);
	}

	// ===== NOMES / CÓDIGOS =====

	public String getInstitutionName(Long id)
	{
		if (id == null)
			return "";
		String name = institutions.stream().filter(i -> id.equals(i.getId())).map(i -> nz(i.getName())).findFirst().orElse("");
		if (!name.isEmpty())
			return name;
		// Fallback: não-admin tem institutions truncada, vai buscar ao serviço
		try
		{
			InstitutionEntity inst = institutionService.findById(id).orElse(null);
			return inst != null ? nz(inst.getName()) : "";
		} catch (Exception e)
		{
			return "";
		}
	}

	public String getInstitutionCode(Long id)
	{
		if (id == null)
			return "";
		String code = institutions.stream().filter(i -> id.equals(i.getId())).map(i -> nz(i.getCode())).findFirst().orElse("");
		if (!code.isEmpty())
			return code;
		try
		{
			InstitutionEntity inst = institutionService.findById(id).orElse(null);
			return inst != null ? nz(inst.getCode()) : "";
		} catch (Exception e)
		{
			return "";
		}
	}

	public String getRoleName(Long id)
	{
		if (id == null)
			return "";
		String name = roles.stream().filter(r -> id.equals(r.getId())).map(r -> nz(r.getName())).findFirst().orElse("");
		if (!name.isEmpty())
			return name;
		try
		{
			RoleEntity r = roleService.findById(id).orElse(null);
			return r != null ? nz(r.getName()) : "";
		} catch (Exception e)
		{
			return "";
		}
	}

	// ===== NAVEGAÇÃO =====

	public String prepareNew()
	{
		selected = new UserAccountEntity();
		selected.setStatus("ACTIVE");
		// UGB FIXA: não-admin já nasce com a UGB dele, não com o filtro
		if (!loggedAdmin && loggedInstitutionId != null)
		{
			selected.setInstitution_id(loggedInstitutionId);
		} else
		{
			selected.setInstitution_id(searchInstitutionId);
		}
		// Se o filtro estava em Administrador e quem está a criar não é admin, não pré-selecciona
		if (!loggedAdmin && isAdminRoleId(searchRoleId))
			selected.setRole_id(null);
		else
			selected.setRole_id(searchRoleId);
		plainPassword = null;
		return FORM_PAGE;
	}

	public String prepareCreate()
	{
		return prepareNew();
	}

	public String prepareEdit(UserAccountEntity u)
	{
		selected = u;
		// Se for não-admin a editar, força logo a UGB dele no formulário
		if (!loggedAdmin && loggedInstitutionId != null)
		{
			selected.setInstitution_id(loggedInstitutionId);
		}
		plainPassword = null;
		return FORM_PAGE;
	}

	public String backToList()
	{
		selected = null;
		load();
		return LIST_PAGE;
	}

	// ===== GRAVAR =====

	public String save()
	{
		try
		{
			if (selected == null)
				return null;

			// UGB FIXA: antes de validar, força a UGB do logado para não-admin
			// Assim mesmo que o campo venha desabilitado / manipulado, grava sempre na UGB certa
			if (!loggedAdmin && loggedInstitutionId != null)
			{
				selected.setInstitution_id(loggedInstitutionId);
			}

			if (isBlank(selected.getName()))
				return fail("O nome é obrigatório.");
			if (isBlank(selected.getUsername()))
				return fail("O nome de utilizador é obrigatório.");
			if (selected.getInstitution_id() == null)
				return fail("A instituição é obrigatória.");
			if (selected.getRole_id() == null)
				return fail("O perfil é obrigatório.");

			// --- TRAVA 1: só administrador cria / promove a administrador ---
			// Vale para criar (id == null) e para editar / promover (id != null)
			if (!loggedAdmin && isAdminRoleId(selected.getRole_id()))
				return fail("Só o administrador pode criar ou atribuir o perfil Administrador.");

			// --- TRAVA 2: não-admin só mexe na sua instituição ---
			if (!loggedAdmin && loggedInstitutionId != null && !loggedInstitutionId.equals(selected.getInstitution_id()))
				return fail("Só pode criar utilizadores da sua instituição.");

			boolean typed = !isBlank(plainPassword);
			if (selected.getId() == null)
			{
				if (!typed)
					return fail("A palavra-passe é obrigatória.");
				// SEM validação de coincidência — só há 1 campo de senha
				selected.setPassword_hash(passwordEncoder.encode(plainPassword));
				selected.setLast_login_at(null);
				userAccountService.save(selected);
				info("Utilizador criado com sucesso.");
			} else
			{
				if (typed)
				{
					// SEM validação de coincidência — só há 1 campo de senha
					selected.setPassword_hash(passwordEncoder.encode(plainPassword));
				}
				userAccountService.update(selected);
				info("Utilizador actualizado com sucesso.");
			}
			FacesContext.getCurrentInstance().getExternalContext().getFlash().setKeepMessages(true);
			return backToList();
		} catch (Exception e)
		{
			return fail("Erro ao gravar: " + e.getMessage());
		}
	}

	private boolean usernameTaken(String username)
	{
		try
		{
			Object found = userAccountService.findByUsername(username.trim());
			if (found instanceof java.util.Optional)
				return ((java.util.Optional<?>) found).isPresent();
			if (found instanceof java.util.Collection)
				return !((java.util.Collection<?>) found).isEmpty();
			return found != null;
		} catch (Exception e)
		{
			return false;
		}
	}

	public void delete(UserAccountEntity entity)
	{
		try
		{
			// Não-admin nunca apaga um administrador — mesmo que o botão apareça
			if (!loggedAdmin && entity != null && isAdminRoleId(entity.getRole_id()))
			{
				fail("Só o administrador pode eliminar um administrador.");
				return;
			}
			// Não-admin nunca apaga utilizador de outra instituição
			if (!loggedAdmin && entity != null && loggedInstitutionId != null && !loggedInstitutionId.equals(entity.getInstitution_id()))
			{
				fail("Só pode eliminar utilizadores da sua instituição.");
				return;
			}
			userAccountService.delete(entity);
			info("Utilizador eliminado com sucesso.");
			filter();
		} catch (Exception e)
		{
			fail("Erro ao eliminar: " + e.getMessage());
		}
	}

	private static boolean isBlank(String s)
	{
		return s == null || s.trim().isEmpty();
	}

	private void info(String msg)
	{
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, msg, null));
	}

	private String fail(String msg)
	{
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, msg, null));
		return null;
	}

	// ===== GETTERS / SETTERS =====

	public Long getId()
	{
		return selected != null ? selected.getId() : null;
	}

	public void setId(Long id)
	{
		if (id == null)
			return;
		users.stream().filter(u -> id.equals(u.getId())).findFirst().ifPresent(u -> selected = u);
	}

	public List<UserAccountEntity> getUsers()
	{
		return users;
	}

	public void setUsers(List<UserAccountEntity> users)
	{
		this.users = users;
	}

	public List<UserAccountEntity> getItems()
	{
		return users;
	}

	public void setItems(List<UserAccountEntity> items)
	{
		this.users = items;
	}

	public List<UserAccountEntity> getVisibleUsers()
	{
		return visibleUsers;
	}

	public List<UserAccountEntity> getFilteredItems()
	{
		return filteredItems;
	}

	public void setFilteredItems(List<UserAccountEntity> filteredItems)
	{
		this.filteredItems = filteredItems;
	}

	public List<InstitutionEntity> getInstitutions()
	{
		return institutions;
	}

	public void setInstitutions(List<InstitutionEntity> institutions)
	{
		this.institutions = institutions;
	}

	public List<RoleEntity> getRoles()
	{
		return roles;
	}

	public void setRoles(List<RoleEntity> roles)
	{
		this.roles = roles;
	}

	public UserAccountEntity getSelected()
	{
		return selected;
	}

	public void setSelected(UserAccountEntity selected)
	{
		this.selected = selected;
	}

	public InstitutionEntity getSelectedInstitution()
	{
		return selectedInstitution;
	}

	public void setSelectedInstitution(InstitutionEntity selectedInstitution)
	{
		this.selectedInstitution = selectedInstitution;
	}

	public Long getFilterRoleId()
	{
		return filterRoleId;
	}

	public void setFilterRoleId(Long filterRoleId)
	{
		this.filterRoleId = filterRoleId;
	}

	public String getPlainPassword()
	{
		return plainPassword;
	}

	public void setPlainPassword(String plainPassword)
	{
		this.plainPassword = plainPassword;
	}

	// REMOVIDO: getConfirmPassword / setConfirmPassword — não há 2º campo

	public Long getSearchInstitutionId()
	{
		return searchInstitutionId;
	}

	public void setSearchInstitutionId(Long searchInstitutionId)
	{
		this.searchInstitutionId = searchInstitutionId;
	}

	public Long getSearchRoleId()
	{
		return searchRoleId;
	}

	public void setSearchRoleId(Long searchRoleId)
	{
		this.searchRoleId = searchRoleId;
	}

	public String getSearchResultText()
	{
		return searchResultText;
	}

	public void setSearchResultText(String searchResultText)
	{
		this.searchResultText = searchResultText;
	}

	public String getInstitutionFilter()
	{
		return institutionFilter;
	}

	public void setInstitutionFilter(String institutionFilter)
	{
		this.institutionFilter = institutionFilter;
	}

	public String getRoleFilter()
	{
		return roleFilter;
	}

	public void setRoleFilter(String roleFilter)
	{
		this.roleFilter = roleFilter;
	}

	public String getInstitutionStatusFilter()
	{
		return institutionStatusFilter;
	}

	public void setInstitutionStatusFilter(String institutionStatusFilter)
	{
		this.institutionStatusFilter = institutionStatusFilter;
	}

	public long getActiveCount()
	{
		return activeCount;
	}

	public long getInactiveCount()
	{
		return inactiveCount;
	}

	public long getTotalCount()
	{
		return activeCount + inactiveCount;
	}

	public boolean isLoggedAdmin()
	{
		return loggedAdmin;
	}

	public Long getLoggedInstitutionId()
	{
		return loggedInstitutionId;
	}

	public String getLoggedRoleCode()
	{
		return loggedRoleCode;
	}
}