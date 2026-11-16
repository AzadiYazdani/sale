
package com.haraji.business.database.entity.business;

import com.haraji.baseinfo.database.entity.BaseEntity;
import com.haraji.business.constant.DayOfWeek;
import com.haraji.business.database.entity.branch.BusinessBranchEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Check;

import java.time.LocalTime;

@Entity
@Table(
        schema = "sale_db",
        name = "biz_business_working_hour",
        indexes = {
                @Index(
                        name = "idx_biz_working_business_day",
                        columnList = "business_id, day_of_week"
                ),
                @Index(
                        name = "idx_biz_working_branch_day",
                        columnList = "branch_id, day_of_week"
                )
        }
)
@Check(
        constraints = """
                (
                    (business_id IS NOT NULL AND branch_id IS NULL)
                    OR
                    (business_id IS NULL AND branch_id IS NOT NULL)
                )
                AND
                (
                    (closed = true AND start_time IS NULL AND end_time IS NULL)
                    OR
                    (closed = false
                        AND start_time IS NOT NULL
                        AND end_time IS NOT NULL
                        AND start_time < end_time)
                )
                """
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder(setterPrefix = "set", toBuilder = true)
public class BusinessWorkingHourEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_id")
    private BusinessEntity business;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id")
    private BusinessBranchEntity branch;

    @Enumerated(EnumType.STRING)
    @Column(
            name = "day_of_week",
            nullable = false,
            length = 20
    )
    private DayOfWeek dayOfWeek;

    @Column(name = "start_time")
    private LocalTime startTime;

    @Column(name = "end_time")
    private LocalTime endTime;

    @Column(nullable = false)
    @Builder.Default
    private boolean closed = false;
}
