package mz.co.biodiversity.controller.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import mz.co.biodiversity.model.entity.AdministrativePostEntity;
import mz.co.biodiversity.model.entity.DistrictEntity;
import mz.co.biodiversity.model.entity.LocalityEntity;
import mz.co.biodiversity.model.entity.ProvinceEntity;
import mz.co.biodiversity.model.entity.TerritoryLocalityEntity;
import mz.co.biodiversity.service.ITerritoryService;
import mz.co.biodiversity.service.TerritoryCode;

@Component("territoryBean")
@Scope("view")
public class TerritoryBean implements Serializable
{

	private static final long serialVersionUID = 1L;

	@Autowired
	private ITerritoryService territory;

	private List<ProvinceEntity> provinces = new ArrayList<>();
	private List<DistrictEntity> districts = new ArrayList<>();
	private List<AdministrativePostEntity> posts = new ArrayList<>();
	private List<LocalityEntity> localities = new ArrayList<>();

	private String provinceCode;
	private String districtCode;
	private String postCode;
	private String localityCode; // = final territory code

	@PostConstruct
	public void init()
	{
		provinces = territory.listProvinces();
	}

	// ---------- cascade (called by p:ajax) ----------

	public void onProvinceChange()
	{
		districtCode = null;
		postCode = null;
		localityCode = null;
		districts = isBlank(provinceCode) ? new ArrayList<>() : territory.listDistricts(provinceCode);
		posts = new ArrayList<>();
		localities = new ArrayList<>();
	}

	public void onDistrictChange()
	{
		postCode = null;
		localityCode = null;
		posts = isBlank(districtCode) ? new ArrayList<>() : territory.listPosts(districtCode);
		localities = new ArrayList<>();
	}

	public void onPostChange()
	{
		localityCode = null;
		localities = isBlank(postCode) ? new ArrayList<>() : territory.listLocalities(postCode);
	}

	// ---------- fill the screen from an existing territory ----------

	/**
	 * Fills province, district, post and locality from an 8-digit territory code.
	 */
	public void loadFromCode(String code)
	{
		clear();
		if (!TerritoryCode.isValid(code))
		{
			return;
		}
		provinceCode = TerritoryCode.province(code);
		districtCode = TerritoryCode.district(code);
		postCode = TerritoryCode.post(code);

		districts = territory.listDistricts(provinceCode);
		posts = territory.listPosts(districtCode);
		localities = territory.listLocalities(postCode);

		boolean exists = localities.stream().anyMatch(l -> l.getCode().equals(code));
		if (exists)
		{
			localityCode = code;
		} else
		{
			clear(); // code not in the classifier: leave the screen empty
		}
	}

	public void clear()
	{
		provinceCode = null;
		districtCode = null;
		postCode = null;
		localityCode = null;
		districts = new ArrayList<>();
		posts = new ArrayList<>();
		localities = new ArrayList<>();
	}

	// ---------- save ----------

	/**
	 * Records the final territory. Returns it, or null if the selection is
	 * incomplete or invalid.
	 */
	public TerritoryLocalityEntity save()
	{
		if (isBlank(localityCode))
		{
			addMessage(FacesMessage.SEVERITY_WARN, "Select the province, district, post and locality.");
			return null;
		}
		try
		{
			TerritoryLocalityEntity saved = territory.save(localityCode);
			addMessage(FacesMessage.SEVERITY_INFO, "Territory " + saved.getCode() + " saved.");
			return saved;
		} catch (IllegalArgumentException e)
		{
			addMessage(FacesMessage.SEVERITY_ERROR, e.getMessage());
			return null;
		}
	}

	// ---------- helpers ----------

	public boolean isComplete()
	{
		return !isBlank(localityCode);
	}

	/**
	 * Final territory code (8 digits) or null while the selection is incomplete.
	 */
	public String getTerritoryCode()
	{
		return localityCode;
	}

	private static boolean isBlank(String s)
	{
		return s == null || s.trim().isEmpty();
	}

	private static void addMessage(FacesMessage.Severity severity, String text)
	{
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, text, null));
	}

	// ---------- getters / setters ----------

	public List<ProvinceEntity> getProvinces()
	{
		return provinces;
	}

	public List<DistrictEntity> getDistricts()
	{
		return districts;
	}

	public List<AdministrativePostEntity> getPosts()
	{
		return posts;
	}

	public List<LocalityEntity> getLocalities()
	{
		return localities;
	}

	public String getProvinceCode()
	{
		return provinceCode;
	}

	public void setProvinceCode(String provinceCode)
	{
		this.provinceCode = provinceCode;
	}

	public String getDistrictCode()
	{
		return districtCode;
	}

	public void setDistrictCode(String districtCode)
	{
		this.districtCode = districtCode;
	}

	public String getPostCode()
	{
		return postCode;
	}

	public void setPostCode(String postCode)
	{
		this.postCode = postCode;
	}

	public String getLocalityCode()
	{
		return localityCode;
	}

	public void setLocalityCode(String localityCode)
	{
		this.localityCode = localityCode;
	}
}