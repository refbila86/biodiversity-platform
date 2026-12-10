package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.context.annotation.Scope;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import mz.co.biodiversity.model.dto.UserAccountDTO;
import mz.co.biodiversity.model.entity.InstitutionEntity;
import mz.co.biodiversity.model.entity.RoleEntity;
import mz.co.biodiversity.model.entity.UserAccountEntity;
import mz.co.biodiversity.repository.RoleRepository;
import mz.co.biodiversity.service.IInstitutionService;
import mz.co.biodiversity.service.IUserAccountService;

@Component("loggedUserBean")
@Scope("session")
public class LoggedUserBean implements Serializable
{
	private static final long serialVersionUID = 1L;

	private final IUserAccountService userAccountService;
	private final RoleRepository roleRepository;
	private final IInstitutionService institutionService;

	private UserAccountDTO cachedUser;
	private String cachedPerfilLabel;
	private String cachedPerfilFuncao;
	private String cachedInstitutionName;
	private boolean institutionLoaded = false;
	private String cachedRoleName;
	private boolean roleLoaded = false;


	public LoggedUserBean(IUserAccountService userAccountService, RoleRepository roleRepository, IInstitutionService institutionService)
	{
		this.userAccountService = userAccountService;
		this.roleRepository = roleRepository;
		this.institutionService = institutionService;
	}

	private UserAccountDTO getLoggedUser()
	{
		if (cachedUser != null)
		{
			return cachedUser;
		}

		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal()))
		{
			return null;
		}

		String login = auth.getName();
		UserAccountEntity entity = userAccountService.findByEmail(login).orElse(null);

		if (entity == null)
		{
			entity = userAccountService.findByUsername(login).orElse(null);
		}

		if (entity != null)
		{
			cachedUser = new UserAccountDTO(entity);
		}
		return cachedUser;
	}

	private void loadPerfil()
	{
		if (cachedPerfilLabel != null)
		{
			return;
		}

		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal()))
		{
			return; // sem sessão: tenta de novo no próximo acesso
		}

		cachedPerfilLabel = "";
		cachedPerfilFuncao = "";

		Collection<String> codes = auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).filter(a -> a.startsWith("ROLE_"))
				.map(a -> a.substring(5)).collect(Collectors.toList());

		List<RoleEntity> roles = roleRepository.findByCodeIn(codes).stream().filter(r -> Boolean.TRUE.equals(r.getActive())).collect(Collectors.toList());

		if (!roles.isEmpty())
		{
			cachedPerfilLabel = roles.stream().map(RoleEntity::getName).collect(Collectors.joining(", "));
			cachedPerfilFuncao = roles.stream().map(RoleEntity::getDescription).collect(Collectors.joining(" · "));
		}
	}

	public String getDisplayName()
	{
		UserAccountDTO user = getLoggedUser();
		if (user != null && user.getName() != null && !user.getName().isBlank())
		{
			return user.getName();
		}
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		return auth != null ? auth.getName() : "";
	}

	public String getInitials()
	{
		String name = getDisplayName();
		if (name == null || name.isBlank())
		{
			return "U";
		}
		String[] parts = name.trim().split("\\s+");
		if (parts.length == 1)
		{
			return parts[0].substring(0, 1).toUpperCase();
		}
		return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
	}

 


	public String getRoleLabel()
	{
		if (roleLoaded)
		{
			return cachedRoleName != null ? cachedRoleName : "";
		}
		roleLoaded = true;
		cachedRoleName = "";

		UserAccountDTO user = getLoggedUser();
		if (user == null || user.getRole_id() == null)
		{
			return "";
		}
		try
		{
			RoleEntity role = roleRepository.findById(user.getRole_id()).orElse(null);
			if (role != null && role.getName() != null)
			{
				cachedRoleName = role.getName();
			}
		} catch (Exception e)
		{
			cachedRoleName = "";
		}
		// Fallback: se não achar na base, usa o que vem no DTO
		if ((cachedRoleName == null || cachedRoleName.isEmpty()) && user.getRoleLabel() != null)
		{
			cachedRoleName = user.getRoleLabel();
		}
		return cachedRoleName;
	}

	public String getPerfilLabel()
	{
		loadPerfil();
		if (cachedPerfilLabel != null && !cachedPerfilLabel.isBlank())
		{
			return cachedPerfilLabel;
		}
		return getRoleLabel();
	}

	public String getPerfilFuncao()
	{
		loadPerfil();
		return cachedPerfilFuncao != null ? cachedPerfilFuncao : "";
	}

	public String getEmail()
	{
		UserAccountDTO user = getLoggedUser();
		return user != null ? user.getEmail() : "";
	}

	public String getInstitutionName()
	{
		if (institutionLoaded)
		{
			return cachedInstitutionName != null ? cachedInstitutionName : "";
		}
		institutionLoaded = true;
		cachedInstitutionName = "";

		UserAccountDTO user = getLoggedUser();
		if (user == null || user.getInstitution_id() == null)
		{
			return "";
		}
		try
		{
			InstitutionEntity inst = institutionService.findById(user.getInstitution_id()).orElse(null);
			if (inst == null)
			{
				return "";
			}
			String code = inst.getCode() != null ? inst.getCode() : "";
			String name = inst.getName() != null ? inst.getName() : "";
			if (!code.isEmpty() && !name.isEmpty())
			{
				cachedInstitutionName = code + " - " + name;
			} else if (!name.isEmpty())
			{
				cachedInstitutionName = name;
			} else
			{
				cachedInstitutionName = code;
			}
		} catch (Exception e)
		{
			cachedInstitutionName = "";
		}
		return cachedInstitutionName;
	}

	public String getNuit()
	{
		UserAccountDTO user = getLoggedUser();
		if (user == null || user.getNuit() == null)
		{
			return "";
		}
		return user.getNuit();
	}
}