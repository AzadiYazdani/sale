package com.haraji.user.database.repository;

import com.haraji.user.constant.IdentifierType;
import com.haraji.user.database.entity.UserIdentifierEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserIdentifierRepository extends JpaRepository<UserIdentifierEntity, Long> {

    Optional<UserIdentifierEntity> findByTypeAndValue(IdentifierType type, String value);

    Optional<UserIdentifierEntity> findByTypeAndValueAndEnabledTrue(IdentifierType type, String value);

    List<UserIdentifierEntity> findAllByValueContainingIgnoreCaseAndEnabledTrue(String value);

    boolean existsByTypeAndValue(IdentifierType type, String value);

    Page<UserIdentifierEntity> findAllByValueContainingIgnoreCaseAndEnabledTrue(String value, Pageable pageable);
}
