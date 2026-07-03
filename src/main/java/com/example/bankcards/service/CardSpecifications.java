package com.example.bankcards.service;

import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public final class CardSpecifications {

    private CardSpecifications() {
    }

    public static Specification<Card> ownerId(Long ownerId) {
        return (root, query, builder) -> ownerId == null
                ? builder.conjunction()
                : builder.equal(root.get("owner").get("id"), ownerId);
    }

    public static Specification<Card> status(CardStatus status) {
        return (root, query, builder) -> status == null
                ? builder.conjunction()
                : builder.equal(root.get("status"), status);
    }

    public static Specification<Card> search(String search) {
        return (root, query, builder) -> {
            if (!StringUtils.hasText(search)) {
                return builder.conjunction();
            }
            String value = "%" + search.trim().toLowerCase() + "%";
            return builder.or(
                    builder.like(builder.lower(root.get("last4")), value),
                    builder.like(builder.lower(root.get("owner").get("username")), value)
            );
        };
    }
}
