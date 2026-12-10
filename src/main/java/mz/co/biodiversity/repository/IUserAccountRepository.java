package mz.co.biodiversity.repository;

import java.util.List;
import java.util.Optional;
import mz.co.biodiversity.model.entity.UserAccountEntity;

public interface IUserAccountRepository {

    List<UserAccountEntity> findAll();

    Optional<UserAccountEntity> findById(Long id);

    long countAll();

    Optional<UserAccountEntity> findByEmail(String email);

    Optional<UserAccountEntity> findByUsername(String username);

    List<UserAccountEntity> findByInstitutionId(Long institutionId);

    List<UserAccountEntity> findByRoleId(Long roleId);

    UserAccountEntity save(UserAccountEntity entity);

    UserAccountEntity update(UserAccountEntity entity);

    void delete(UserAccountEntity entity);
    
    Optional<UserAccountEntity> findByNuit(String nuit);

}