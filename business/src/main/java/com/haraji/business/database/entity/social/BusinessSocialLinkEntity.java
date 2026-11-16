
package com.haraji.business.database.entity.social;

import com.haraji.baseinfo.database.entity.BaseEntity;
import com.haraji.business.constant.BusinessSocialPlatform;
import com.haraji.business.database.entity.business.BusinessEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        schema = "sale_db",
        name = "biz_business_social_link",
        indexes = {
                @Index(
                        name = "idx_business_social_link_business",
                        columnList = "business_id"
                )
        }
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder(setterPrefix = "set", toBuilder = true)
public class BusinessSocialLinkEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "business_id",
            nullable = false
    )
    private BusinessEntity business;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private BusinessSocialPlatform platform;

    @Column(nullable = false, length = 1000)
    private String url;

    @Column(length = 100)
    private String title;

    @Column(name = "display_order", nullable = false)
    @Builder.Default
    private Integer displayOrder = 0;

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;
}
