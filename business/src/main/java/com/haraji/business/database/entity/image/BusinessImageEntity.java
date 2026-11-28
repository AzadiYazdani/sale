
package com.haraji.business.database.entity.image;

import com.haraji.baseinfo.database.entity.BaseEntity;
import com.haraji.business.database.entity.branch.BusinessBranchEntity;
import com.haraji.business.database.entity.business.BusinessEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Check;

@Entity
@Table(
        schema = "sale_db",
        name = "biz_business_image",
        indexes = {
                @Index(name = "idx_business_image_business", columnList = "business_id"),
                @Index(name = "idx_business_image_branch", columnList = "branch_id")
        }
)
@Check(constraints = """
        (business_id IS NOT NULL AND branch_id IS NULL)
        OR
        (business_id IS NULL AND branch_id IS NOT NULL)
        """)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(setterPrefix = "set", toBuilder = true)
public class BusinessImageEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_id")
    private BusinessEntity business;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id")
    private BusinessBranchEntity branch;

    @Column(name = "file_path", nullable = false, length = 500)
    private String filePath;

    @Column(name = "original_file_name", length = 255)
    private String originalFileName;

    @Column(name = "content_type", length = 100)
    private String contentType;

    @Column(name = "file_size", nullable = false)
    private Long fileSize;

    @Column(name = "alt_text", length = 300)
    private String altText;

    @Column(name = "display_order", nullable = false)
    @Builder.Default
    private Integer displayOrder = 0;

    @Column(name = "is_primary", nullable = false)
    @Builder.Default
    private boolean primary = false;

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;

    public void assignToBusiness(BusinessEntity business) {
        if (business == null) {
            throw new IllegalArgumentException("Business is required");
        }

        this.business = business;
        this.branch = null;
    }

    public void assignToBranch(BusinessBranchEntity branch) {
        if (branch == null) {
            throw new IllegalArgumentException("Branch is required");
        }

        this.branch = branch;
        this.business = null;
    }

    public void deactivate() {
        this.active = false;
        this.primary = false;
    }

    public void activate() {
        this.active = true;
    }

    public void setAsPrimary() {
        if (!this.active) {
            throw new IllegalStateException("An inactive image cannot be set as primary");
        }

        this.primary = true;
    }

    public void removePrimary() {
        this.primary = false;
    }
}
