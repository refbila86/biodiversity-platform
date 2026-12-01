package mz.co.biodiversity.model.entity;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "impact_indicator")
@NamedQueries(
{ @NamedQuery(name = "ImpactIndicator.findAll", query = "SELECT i FROM ImpactIndicatorEntity i LEFT JOIN FETCH i.measureUnit ORDER BY i.id DESC"),
		@NamedQuery(name = "ImpactIndicator.findById", query = "SELECT i FROM ImpactIndicatorEntity i LEFT JOIN FETCH i.measureUnit WHERE i.id = :id"),
		@NamedQuery(name = "ImpactIndicator.countAll", query = "SELECT COUNT(i) FROM ImpactIndicatorEntity i"),
		@NamedQuery(name = "ImpactIndicator.findByName", query = "SELECT i FROM ImpactIndicatorEntity i LEFT JOIN FETCH i.measureUnit WHERE LOWER(i.name) LIKE LOWER(CONCAT('%', :name, '%')) ORDER BY i.id DESC"),
		@NamedQuery(name = "ImpactIndicator.findByActive", query = "SELECT i FROM ImpactIndicatorEntity i LEFT JOIN FETCH i.measureUnit WHERE i.active = :active ORDER BY i.id DESC"),
		@NamedQuery(name = "ImpactIndicator.findByYear", query = "SELECT i FROM ImpactIndicatorEntity i LEFT JOIN FETCH i.measureUnit WHERE i.year = :year ORDER BY i.id DESC"),
		@NamedQuery(name = "ImpactIndicator.findByMeasureUnit", query = "SELECT i FROM ImpactIndicatorEntity i LEFT JOIN FETCH i.measureUnit WHERE i.measureUnit.id = :measureUnitId ORDER BY i.id DESC") })
public class ImpactIndicatorEntity extends AbstractIndicatorEntity
{

	private static final long serialVersionUID = 1L;
	
	@Override
	protected String getCodePrefix()
	{
		return "IMP";
	}
}