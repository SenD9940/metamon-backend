package com.orinan.db.user;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {

    Optional<UserEntity> findFirstByEmailSearchHash(String emailSearchHash);

    boolean existsByEmailSearchHash(String emailSearchHash);


}
