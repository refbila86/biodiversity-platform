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
import mz.co.biodiversity.model.entity.RoleEntity;
import mz.co.biodiversity.model.entity.UserAccountEntity;
import mz.co.biodiversity.repository.RoleRepository;
import mz.co.biodiversity.service.IUserAccountService;

@Component("loggedUserBean")
@Scope("session")
public class LoggedUserBean implements Serializable
{
	private static final long serialVersionUID = 1L;

	private final IUserAccountService userAccountService;
	private final RoleRepository roleRepository;

	private UserAccountDTO cachedUser;
	private String cachedPerfilLabel;
	private String cachedPerfilFuncao;

	public LoggedUserBean(IUserAccountService userAccountService, RoleRepository roleRepository)
	{
		this.userAccountService = userAccountService;
		this.roleRepository = roleRepository;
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
		UserAccountDTO user = getLoggedUser();
		if (user != null)
		{
			return user.getRoleLabel();
		}
		return "Sessão ativa";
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
}