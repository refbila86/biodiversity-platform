package mz.co.biodiversity.service.impl;
 

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mz.co.biodiversity.model.entity.AdministrativePostEntity;
import mz.co.biodiversity.model.entity.DistrictEntity;
import mz.co.biodiversity.model.entity.LocalityEntity;
import mz.co.biodiversity.model.entity.ProvinceEntity;
import mz.co.biodiversity.model.entity.TerritoryLocalityEntity;
import mz.co.biodiversity.repository.TerritoryRepository;
import mz.co.biodiversity.service.ITerritoryService;
import mz.co.biodiversity.service.TerritoryCode;

@Service
@Transactional(readOnly = true)
public class TerritoryServiceImpl implements ITerritoryService {

    @Autowired
    private TerritoryRepository repository;

    @Override
    public List<ProvinceEntity> listProvinces() {
        return repository.findAllProvinces();
    }

    @Override
    public List<DistrictEntity> listDistricts(String provinceCode) {
        return repository.findDistrictsByProvince(provinceCode);
    }

    @Override
    public List<AdministrativePostEntity> listPosts(String districtCode) {
        return repository.findPostsByDistrict(districtCode);
    }

    @Override
    public List<LocalityEntity> listLocalities(String postCode) {
        return repository.findLocalitiesByPost(postCode);
    }

    @Override
    public TerritoryLocalityEntity findByCode(String code) {
        return TerritoryCode.isValid(code) ? repository.findByCode(code) : null;
    }

    @Override
    @Transactional
    public TerritoryLocalityEntity save(String localityCode) {
        if (!TerritoryCode.isValid(localityCode)) {
            throw new IllegalArgumentException(
                    "The territory code must have " + TerritoryCode.LENGTH + " digits: " + localityCode);
        }
        TerritoryLocalityEntity existing = repository.findByCode(localityCode);
        if (existing != null) {
            return existing;
        }
        if (repository.findLocalityByCode(localityCode) == null) {
            throw new IllegalArgumentException("Locality not found: " + localityCode);
        }
        TerritoryLocalityEntity territory = new TerritoryLocalityEntity();
        territory.setCode(localityCode);
        return repository.save(territory);
    }
}