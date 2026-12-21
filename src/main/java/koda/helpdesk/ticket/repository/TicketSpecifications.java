package koda.helpdesk.ticket.repository;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import jakarta.persistence.criteria.Predicate;
import koda.helpdesk.ticket.dto.TicketFilterCriteria;
import koda.helpdesk.ticket.entity.Ticket;
import koda.helpdesk.user.entity.User;

public final class TicketSpecifications {

  private TicketSpecifications() {
  }

  public static Specification<Ticket> withFilterAndScope(
      TicketFilterCriteria criteria,
      User currentUser,
      boolean isAdmin,
      List<Long> memberTeamIds) {

    return (root, query, cb) -> {
      List<Predicate> predicates = new ArrayList<>();

      // 1. Access Scope Guard
      if (!isAdmin) {
        List<Predicate> scopePredicates = new ArrayList<>();
        // Requester selalu boleh melihat ticket miliknya sendiri
        scopePredicates.add(cb.equal(root.get("requester").get("id"), currentUser.getId()));
        // Agent / Supervisor boleh melihat ticket di tim tempat mereka aktif
        if (memberTeamIds != null && !memberTeamIds.isEmpty()) {
          scopePredicates.add(root.get("supportTeam").get("id").in(memberTeamIds));
        }
        predicates.add(cb.or(scopePredicates.toArray(new Predicate[0])));
      }

      // 2. Dynamic Filter Criteria
      if (criteria != null) {
        if (StringUtils.hasText(criteria.search())) {
          String pattern = "%" + criteria.search().trim().toLowerCase() + "%";
          predicates.add(cb.or(
              cb.like(cb.lower(root.get("title")), pattern),
              cb.like(cb.lower(root.get("ticketNumber")), pattern)));
        }
        if (criteria.categoryId() != null) {
          predicates.add(cb.equal(root.get("category").get("id"), criteria.categoryId()));
        }
        if (criteria.supportTeamId() != null) {
          predicates.add(cb.equal(root.get("supportTeam").get("id"), criteria.supportTeamId()));
        }
        if (criteria.assigneeId() != null) {
          predicates.add(cb.equal(root.get("assignee").get("id"), criteria.assigneeId()));
        }
        if (criteria.ticketType() != null) {
          predicates.add(cb.equal(root.get("ticketType"), criteria.ticketType()));
        }
        if (criteria.priority() != null) {
          predicates.add(cb.equal(root.get("priority"), criteria.priority()));
        }
        if (criteria.status() != null) {
          predicates.add(cb.equal(root.get("status"), criteria.status()));
        }
        if (criteria.createdFrom() != null) {
          predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), criteria.createdFrom()));
        }
        if (criteria.createdTo() != null) {
          predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), criteria.createdTo()));
        }
      }

      return cb.and(predicates.toArray(new Predicate[0]));
    };
  }
}