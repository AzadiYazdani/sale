
package com.haraji.user.database.repository;

import com.haraji.user.database.entity.PersonEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PersonRepository extends JpaRepository<PersonEntity, Long> {

    Optional<PersonEntity> findByUserId(Long userId);

    Optional<PersonEntity> findByNationalCode(String nationalCode);

    Optional<PersonEntity> findByEmail(String email);

    Optional<PersonEntity> findByMobile(String mobile);
}
