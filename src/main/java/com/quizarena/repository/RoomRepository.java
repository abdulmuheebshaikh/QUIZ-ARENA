
package com.quizarena.repository;

import com.quizarena.entity.Room;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface RoomRepository extends JpaRepository<Room, Long> {

    boolean existsByRoomCode(String roomCode);

    Optional<Room> findByRoomCode(String roomCode);

    @Query("SELECT r FROM Room r JOIN FETCH r.host WHERE r.roomCode = :roomCode")
    Optional<Room> findByRoomCodeWithHost(@Param("roomCode") String roomCode);

    @Query(
        value = "SELECT * FROM rooms WHERE room_code = :roomCode FOR UPDATE",
        nativeQuery = true
    )
    Optional<Room> findByRoomCodeForUpdate(@Param("roomCode") String roomCode);
}
