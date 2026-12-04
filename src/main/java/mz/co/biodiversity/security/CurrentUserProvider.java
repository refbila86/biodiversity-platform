package mz.co.biodiversity.security;

import java.time.LocalDate;
import java.time.Year;
import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import mz.co.biodiversity.model.entity.UserAccountEntity;
import mz.co.biodiversity.service.IUserAccountService;

@Component
public class CurrentUserProvider
{
	private final IUserAccountService userAccountService;

	public CurrentUserProvider(IUserAccountService userAccountService)
	{
		this.userAccountService = userAccountService;
	}

	public Long getCurrentUserId()
	{
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal()))
			return null;

		String login = auth.getName();
		Optional<UserAccountEntity> user = userAccountService.findByEmail(login);
		if (user.isEmpty())
		{
			user = userAccountService.findByUsername(login);
		}
		return user.map(UserAccountEntity::getId).orElse(null);
	}

	public Long getCurrentUserIdOrZero()
	{
		Long id = getCurrentUserId();
		return id != null ? id : 0L;
	}

	public String getCurrentLogin()
	{
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null || !auth.isAuthenticated())
			return null;
		return auth.getName();
	}

	public Integer getCurrentYear()
	{
		return Year.now().getValue();
	}

	public LocalDate getCurrentDate()
	{
		return LocalDate.now();
	}
}