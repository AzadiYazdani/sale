package com.haraji.baseinfo.database.repository.business;

import com.haraji.baseinfo.database.entity.business.ActivityTypeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActivityTypeRepository extends JpaRepository<ActivityTypeEntity, Long> {

    List<ActivityTypeEntity> findAllByTitleContains(String titleValue);
}
