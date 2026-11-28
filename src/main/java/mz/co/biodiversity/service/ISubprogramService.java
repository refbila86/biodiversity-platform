package mz.co.biodiversity.service;

import java.util.List;
import mz.co.biodiversity.model.entity.SubprogramEntity;

public interface ISubprogramService {

    SubprogramEntity findById(Long id);

    List<SubprogramEntity> findAll();

    List<SubprogramEntity> findAllActive();

    List<SubprogramEntity> findByProgram(Long programId);

    SubprogramEntity save(SubprogramEntity subprogram);

    void delete(Long id);
}