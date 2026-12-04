 package mz.co.biodiversity.repository;

import java.util.List;
import mz.co.biodiversity.model.entity.SubprogramEntity;

public interface ISubprogramRepository {

    SubprogramEntity findById(Long id);

    List<SubprogramEntity> findAll(Integer year);

    List<SubprogramEntity> findAllActive(Integer year);

    List<SubprogramEntity> findByProgram(Long programId);

    SubprogramEntity save(SubprogramEntity subprogram);

    void delete(Long id);
}