package mz.co.biodiversity.model.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "result_indicator")
@NamedQueries(
{ @NamedQuery(name = "ResultIndicator.findAll", query = "SELECT r FROM ResultIndicatorEntity r LEFT JOIN FETCH r.measureUnit ORDER BY r.id DESC"),
		@NamedQuery(name = "ResultIndicator.findById", query = "SELECT r FROM ResultIndicatorEntity r LEFT JOIN FETCH r.measureUnit WHERE r.id = :id"),
		@NamedQuery(name = "ResultIndicator.countAll", query = "SELECT COUNT(r) FROM ResultIndicatorEntity r"),
		@NamedQuery(name = "ResultIndicator.findByName", query = "SELECT r FROM ResultIndicatorEntity r LEFT JOIN FETCH r.measureUnit WHERE LOWER(r.name) LIKE LOWER(CONCAT('%', :name, '%')) ORDER BY r.id DESC"),
		@NamedQuery(name = "ResultIndicator.findByActive", query = "SELECT r FROM ResultIndicatorEntity r LEFT JOIN FETCH r.measureUnit WHERE r.active = :active ORDER BY r.id DESC"),
		@NamedQuery(name = "ResultIndicator.findByYear", query = "SELECT r FROM ResultIndicatorEntity r LEFT JOIN FETCH r.measureUnit WHERE r.year = :year ORDER BY r.id DESC"),
		@NamedQuery(name = "ResultIndicator.findByMeasureUnit", query = "SELECT r FROM ResultIndicatorEntity r LEFT JOIN FETCH r.measureUnit WHERE r.measureUnit.id = :measureUnitId ORDER BY r.id DESC") })
public class ResultIndicatorEntity extends AbstractIndicatorEntity
{

	private static final long serialVersionUID = 1L;
	
	@Override
	protected String getCodePrefix()
	{
		return "RESUL";
	}
}