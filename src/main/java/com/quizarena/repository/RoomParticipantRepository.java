package com.quizarena.repository;

import com.quizarena.entity.RoomParticipant;
import com.quizarena.entity.RoomStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface RoomParticipantRepository extends JpaRepository<RoomParticipant, Long> {

    @Query("""
            SELECT rp FROM RoomParticipant rp
            JOIN FETCH rp.user
            WHERE rp.room.id = :roomId
            ORDER BY rp.joinedAt ASC, rp.id ASC
            """)
    List<RoomParticipant> findByRoomIdWithUserOrderByJoinedAtAsc(
            @Param("roomId") Long roomId);

    boolean existsByRoomIdAndUserId(Long roomId, Long userId);

    Optional<RoomParticipant> findByRoomIdAndUserId(Long roomId, Long userId);

    long countByRoomId(Long roomId);

    @Query("""
            SELECT rp FROM RoomParticipant rp
            JOIN FETCH rp.room r
            JOIN FETCH r.host
            WHERE rp.user.id = :userId AND r.status IN :statuses
            ORDER BY r.createdAt DESC
            """)
    List<RoomParticipant> findActiveMembershipsByUserId(
            @Param("userId") Long userId,
            @Param("statuses") Collection<RoomStatus> statuses);
}
