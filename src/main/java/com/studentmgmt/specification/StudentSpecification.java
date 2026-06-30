package com.studentmgmt.specification;

import com.studentmgmt.entity.Student;
import com.studentmgmt.entity.User;
import jakarta.persistence.criteria.Join;
import org.springframework.data.jpa.domain.Specification;

public final class StudentSpecification {

    private StudentSpecification() {}

    public static Specification<Student> hasGradeLevel(String gradeLevel) {
        return (root, query, cb) ->
                gradeLevel == null ? null : cb.equal(root.get("gradeLevel"), gradeLevel);
    }

    public static Specification<Student> hasSection(String section) {
        return (root, query, cb) ->
                section == null ? null : cb.equal(root.get("section"), section);
    }

    public static Specification<Student> nameContains(String name) {
        return (root, query, cb) -> {
            if (name == null) return null;
            Join<Student, User> userJoin = root.join("user");
            String pattern = "%" + name.toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(userJoin.get("firstName")), pattern),
                    cb.like(cb.lower(userJoin.get("lastName")), pattern)
            );
        };
    }

    public static Specification<Student> emailContains(String email) {
        return (root, query, cb) -> {
            if (email == null) return null;
            Join<Student, User> userJoin = root.join("user");
            return cb.like(cb.lower(userJoin.get("email")), "%" + email.toLowerCase() + "%");
        };
    }
}
