package mz.co.biodiversity.controller.bean;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import mz.co.biodiversity.model.entity.CurrencyEntity;
import mz.co.biodiversity.service.ICurrencyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("session")
public class CurrencyBean implements Serializable
{

	private static final long serialVersionUID = 1L;

	@Autowired
	private ICurrencyService service;

	private List<CurrencyEntity> items = new ArrayList<>();
	private CurrencyEntity selected = new CurrencyEntity();
	private long totalCount;

	@PostConstruct
	public void init()
	{
		load();
	}

	public void load()
	{
		items = service.findAllOrdered();
		if (items == null)
			items = new ArrayList<>();
		totalCount = items.size();
		if (selected == null)
			selected = new CurrencyEntity();
	}

	public void prepareNew()
	{
		selected = new CurrencyEntity();
	}

	public void prepareEdit(CurrencyEntity entity)
	{
		if (entity == null)
		{
			selected = new CurrencyEntity();
			return;
		}
		// Cópia: cancelar a edição não altera a linha da lista
		selected = new CurrencyEntity();
		selected.setId(entity.getId());
		selected.setCountry(entity.getCountry());
		selected.setSymbol(entity.getSymbol());
		selected.setExchangeRate(entity.getExchangeRate());
	}

	public void save()
	{
		// Valida / normaliza o câmbio ANTES de gravar
		if (!normalizeBeforeSave())
			return;

		service.save(selected);
		load();
		addMessage("Moeda gravada com sucesso.");
	}

	public void delete(Long id)
	{
		service.delete(id);
		load();
		addMessage("Moeda removida com sucesso.");
	}

	// ===== Moeda nacional: MZN, MTN, metical / Moçambique =====

	private String normalizeText(String value)
	{
		if (value == null)
			return "";
		String text = Normalizer.normalize(value.trim(), Normalizer.Form.NFD);
		return text.replaceAll("\\p{M}", "").toLowerCase();
	}

	public boolean isNational(CurrencyEntity currency)
	{
		if (currency == null)
			return false;
		String symbol = normalizeText(currency.getSymbol());
		String country = normalizeText(currency.getCountry());
		return symbol.equals("mzn") || symbol.equals("mtn")
				|| symbol.contains("metical")
				|| country.equals("mocambique");
	}

	// Usado no dialog para bloquear / não obrigar o câmbio
	public boolean isNationalCurrency()
	{
		return isNational(selected);
	}

	// Devolve false se não pode gravar
	private boolean normalizeBeforeSave()
	{
		if (selected == null)
			return false;

		if (selected.getCountry() != null)
			selected.setCountry(selected.getCountry().trim());
		if (selected.getSymbol() != null)
			selected.setSymbol(selected.getSymbol().trim().toUpperCase());

		if (isNational(selected))
		{
			// Moeda nacional não aceita câmbio lançado: fica 1.00
			selected.setExchangeRate(new BigDecimal("1.00"));
			return true;
		}

		if (selected.getExchangeRate() == null
				|| selected.getExchangeRate().compareTo(BigDecimal.ZERO) <= 0)
		{
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR,
							"Atenção", "O câmbio é obrigatório e deve ser maior que zero."));
			FacesContext.getCurrentInstance().validationFailed();
			return false;
		}

		// Somente 2 casas decimais
		selected.setExchangeRate(selected.getExchangeRate()
				.setScale(2, RoundingMode.HALF_UP));
		return true;
	}

	private void addMessage(String message)
	{
		FacesContext.getCurrentInstance().addMessage(null,
				new FacesMessage(FacesMessage.SEVERITY_INFO, message, null));
	}

	public List<CurrencyEntity> getItems()
	{
		return items;
	}

	public void setItems(List<CurrencyEntity> items)
	{
		this.items = items;
	}

	public CurrencyEntity getSelected()
	{
		return selected;
	}

	public void setSelected(CurrencyEntity selected)
	{
		this.selected = selected;
	}

	public long getTotalCount()
	{
		return totalCount;
	}
}