package mz.co.biodiversity.controller.bean;

import java.io.Serializable;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component("institutionScope")
@Scope("session")
public class InstitutionScope implements Serializable
{
	private static final long serialVersionUID = 1L;

	@Autowired
	private LoggedUserBean loggedUserBean;

	public boolean isAdmin()
	{
		return loggedUserBean != null && loggedUserBean.isLoggedAdmin();
	}

	public boolean isEditorInstitucional()
	{
		return loggedUserBean != null && loggedUserBean.isEditorInstitucional();
	}

	public String getLoggedRoleCode()
	{
		return loggedUserBean != null ? loggedUserBean.getLoggedRoleCode() : null;
	}

	/** Instituição do logado — null se for admin */
	public Long getLoggedInstitutionId()
	{
		return loggedUserBean != null ? loggedUserBean.getInstitutionId() : null;
	}

	/**
	 * REGRA DE OURO:
	 * Admin (35A000141) -> null = vê tudo
	 * Editor / resto -> id da sua UGB = só vê a sua
	 * Usa isto em TODOS os findAll() / findByInstitutionId()
	 */
	public Long getVisibleInstitutionId()
	{
		if (isAdmin())
			return null;
		return getLoggedInstitutionId();
	}

	/** Pode ver / editar este registo? */
	public boolean canAccess(Long institutionId)
	{
		if (isAdmin())
			return true;
		if (getLoggedInstitutionId() == null || institutionId == null)
			return false;
		return getLoggedInstitutionId().equals(institutionId);
	}

	/** Força a UGB do logado antes de gravar — não-admin nunca grava noutra */
	public Long forceInstitutionId(Long institutionId)
	{
		if (isAdmin())
			return institutionId;
		return getLoggedInstitutionId();
	}
}