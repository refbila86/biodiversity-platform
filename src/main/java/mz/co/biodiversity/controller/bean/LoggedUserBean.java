package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.context.annotation.Scope;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.session.SessionInformation;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import mz.co.biodiversity.model.dto.UserAccountDTO;
import mz.co.biodiversity.model.entity.InstitutionEntity;
import mz.co.biodiversity.model.entity.RoleEntity;
import mz.co.biodiversity.model.entity.UserAccountEntity;
import mz.co.biodiversity.repository.RoleRepository;
import mz.co.biodiversity.security.CurrentUserProvider;
import mz.co.biodiversity.service.IAuditHistoryService;
import mz.co.biodiversity.service.IInstitutionService;
import mz.co.biodiversity.service.IUserAccountService;

@Component("loggedUserBean")
@Scope("session")
public class LoggedUserBean implements Serializable
{
	private static final long serialVersionUID = 1L;
	private static final String ADMIN_UGB_CODE = "35A000141";

	private final IUserAccountService userAccountService;
	private final RoleRepository roleRepository;
	private final IInstitutionService institutionService;
	private final transient SessionRegistry sessionRegistry;
	private final IAuditHistoryService auditHistoryService;
	private final CurrentUserProvider currentUserProvider;

	private UserAccountDTO cachedUser;
	private String cachedPerfilLabel;
	private String cachedPerfilFuncao;
	private boolean perfilLoaded = false;

	private InstitutionEntity cachedInstitution;
	private boolean institutionLoaded = false;

	private String cachedRoleName;
	private boolean roleLoaded = false;

	private String cachedRoleCode;
	private boolean roleCodeLoaded = false;

	private List<LoggedUserRow> loggedUsers = new ArrayList<>();
	private String filterText = "";

	public LoggedUserBean(IUserAccountService userAccountService, RoleRepository roleRepository, IInstitutionService institutionService,
			SessionRegistry sessionRegistry, IAuditHistoryService auditHistoryService, CurrentUserProvider currentUserProvider)
	{
		this.userAccountService = userAccountService;
		this.roleRepository = roleRepository;
		this.institutionService = institutionService;
		this.sessionRegistry = sessionRegistry;
		this.auditHistoryService = auditHistoryService;
		this.currentUserProvider = currentUserProvider;
	}

	public UserAccountDTO getLoggedUser()
	{
		if (cachedUser != null)
			return cachedUser;
		Authentication auth = getAuthentication();
		if (auth == null || !auth.isAuthenticated() || isAnonymous(auth))
			return null;
		String login = auth.getName();
		if (login == null || login.isBlank())
			return null;
		UserAccountEntity entity = userAccountService.findByEmail(login.trim()).orElse(null);
		if (entity == null)
			entity = userAccountService.findByUsername(login.trim()).orElse(null);
		if (entity != null)
			cachedUser = new UserAccountDTO(entity);
		return cachedUser;
	}

	public boolean isLoggedIn()
	{
		return getLoggedUser() != null;
	}

	public void clearCache()
	{
		cachedUser = null;
		cachedPerfilLabel = null;
		cachedPerfilFuncao = null;
		perfilLoaded = false;
		cachedInstitution = null;
		institutionLoaded = false;
		cachedRoleName = null;
		roleLoaded = false;
		cachedRoleCode = null;
		roleCodeLoaded = false;
	}

	public String getDisplayName()
	{
		UserAccountDTO user = getLoggedUser();
		if (user != null && user.getName() != null && !user.getName().isBlank())
			return user.getName();
		Authentication auth = getAuthentication();
		return auth != null && auth.getName() != null ? auth.getName() : "";
	}

	public String getUsername()
	{
		UserAccountDTO user = getLoggedUser();
		if (user != null && user.getUsername() != null && !user.getUsername().isBlank())
			return user.getUsername();
		Authentication auth = getAuthentication();
		return auth != null && auth.getName() != null ? auth.getName() : "";
	}

	public String getEmail()
	{
		UserAccountDTO user = getLoggedUser();
		return user != null && user.getEmail() != null ? user.getEmail() : "";
	}

	public String getNuit()
	{
		UserAccountDTO user = getLoggedUser();
		return user != null && user.getNuit() != null ? user.getNuit() : "";
	}

	public String getInitials()
	{
		String name = getDisplayName();
		if (name == null || name.isBlank())
			return "U";
		String[] parts = name.trim().split("\\s+");
		if (parts.length == 1)
			return parts[0].substring(0, 1).toUpperCase();
		return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
	}

	private void loadPerfil()
	{
		if (perfilLoaded)
			return;
		perfilLoaded = true;
		cachedPerfilLabel = "";
		cachedPerfilFuncao = "";
		// Primeiro o perfil real do utilizador (role_id)
		UserAccountDTO user = getLoggedUser();
		if (user != null && user.getRole_id() != null)
		{
			RoleEntity role = roleRepository.findById(user.getRole_id()).orElse(null);
			if (role != null && Boolean.TRUE.equals(role.getActive()))
			{
				cachedPerfilLabel = role.getName() != null ? role.getName() : "";
				cachedPerfilFuncao = role.getDescription() != null ? role.getDescription() : "";
				return;
			}
		}
		Authentication auth = getAuthentication();
		if (auth == null || !auth.isAuthenticated() || isAnonymous(auth))
			return;
		Collection<String> codes = auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).filter(a -> a != null && a.startsWith("ROLE_"))
				.map(a -> a.substring(5)).collect(Collectors.toList());
		if (codes.isEmpty())
			return;
		List<RoleEntity> roles = roleRepository.findByCodeIn(codes).stream().filter(r -> r != null && Boolean.TRUE.equals(r.getActive()))
				.collect(Collectors.toList());
		if (!roles.isEmpty())
		{
			cachedPerfilLabel = roles.stream().map(RoleEntity::getName).filter(n -> n != null && !n.isBlank()).collect(Collectors.joining(", "));
			cachedPerfilFuncao = roles.stream().map(RoleEntity::getDescription).filter(d -> d != null && !d.isBlank()).collect(Collectors.joining(" · "));
		}
	}

	public String getPerfilLabel()
	{
		loadPerfil();
		if (cachedPerfilLabel != null && !cachedPerfilLabel.isBlank())
			return cachedPerfilLabel;
		return getRoleLabel();
	}

	public String getPerfilFuncao()
	{
		loadPerfil();
		return cachedPerfilFuncao != null ? cachedPerfilFuncao : "";
	}

	public String getRoleLabel()
	{
		if (roleLoaded)
			return cachedRoleName != null ? cachedRoleName : "";
		roleLoaded = true;
		cachedRoleName = "";
		UserAccountDTO user = getLoggedUser();
		if (user == null || user.getRole_id() == null)
			return "";
		try
		{
			RoleEntity role = roleRepository.findById(user.getRole_id()).orElse(null);
			if (role != null && role.getName() != null)
				cachedRoleName = role.getName();
		} catch (Exception e)
		{
			cachedRoleName = "";
		}
		if ((cachedRoleName == null || cachedRoleName.isEmpty()) && user.getRoleLabel() != null)
			cachedRoleName = user.getRoleLabel();
		return cachedRoleName;
	}

	public Long getRoleId()
	{
		UserAccountDTO user = getLoggedUser();
		return user != null ? user.getRole_id() : null;
	}

	// CORRIGIDO: o code vem primeiro do role_id do utilizador.
	// Antes devolvia a 1ª authority (ex: ROLE_USER) e nunca lia a BD,
	// por isso ADMINISTRADOR dava false e os menus sumiam.
	private String getRoleCodeFromDb()
	{
		try
		{
			UserAccountDTO user = getLoggedUser();
			if (user != null && user.getRole_id() != null)
			{
				RoleEntity role = roleRepository.findById(user.getRole_id()).orElse(null);
				if (role != null && role.getCode() != null && !role.getCode().isBlank())
					return role.getCode().trim().toUpperCase();
			}
		} catch (Exception e)
		{
			return null;
		}
		return null;
	}

	public String getLoggedRoleCode()
	{
		if (roleCodeLoaded)
			return cachedRoleCode;
		roleCodeLoaded = true;
		cachedRoleCode = getRoleCodeFromDb();
		if (cachedRoleCode != null)
			return cachedRoleCode;

		// Sem perfil na BD: usa as authorities, ignorando a genérica USER
		Authentication auth = getAuthentication();
		if (auth != null && auth.isAuthenticated() && !isAnonymous(auth) && auth.getAuthorities() != null)
		{
			for (GrantedAuthority ga : auth.getAuthorities())
			{
				if (ga == null || ga.getAuthority() == null)
					continue;
				String a = ga.getAuthority().trim().toUpperCase();
				if (!a.startsWith("ROLE_"))
					continue;
				String clean = a.substring(5).trim();
				if (clean.isEmpty() || "USER".equals(clean))
					continue;
				cachedRoleCode = clean;
				return cachedRoleCode;
			}
		}
		return cachedRoleCode;
	}

	public boolean hasRoleCode(String code)
	{
		if (code == null)
			return false;
		String wanted = code.trim().toUpperCase();

		// 1º o perfil real do utilizador
		String dbCode = getRoleCodeFromDb();
		if (dbCode != null)
			return wanted.equals(dbCode);

		// 2º as authorities
		Authentication auth = getAuthentication();
		if (auth != null && auth.isAuthenticated() && !isAnonymous(auth) && auth.getAuthorities() != null)
		{
			for (GrantedAuthority ga : auth.getAuthorities())
			{
				if (ga == null || ga.getAuthority() == null)
					continue;
				String a = ga.getAuthority().trim().toUpperCase();
				if (a.startsWith("ROLE_"))
					a = a.substring(5);
				if (wanted.equals(a))
					return true;
			}
		}
		return false;
	}

	public boolean isAdministrador()
	{
		return hasRoleCode("ADMINISTRADOR");
	}

	public boolean isEditorInstitucional()
	{
		return hasRoleCode("EDITOR_INSTITUCIONAL");
	}

	public boolean isValidador()
	{
		return hasRoleCode("VALIDADOR");
	}

	public boolean isVisualizadorTecnico()
	{
		return hasRoleCode("VISUALIZADOR_TECNICO");
	}

	public boolean isDecisor()
	{
		return hasRoleCode("DECISOR");
	}

	public boolean isReadOnly()
	{
		return isVisualizadorTecnico() || isDecisor();
	}

	public boolean canWrite()
	{
		return !isReadOnly();
	}

	public InstitutionEntity getLoggedInstitution()
	{
		if (institutionLoaded)
			return cachedInstitution;
		institutionLoaded = true;
		cachedInstitution = null;
		UserAccountDTO user = getLoggedUser();
		if (user == null || user.getInstitution_id() == null)
			return null;
		try
		{
			cachedInstitution = institutionService.findById(user.getInstitution_id()).orElse(null);
		} catch (Exception e)
		{
			cachedInstitution = null;
		}
		return cachedInstitution;
	}

	public Long getInstitutionId()
	{
		UserAccountDTO user = getLoggedUser();
		return user != null ? user.getInstitution_id() : null;
	}

	public String getInstitutionCode()
	{
		InstitutionEntity inst = getLoggedInstitution();
		return inst != null && inst.getCode() != null ? inst.getCode() : "";
	}

	public String getInstitutionName()
	{
		InstitutionEntity inst = getLoggedInstitution();
		if (inst == null)
			return "";
		String code = inst.getCode() != null ? inst.getCode() : "";
		String name = inst.getName() != null ? inst.getName() : "";
		if (!code.isEmpty() && !name.isEmpty())
			return code + " - " + name;
		if (!name.isEmpty())
			return name;
		return code;
	}

	// Administrador = perfil ADMINISTRADOR E instituição 35A000141
	public boolean isLoggedAdmin()
	{
		if (!isAdministrador())
			return false;
		String code = getInstitutionCode();
		return code != null && ADMIN_UGB_CODE.equals(code.trim().toUpperCase());
	}

	public boolean getLoggedAdmin()
	{
		return isLoggedAdmin();
	}

	public String checkAccess()
	{
		if (!isLoggedAdmin())
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Acesso negado.", "Só o administrador pode ver esta página."));
			return "/dashboard.xhtml?faces-redirect=true";
		}
		loadLoggedUsers();
		return null;
	}

	// ===== Utilizadores Logados =====
	public void loadLoggedUsers()
	{
		loggedUsers = new ArrayList<>();
		if (sessionRegistry == null)
			return;
		try
		{
			for (Object principal : sessionRegistry.getAllPrincipals())
			{
				String username = principalName(principal);
				if (username == null || username.isBlank())
					continue;
				if (filterText != null && !filterText.isBlank() && !username.toLowerCase().contains(filterText.trim().toLowerCase()))
					continue;
				List<SessionInformation> sessions = sessionRegistry.getAllSessions(principal, false);
				for (SessionInformation s : sessions)
				{
					if (s == null || s.isExpired())
						continue;
					LoggedUserRow row = new LoggedUserRow();
					row.setUsername(username);
					row.setSessionId(s.getSessionId());
					row.setLastRequest(toLocalDateTime(s.getLastRequest()));
					row.setInstitutionCode(resolveInstitutionCode(username));
					row.setInstitutionName(resolveInstitutionName(username));
					loggedUsers.add(row);
				}
			}
			loggedUsers.sort((a, b) -> b.getLastRequest().compareTo(a.getLastRequest()));
		} catch (Exception ignored)
		{
		}
	}

	public void refreshLoggedUsers()
	{
		loadLoggedUsers();
	}

	public void logoutUser(LoggedUserRow row)
	{
		if (row == null || row.getSessionId() == null || sessionRegistry == null)
			return;
		try
		{
			SessionInformation info = sessionRegistry.getSessionInformation(row.getSessionId());
			if (info != null)
			{
				info.expireNow();
				recordAudit("SESSION_TERMINATED", "UserSession", row.getSessionId(), null,
						"username=" + safe(row.getUsername()) + ", institution=" + safe(row.getInstitutionCode()),
						"Sessão terminada pelo administrador para o utilizador " + safe(row.getUsername()) + ".");
				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_INFO, "Sessão terminada.", "O utilizador " + row.getUsername() + " foi desconectado."));
			}
		} catch (Exception e)
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro ao terminar sessão.", e.getMessage()));
		}
		loadLoggedUsers();
	}

	public void logoutAllExceptMine()
	{
		String myUsername = getUsername();
		int terminated = 0;
		try
		{
			for (LoggedUserRow row : new ArrayList<>(loggedUsers))
			{
				if (row.getUsername() != null && row.getUsername().equalsIgnoreCase(myUsername))
					continue;
				SessionInformation info = sessionRegistry.getSessionInformation(row.getSessionId());
				if (info != null)
				{
					info.expireNow();
					terminated++;
					recordAudit("SESSION_TERMINATED", "UserSession", row.getSessionId(), null,
							"username=" + safe(row.getUsername()) + ", institution=" + safe(row.getInstitutionCode()),
							"Sessão terminada pelo administrador (terminar outras sessões) para " + safe(row.getUsername()) + ".");
				}
			}
			recordAudit("SESSION_TERMINATED_ALL", "UserSession", myUsername, null,
					"terminatedCount=" + terminated,
					"Administrador terminou " + terminated + " sessão(ões) activa(s), excepto a sua.");
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_INFO, "Sessões terminadas.", "Todos os outros utilizadores foram desconectados."));
		} catch (Exception e)
		{
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Erro ao terminar sessões.", e.getMessage()));
		}
		loadLoggedUsers();
	}

	private void recordAudit(String operation, String entityName, String recordId, String previousValue, String newValue, String comment)
	{
		try
		{
			Long actorId = currentUserProvider != null ? currentUserProvider.getCurrentUserId() : null;
			auditHistoryService.record(actorId, entityName, recordId, operation, previousValue, newValue, comment);
		} catch (Exception ignored)
		{
			// auditoria não deve bloquear a acção principal
		}
	}

	private String safe(String v)
	{
		return v == null ? "-" : v;
	}

	private String principalName(Object principal)
	{
		if (principal == null)
			return null;
		if (principal instanceof UserDetails)
			return ((UserDetails) principal).getUsername();
		if (principal instanceof String)
			return (String) principal;
		if (principal instanceof Authentication)
			return ((Authentication) principal).getName();
		return String.valueOf(principal);
	}

	private LocalDateTime toLocalDateTime(Date d)
	{
		if (d == null)
			return null;
		return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
	}

	private UserAccountEntity findAccount(String username)
	{
		if (username == null || username.isBlank())
			return null;
		try
		{
			UserAccountEntity acc = userAccountService.findByEmail(username.trim()).orElse(null);
			if (acc == null)
				acc = userAccountService.findByUsername(username.trim()).orElse(null);
			return acc;
		} catch (Exception ignored)
		{
			return null;
		}
	}

	private String resolveInstitutionCode(String username)
	{
		try
		{
			UserAccountEntity acc = findAccount(username);
			if (acc == null || acc.getInstitution_id() == null)
				return "-";
			InstitutionEntity inst = institutionService.findById(acc.getInstitution_id()).orElse(null);
			return inst != null && inst.getCode() != null ? inst.getCode() : "-";
		} catch (Exception ignored)
		{
			return "-";
		}
	}

	private String resolveInstitutionName(String username)
	{
		try
		{
			UserAccountEntity acc = findAccount(username);
			if (acc == null || acc.getInstitution_id() == null)
				return "-";
			InstitutionEntity inst = institutionService.findById(acc.getInstitution_id()).orElse(null);
			return inst != null && inst.getName() != null ? inst.getName() : "-";
		} catch (Exception ignored)
		{
			return "-";
		}
	}

	public int getLoggedUsersCount()
	{
		if (loggedUsers == null || loggedUsers.isEmpty())
			loadLoggedUsers();
		return loggedUsers == null ? 0 : loggedUsers.size();
	}

	public long getDistinctUsersCount()
	{
		if (loggedUsers == null)
			return 0;
		return loggedUsers.stream().map(LoggedUserRow::getUsername).filter(Objects::nonNull).distinct().count();
	}

	public List<LoggedUserRow> getLoggedUsers()
	{
		return loggedUsers;
	}

	public String getFilterText()
	{
		return filterText;
	}

	public void setFilterText(String v)
	{
		filterText = v;
	}

	public static class LoggedUserRow implements Serializable
	{
		private static final long serialVersionUID = 1L;
		private String username, sessionId, institutionCode, institutionName;
		private LocalDateTime lastRequest;

		public String getUsername()
		{
			return username;
		}

		public void setUsername(String v)
		{
			username = v;
		}

		public String getSessionId()
		{
			return sessionId;
		}

		public void setSessionId(String v)
		{
			sessionId = v;
		}

		public String getInstitutionCode()
		{
			return institutionCode;
		}

		public void setInstitutionCode(String v)
		{
			institutionCode = v;
		}

		public String getInstitutionName()
		{
			return institutionName;
		}

		public void setInstitutionName(String v)
		{
			institutionName = v;
		}

		public LocalDateTime getLastRequest()
		{
			return lastRequest;
		}

		public void setLastRequest(LocalDateTime v)
		{
			lastRequest = v;
		}

		public String getLastRequestFormatted()
		{
			if (lastRequest == null)
				return "-";
			return lastRequest.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
		}
	}

	public String getCurrentDateTime()
	{
		return LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
	}

	private Authentication getAuthentication()
	{
		return SecurityContextHolder.getContext().getAuthentication();
	}

	private boolean isAnonymous(Authentication auth)
	{
		if (auth == null || auth.getPrincipal() == null)
			return true;
		return "anonymousUser".equals(auth.getPrincipal());
	}
}