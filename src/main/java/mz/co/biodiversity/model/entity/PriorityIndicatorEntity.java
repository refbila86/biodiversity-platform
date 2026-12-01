package mz.co.biodiversity.model.entity;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import mz.co.biodiversity.model.enums.DimensionEnum;

@Entity
@Table(name = "priority_indicators")
@NamedQueries(
{ @NamedQuery(name = "PriorityIndicatorEntity.findAll", query = "SELECT p FROM PriorityIndicatorEntity p ORDER BY p.description"),
		@NamedQuery(name = "PriorityIndicatorEntity.findAllActive", query = "SELECT p FROM PriorityIndicatorEntity p WHERE p.active = true ORDER BY p.description"),
		@NamedQuery(name = "PriorityIndicatorEntity.findById", query = "SELECT p FROM PriorityIndicatorEntity p WHERE p.id = :id") })
public class PriorityIndicatorEntity extends AbstractIndicatorEntity
{

	private static final long serialVersionUID = 1L;

	@Enumerated(EnumType.STRING)
	@Column(name = "dimension", length = 50)
	private DimensionEnum dimension;


	public DimensionEnum getDimension()
	{
		return dimension;
	}

	public void setDimension(DimensionEnum dimension)
	{
		this.dimension = dimension;
	}
	
	@Override
	protected String getCodePrefix()
	{
		return "PRIO";
	}

}