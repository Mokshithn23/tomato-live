
package com.tomato.tomato_live.rider.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.tomato.tomato_live.rider.entity.Rider;

import jakarta.persistence.LockModeType;

@Repository
public interface RiderRepository
        extends JpaRepository<Rider, UUID> {

    Optional<Rider> findByUser_Id(UUID userId);

    Optional<Rider> findByIdAndActiveTrue(UUID id);

    List<Rider> findByIdInAndActiveTrue(
        Collection<UUID> riderIds
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Rider r WHERE r.id = :id")
    Optional<Rider> findByIdForUpdate(
            @Param("id") UUID id
    );
    @Query("SELECT r.id FROM Rider r WHERE r.active = true")
    List<UUID> findActiveRiderIds();
}
