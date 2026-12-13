package mz.co.biodiversity.model.entity;

import java.io.Serializable;
import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;

@Entity
@Table(name = "currencies")
@NamedQueries(
{ @NamedQuery(name = "CurrencyEntity.findAll", query = "SELECT c FROM CurrencyEntity c ORDER BY c.country ASC"),
		@NamedQuery(name = "CurrencyEntity.findAllOrdered", query = "SELECT c FROM CurrencyEntity c ORDER BY c.country ASC"),
		@NamedQuery(name = "CurrencyEntity.countAll", query = "SELECT COUNT(c) FROM CurrencyEntity c"),
		@NamedQuery(name = "CurrencyEntity.findByCountry", query = "SELECT c FROM CurrencyEntity c WHERE c.country = :country"),
		@NamedQuery(name = "CurrencyEntity.findBySymbol", query = "SELECT c FROM CurrencyEntity c WHERE c.symbol = :symbol") })
public class CurrencyEntity implements Serializable
{

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;

	@Column(name = "country", nullable = false, length = 100)
	private String country;

	@Column(name = "symbol", nullable = false, length = 10)
	private String symbol;
	
	@Column(name = "exchange_rate", precision = 19, scale = 4)
	private BigDecimal exchangeRate;


	public Long getId()
	{
		return id;
	}

	public void setId(Long id)
	{
		this.id = id;
	}

	public String getCountry()
	{
		return country;
	}

	public void setCountry(String country)
	{
		this.country = country;
	}

	public String getSymbol()
	{
		return symbol;
	}

	public void setSymbol(String symbol)
	{
		this.symbol = symbol;
	}
	
	public BigDecimal getExchangeRate()
	{
		return exchangeRate;
	}

	public void setExchangeRate(BigDecimal exchangeRate)
	{
		this.exchangeRate = exchangeRate;
	}
}