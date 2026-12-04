package mz.co.biodiversity.model.entity;

import java.util.Objects;

import jakarta.persistence.Entity;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;

@Entity
@Table(name = "product_indicators")
@NamedQueries(
{ @NamedQuery(name = "ProductIndicatorEntity.findAll", query = "SELECT i FROM ProductIndicatorEntity i ORDER BY i.code"),
		//@NamedQuery(name = "ProductIndicatorEntity.findOnlyActive", query = "SELECT i FROM ProductIndicatorEntity i WHERE i.active = true ORDER BY i.code"),
		@NamedQuery(name = "ProductIndicatorEntity.findByCode", query = "SELECT i FROM ProductIndicatorEntity i WHERE i.code = :code"),
		@NamedQuery(name = "ProductIndicatorEntity.findByName", query = "SELECT i FROM ProductIndicatorEntity i LEFT JOIN FETCH i.measureUnit WHERE LOWER(i.name) LIKE LOWER(CONCAT('%', :name, '%')) ORDER BY i.id DESC") })
public class ProductIndicatorEntity extends AbstractIndicatorEntity
{
	private static final long serialVersionUID = 1L;

	@Override
	protected String getCodePrefix()
	{
		return "PROD";
	}

	@Override
	public boolean equals(Object o)
	{
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;

		ProductIndicatorEntity that = (ProductIndicatorEntity) o;
		if (getId() == null || that.getId() == null)
			return false;

		return Objects.equals(getId(), that.getId());
	}

	@Override
	public int hashCode()
	{
		return getClass().hashCode();
	}
}