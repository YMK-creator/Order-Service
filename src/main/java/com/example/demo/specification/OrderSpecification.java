package com.example.demo.specification;

import com.example.demo.model.Order;
import com.example.demo.model.OrderStatus;
import org.springframework.data.jpa.domain.Specification;
import java.time.LocalDateTime;
import java.util.List;

public class OrderSpecification {

    public static Specification<Order> createdBetween(
            LocalDateTime from,
            LocalDateTime to
    ) {
        return (root, query, cb) -> {
            if (from == null || to == null) {
                return cb.conjunction();
            }
            return cb.between(root.get("createdAt"), from, to);
        };
    }

    public static Specification<Order> hasStatuses(
            List<OrderStatus> statuses
    ) {
        return (root, query, cb) -> {
            if (statuses == null || statuses.isEmpty()) {
                return cb.conjunction();
            }
            return root.get("status").in(statuses);
        };
    }

    public static Specification<Order> notDeleted() {
        return (root, query, cb) ->
                cb.isFalse(root.get("deleted"));
    }
}
