package com.literandltx.server.repository;

import com.literandltx.server.model.ShortLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ShortLinkRepository extends JpaRepository<ShortLink, UUID> {

    boolean existsByShortCode(String shortCode);

    Optional<ShortLink> findByShortCode(String shortCode);

    @Modifying
    @Query("UPDATE ShortLink s SET s.clickCount = s.clickCount + 1 WHERE s.id = :id")
    void incrementClickCount(@Param("id") String id);

}
