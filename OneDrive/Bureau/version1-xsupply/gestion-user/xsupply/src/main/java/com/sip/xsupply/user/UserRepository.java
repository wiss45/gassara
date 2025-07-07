package com.sip.xsupply.user;

import org.springframework.data.domain.Pageable;

import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email); // Vérifie si l'email existe déjà


    @Query(value = """
        SELECT DISTINCT u FROM User u\s
        LEFT JOIN u.roles r
        WHERE (:userId IS NULL OR u.id != :userId)
        AND (:roleName IS NULL OR :roleName IN (SELECT r2.name FROM u.roles r2))
        AND (:searchTerm IS NULL OR LOWER(u.firstname) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
               OR LOWER(u.lastname) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
            OR LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')))
       \s""",
            countQuery = """
        SELECT COUNT(DISTINCT u) FROM User u\s
        LEFT JOIN u.roles r
        WHERE (:userId IS NULL OR u.id != :userId)
        AND (:roleName IS NULL OR :roleName IN (SELECT r2.name FROM u.roles r2))
        AND (:searchTerm IS NULL OR LOWER(u.firstname) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
               OR LOWER(u.lastname) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
            OR LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')))
       \s""")
    Page<User> findUsersWithFilters(
            @Param("userId") Integer userId,
            @Param("roleName") String roleName,
            @Param("searchTerm") String searchTerm,
            Pageable pageable
    );


  /*  @Query("""
            SELECT u FROM User u
            WHERE u.id NOT IN (
                SELECT DISTINCT us.id
                FROM Company w
                JOIN w.users us
                WHERE w.id = :companyId
            )
            """)
    List<User> findUsersNotInCompany(@Param("companyId") Long companyId);


    @Query("SELECT u FROM User u JOIN u.companys w WHERE w.id = :companyId AND u.id != :currentUserId")
    List<User> findUsersInCompanyExceptCurrentUser(@Param("companyId") Long companyId, @Param("currentUserId") Integer currentUserId);
*/




}
