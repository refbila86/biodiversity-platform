package mz.co.biodiversity.repository;

import java.util.List;

import mz.co.biodiversity.model.entity.AdministrativePostEntity;
import mz.co.biodiversity.model.entity.DistrictEntity;
import mz.co.biodiversity.model.entity.LocalityEntity;
import mz.co.biodiversity.model.entity.ProvinceEntity;
import mz.co.biodiversity.model.entity.TerritoryLocalityEntity;

public interface TerritoryRepository {

    List<ProvinceEntity> findAllProvinces();

    List<DistrictEntity> findDistrictsByProvince(String provinceCode);

    List<AdministrativePostEntity> findPostsByDistrict(String districtCode);

    List<LocalityEntity> findLocalitiesByPost(String postCode);

    LocalityEntity findLocalityByCode(String code);

    /** Returns the territory with the whole path loaded, or null. */
    TerritoryLocalityEntity findByCode(String code);

    TerritoryLocalityEntity save(TerritoryLocalityEntity territory);
}