package mz.co.biodiversity.service;

import java.util.List;

import mz.co.biodiversity.model.entity.AdministrativePostEntity;
import mz.co.biodiversity.model.entity.DistrictEntity;
import mz.co.biodiversity.model.entity.LocalityEntity;
import mz.co.biodiversity.model.entity.ProvinceEntity;
import mz.co.biodiversity.model.entity.TerritoryLocalityEntity;

public interface ITerritoryService {

    List<ProvinceEntity> listProvinces();

    List<DistrictEntity> listDistricts(String provinceCode);

    List<AdministrativePostEntity> listPosts(String districtCode);

    List<LocalityEntity> listLocalities(String postCode);

    TerritoryLocalityEntity findByCode(String code);

    TerritoryLocalityEntity save(String localityCode);
}