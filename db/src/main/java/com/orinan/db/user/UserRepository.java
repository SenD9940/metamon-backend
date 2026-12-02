package com.orinan.db.user;
import com.orinan.db.user.enums.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {

    Optional<UserEntity> findFirstByEmailSearchHash(String emailSearchHash);

    Optional<UserEntity> findFirstByIdAndStatus(Long id, UserStatus status);

    boolean existsByEmailSearchHash(String emailSearchHash);


}
