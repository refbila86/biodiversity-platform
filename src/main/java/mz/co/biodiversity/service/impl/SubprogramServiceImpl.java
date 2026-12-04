package mz.co.biodiversity.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import mz.co.biodiversity.model.entity.SubprogramEntity;
import mz.co.biodiversity.repository.ISubprogramRepository;
import mz.co.biodiversity.service.ISubprogramService;

@Service
@Transactional
public class SubprogramServiceImpl implements ISubprogramService {

    @Autowired
    private ISubprogramRepository subprogramRepository;

    @Override
    @Transactional(readOnly = true)
    public SubprogramEntity findById(Long id) {
        return subprogramRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubprogramEntity> findAll(Integer year) {
        return subprogramRepository.findAll(year);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubprogramEntity> findAllActive(Integer year) {
        return subprogramRepository.findAllActive(year);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubprogramEntity> findByProgram(Long programId) {
        return subprogramRepository.findByProgram(programId);
    }

    @Override
    public SubprogramEntity save(SubprogramEntity subprogram) {
        if (subprogram.getId() == null) {
            subprogram.setCreatedAt(LocalDateTime.now());
            if (subprogram.getActive() == null) {
                subprogram.setActive(true);
            }
        } else {
            subprogram.setUpdatedAt(LocalDateTime.now());
        }
        return subprogramRepository.save(subprogram);
    }

    @Override
    public void delete(Long id) {
        subprogramRepository.delete(id);
    }
}