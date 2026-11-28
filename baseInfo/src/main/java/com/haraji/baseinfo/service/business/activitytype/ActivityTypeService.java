
package com.haraji.baseinfo.service.business.activitytype;

import com.haraji.baseinfo.api.activityType.ActivityTypeRequest;
import com.haraji.baseinfo.api.activityType.ActivityTypeResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Validated
public interface ActivityTypeService {

    ActivityTypeResponse getById(@NotNull @Min(1) Long id);

    Page<ActivityTypeResponse> getAllByPaging(@NotNull Pageable pageable);

    List<ActivityTypeResponse> getAll();

    List<ActivityTypeResponse> searchTitle(@NotBlank String title);

    ActivityTypeResponse create(@Valid @NotNull ActivityTypeRequest request);

    ActivityTypeResponse update(@NotNull @Min(1) Long id, @Valid @NotNull ActivityTypeRequest request);

    void delete(@NotNull @Min(1) Long id);
}
