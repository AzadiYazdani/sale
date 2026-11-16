
package com.haraji.business.database.entity.member;

import com.haraji.baseinfo.database.entity.BaseEntity;
import com.haraji.business.constant.BusinessMemberRole;
import com.haraji.business.constant.BusinessMemberStatus;
import com.haraji.business.database.entity.business.BusinessEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        schema = "sale_db",
        name = "biz_business_member",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_business_member_user",
                        columnNames = {"business_id", "user_id"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_business_member_business",
                        columnList = "business_id"
                ),
                @Index(
                        name = "idx_business_member_user",
                        columnList = "user_id"
                )
        }
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder(setterPrefix = "set", toBuilder = true)
public class BusinessMemberEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "business_id",
            nullable = false
    )
    private BusinessEntity business;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(
            name = "role",
            nullable = false,
            length = 30
    )
    private BusinessMemberRole role;

    @Enumerated(EnumType.STRING)
    @Column(
            name = "status",
            nullable = false,
            length = 30
    )
    @Builder.Default
    private BusinessMemberStatus status =
            BusinessMemberStatus.PENDING;

    @Column(name = "reviewed_by_user_id")
    private Long reviewedByUserId;

    @Column(name = "reviewed_date")
    private LocalDateTime reviewedDate;

    @Column(name = "rejection_reason", length = 1000)
    private String rejectionReason;
}
