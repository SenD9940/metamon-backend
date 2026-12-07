package com.orinan.db.user;
import com.orinan.db.user.enums.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.orinan.db.user.enums.UserRole;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {

    Optional<UserEntity> findFirstByEmailSearchHash(String emailSearchHash);

    Optional<UserEntity> findFirstByIdAndStatus(Long id, UserStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<UserEntity> findByEmailSearchHashAndStatus(String emailSearchHash, UserStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<UserEntity> findFirstById(Long id);

    @Query("""
            select u from UserEntity u where (:role is null or u.role = :role)
              and (:status is null or u.status = :status)
              and (:search is null or locate(lower(:search), lower(u.name)) > 0 or u.emailSearchHash = :emailHash)
            """)
    Page<UserEntity> search(@Param("role") UserRole role, @Param("status") UserStatus status,
                            @Param("search") String search, @Param("emailHash") String emailHash, Pageable pageable);

    long countByStatus(UserStatus status);

    interface SignupDay {
        LocalDate getSignupDay();
        long getTotal();
    }

    @Query("""
            select cast(u.registeredAt as LocalDate) as signupDay, count(u) as total
            from UserEntity u where u.registeredAt >= :start and u.registeredAt < :end
            group by cast(u.registeredAt as LocalDate)
            """)
    List<SignupDay> signupDays(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    boolean existsByEmailSearchHash(String emailSearchHash);


}
