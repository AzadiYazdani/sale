
package com.haraji.business.service.social;

import com.haraji.business.constant.BusinessMemberRole;
import com.haraji.business.constant.BusinessMemberStatus;
import com.haraji.business.constant.BusinessSocialPlatform;
import com.haraji.business.database.entity.business.BusinessEntity;
import com.haraji.business.database.entity.social.BusinessSocialLinkEntity;
import com.haraji.business.database.repository.business.BusinessRepository;
import com.haraji.business.database.repository.social.BusinessSocialLinkRepository;
import com.haraji.common.constant.EntityType;
import com.haraji.common.exception.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;

@Service
@Transactional
public class BusinessSocialLinkService {

    private final BusinessSocialLinkRepository socialLinkRepository;
    private final BusinessRepository businessRepository;

    public BusinessSocialLinkService(
            BusinessSocialLinkRepository socialLinkRepository,
            BusinessRepository businessRepository
    ) {
        this.socialLinkRepository = socialLinkRepository;
        this.businessRepository = businessRepository;
    }

    public BusinessSocialLinkEntity create(
            Long businessId,
            Long userId,
            BusinessSocialLinkEntity socialLink
    ) {
        BusinessEntity business = getOwnedBusiness(businessId, userId);

        validateSocialLink(socialLink);

        socialLink.setId(null);
        socialLink.setBusiness(business);
        socialLink.setActive(true);

        business.addSocialLink(socialLink);

        return socialLinkRepository.save(socialLink);
    }

    public BusinessSocialLinkEntity update(
            Long businessId,
            Long linkId,
            Long userId,
            BusinessSocialLinkEntity updatedLink
    ) {
        getOwnedBusiness(businessId, userId);

        BusinessSocialLinkEntity socialLink = getSocialLink(businessId, linkId);

        validateSocialLink(updatedLink);

        socialLink.setPlatform(updatedLink.getPlatform());
        socialLink.setUrl(updatedLink.getUrl());
        socialLink.setTitle(updatedLink.getTitle());
        socialLink.setDisplayOrder(updatedLink.getDisplayOrder());

        return socialLinkRepository.save(socialLink);
    }

    public BusinessSocialLinkEntity activate(
            Long businessId,
            Long linkId,
            Long userId
    ) {
        getOwnedBusiness(businessId, userId);

        BusinessSocialLinkEntity socialLink = getSocialLink(businessId, linkId);
        socialLink.setActive(true);

        return socialLinkRepository.save(socialLink);
    }

    public BusinessSocialLinkEntity deactivate(
            Long businessId,
            Long linkId,
            Long userId
    ) {
        getOwnedBusiness(businessId, userId);

        BusinessSocialLinkEntity socialLink = getSocialLink(businessId, linkId);
        socialLink.setActive(false);

        return socialLinkRepository.save(socialLink);
    }

    public void delete(
            Long businessId,
            Long linkId,
            Long userId
    ) {
        getOwnedBusiness(businessId, userId);

        BusinessSocialLinkEntity socialLink = getSocialLink(businessId, linkId);

        socialLinkRepository.delete(socialLink);
    }

    @Transactional(readOnly = true)
    public BusinessSocialLinkEntity getById(
            Long businessId,
            Long linkId,
            Long userId
    ) {
        getOwnedBusiness(businessId, userId);

        return getSocialLink(businessId, linkId);
    }

    @Transactional(readOnly = true)
    public List<BusinessSocialLinkEntity> getAllByBusiness(
            Long businessId,
            Long userId
    ) {
        getOwnedBusiness(businessId, userId);

        return socialLinkRepository
                .findAllByBusiness_IdOrderByDisplayOrderAscIdAsc(businessId);
    }

    @Transactional(readOnly = true)
    public List<BusinessSocialLinkEntity> getActiveByBusiness(
            Long businessId
    ) {
        return socialLinkRepository
                .findAllByBusiness_IdAndActiveTrueOrderByDisplayOrderAscIdAsc(businessId);
    }

    @Transactional(readOnly = true)
    public Page<BusinessSocialLinkEntity> getAllByBusiness(
            Long businessId,
            Long userId,
            Pageable pageable
    ) {
        getOwnedBusiness(businessId, userId);

        return socialLinkRepository.findAllByBusiness_Id(businessId, pageable);
    }

    @Transactional(readOnly = true)
    public List<BusinessSocialLinkEntity> getByPlatform(
            Long businessId,
            Long userId,
            BusinessSocialPlatform platform
    ) {
        getOwnedBusiness(businessId, userId);

        if (platform == null) {
            throw new IllegalArgumentException("Social platform is required");
        }

        return socialLinkRepository.findAllByBusiness_IdAndPlatform(
                businessId,
                platform
        );
    }

    private BusinessEntity getOwnedBusiness(Long businessId, Long userId) {
        return businessRepository
                .findByIdAndMembers_UserIdAndMembers_RoleAndMembers_Status(
                        businessId,
                        userId,
                        BusinessMemberRole.OWNER,
                        BusinessMemberStatus.ACTIVE
                )
                .orElseThrow(() ->
                        new EntityNotFoundException(EntityType.BUSINESS, businessId)
                );
    }

    private BusinessSocialLinkEntity getSocialLink(Long businessId, Long linkId) {
        return socialLinkRepository.findByIdAndBusiness_Id(linkId, businessId)
                .orElseThrow(() -> new EntityNotFoundException(EntityType.SOCIAL_LINK, linkId));
    }

    private void validateSocialLink(BusinessSocialLinkEntity socialLink) {
        if (socialLink == null) {
            throw new IllegalArgumentException("Social link information is required");
        }

        if (socialLink.getPlatform() == null) {
            throw new IllegalArgumentException("Social platform is required");
        }

        if (socialLink.getUrl() == null || socialLink.getUrl().isBlank()) {
            throw new IllegalArgumentException("Social link URL is required");
        }

        if (socialLink.getDisplayOrder() < 0) {
            throw new IllegalArgumentException("Display order cannot be negative");
        }

        validateUrl(socialLink.getUrl());
    }

    private void validateUrl(String value) {
        try {
            URI uri = new URI(value.trim());

            String scheme = uri.getScheme();

            if (scheme == null
                    || (!scheme.equalsIgnoreCase("http")
                    && !scheme.equalsIgnoreCase("https"))
                    || uri.getHost() == null) {
                throw new IllegalArgumentException("Invalid social link URL");
            }
        } catch (URISyntaxException exception) {
            throw new IllegalArgumentException("Invalid social link URL", exception);
        }
    }
}
