
package com.quizarena.service;

import com.quizarena.dto.ParticipantView;
import com.quizarena.dto.RoomLobbyView;
import com.quizarena.dto.RoomSummaryView;
import com.quizarena.entity.Room;
import com.quizarena.entity.RoomParticipant;
import com.quizarena.entity.RoomStatus;
import com.quizarena.entity.User;
import com.quizarena.repository.RoomParticipantRepository;
import com.quizarena.repository.RoomRepository;
import com.quizarena.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

@Service
public class RoomService {

    public static final int MIN_PLAYERS = 2;
    public static final int MAX_PLAYERS = 20;

    private static final int ROOM_CODE_LENGTH = 6;
    private static final int MAX_CODE_GENERATION_ATTEMPTS = 25;

    private static final String ROOM_CODE_ALPHABET =
            "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private static final Pattern ROOM_CODE_PATTERN =
            Pattern.compile("^[A-Z0-9]{6}$");

    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");

    private final RoomRepository roomRepository;
    private final RoomParticipantRepository roomParticipantRepository;
    private final UserRepository userRepository;

    private final SecureRandom secureRandom = new SecureRandom();

    public RoomService(
            RoomRepository roomRepository,
            RoomParticipantRepository roomParticipantRepository,
            UserRepository userRepository) {

        this.roomRepository = roomRepository;
        this.roomParticipantRepository = roomParticipantRepository;
        this.userRepository = userRepository;
    }

    // CREATE ROOM
    @Transactional
    public Room createRoom(String userEmail, int maxPlayers) {

        if (maxPlayers < MIN_PLAYERS || maxPlayers > MAX_PLAYERS) {
            throw new IllegalArgumentException(
                    "Maximum players must be between "
                    + MIN_PLAYERS + " and " + MAX_PLAYERS + "."
            );
        }

        User host = findUserByEmail(userEmail);

        String code = generateUniqueRoomCode();

        Room room = new Room();
        room.setRoomCode(code);
        room.setHost(host);
        room.setMaxPlayers(maxPlayers);
        room.setStatus(RoomStatus.WAITING);

        Room savedRoom = roomRepository.saveAndFlush(room);

        roomParticipantRepository.saveAndFlush(
                new RoomParticipant(savedRoom, host)
        );

        return savedRoom;
    }

    // JOIN ROOM
    @Transactional
    public Room joinRoom(String userEmail, String rawRoomCode) {

        String roomCode = normalizeAndValidateCode(rawRoomCode);
        User user = findUserByEmail(userEmail);

        Room room = roomRepository.findByRoomCodeForUpdate(roomCode)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No room found with code " + roomCode + "."
                ));

        if (roomParticipantRepository.existsByRoomIdAndUserId(
                room.getId(), user.getId())) {

            throw new IllegalArgumentException(
                    "You have already joined room " + roomCode + "."
            );
        }

        if (room.getStatus() != RoomStatus.WAITING) {
            throw new IllegalArgumentException(
                    "Room " + roomCode + " is no longer accepting new players."
            );
        }

        long currentCount =
                roomParticipantRepository.countByRoomId(room.getId());

        if (currentCount >= room.getMaxPlayers()) {
            throw new IllegalArgumentException(
                    "Room " + roomCode + " is already full."
            );
        }

        roomParticipantRepository.saveAndFlush(
                new RoomParticipant(room, user)
        );

        return room;
    }

    // GET ROOM LOBBY
    @Transactional(readOnly = true)
    public RoomLobbyView getLobbyView(
            String userEmail, String rawRoomCode) {

        String roomCode = normalizeAndValidateCode(rawRoomCode);
        User currentUser = findUserByEmail(userEmail);

        Room room = roomRepository.findByRoomCodeWithHost(roomCode)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No room found with code " + roomCode + "."
                ));

        List<RoomParticipant> participants =
                roomParticipantRepository
                        .findByRoomIdWithUserOrderByJoinedAtAsc(room.getId());

        boolean isParticipant = participants.stream()
                .anyMatch(p -> p.getUser().getId()
                        .equals(currentUser.getId()));

        if (!isParticipant) {
            throw new IllegalArgumentException(
                    "Join room " + roomCode
                    + " using the room code before entering the lobby."
            );
        }

        Long hostId = room.getHost().getId();

        List<ParticipantView> participantViews = participants.stream()
                .map(p -> new ParticipantView(
                        p.getUser().getUsername(),
                        p.getUser().getFullName(),
                        p.getUser().getId().equals(hostId),
                        p.getUser().getId().equals(currentUser.getId()),
                        p.getJoinedAt() != null
                                ? p.getJoinedAt().format(TIME_FORMATTER)
                                : "—"
                ))
                .toList();

        return new RoomLobbyView(
                room.getRoomCode(),
                room.getHost().getUsername(),
                room.getHost().getFullName(),
                participantViews.size(),
                room.getMaxPlayers(),
                room.getStatus(),
                hostId.equals(currentUser.getId()),
                room.getCreatedAt() != null
                        ? room.getCreatedAt().format(TIME_FORMATTER)
                        : "—",
                participantViews
        );
    }

    // LEAVE ROOM
    @Transactional
    public void leaveRoom(String userEmail, String rawRoomCode) {

        String roomCode = normalizeAndValidateCode(rawRoomCode);
        User currentUser = findUserByEmail(userEmail);

        Room room = roomRepository.findByRoomCodeForUpdate(roomCode)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No room found with code " + roomCode + "."
                ));

        RoomParticipant membership =
                roomParticipantRepository
                        .findByRoomIdAndUserId(
                                room.getId(), currentUser.getId())
                        .orElseThrow(() -> new IllegalArgumentException(
                                "You are not a member of room " + roomCode + "."
                        ));

        boolean wasHost =
                room.getHost().getId().equals(currentUser.getId());

        roomParticipantRepository.delete(membership);
        roomParticipantRepository.flush();

        if (wasHost) {

            List<RoomParticipant> remaining =
                    roomParticipantRepository
                            .findByRoomIdWithUserOrderByJoinedAtAsc(
                                    room.getId());

            if (remaining.isEmpty()) {
                room.setStatus(RoomStatus.CLOSED);
            } else {
                room.setHost(remaining.get(0).getUser());
            }

            roomRepository.save(room);
        }
    }

    // START ROOM
    @Transactional
    public void startRoom(String userEmail, String rawRoomCode) {

        String roomCode = normalizeAndValidateCode(rawRoomCode);
        User currentUser = findUserByEmail(userEmail);

        Room room = roomRepository.findByRoomCodeForUpdate(roomCode)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No room found with code " + roomCode + "."
                ));

        if (!room.getHost().getId().equals(currentUser.getId())) {
            throw new IllegalStateException(
                    "Only the room host can start the quiz."
            );
        }

        if (room.getStatus() != RoomStatus.WAITING) {
            throw new IllegalArgumentException(
                    "Room " + roomCode
                    + " cannot be started from status " + room.getStatus() + "."
            );
        }

        long participantCount =
                roomParticipantRepository.countByRoomId(room.getId());

        // At least two players are required.
        if (participantCount < MIN_PLAYERS) {
            throw new IllegalArgumentException(
                    "At least 2 players are required to start the quiz."
            );
        }

        room.setStatus(RoomStatus.IN_PROGRESS);
        room.setStartedAt(LocalDateTime.now());

        roomRepository.save(room);
    }

    // GET ACTIVE ROOMS FOR CURRENT USER
    @Transactional(readOnly = true)
    public List<RoomSummaryView> getActiveRoomsForUser(String userEmail) {

        User user = findUserByEmail(userEmail);

        List<RoomParticipant> memberships =
                roomParticipantRepository.findActiveMembershipsByUserId(
                        user.getId(),
                        EnumSet.of(
                                RoomStatus.WAITING,
                                RoomStatus.IN_PROGRESS
                        )
                );

        return memberships.stream()
                .map(rp -> {

                    Room room = rp.getRoom();

                    int count = (int)
                            roomParticipantRepository.countByRoomId(
                                    room.getId());

                    return new RoomSummaryView(
                            room.getRoomCode(),
                            room.getHost().getUsername(),
                            count,
                            room.getMaxPlayers(),
                            room.getStatus(),
                            room.getHost().getId().equals(user.getId())
                    );
                })
                .toList();
    }

    // FIND AUTHENTICATED USER
    private User findUserByEmail(String rawEmail) {

        if (rawEmail == null || rawEmail.isBlank()) {
            throw new IllegalStateException(
                    "Authenticated user email is missing."
            );
        }

        String email = rawEmail.trim().toLowerCase(Locale.ROOT);

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException(
                        "Authenticated player account could not be found."
                ));
    }

    // VALIDATE ROOM CODE
    private String normalizeAndValidateCode(String rawRoomCode) {

        if (rawRoomCode == null || rawRoomCode.isBlank()) {
            throw new IllegalArgumentException("Room code is required.");
        }

        String normalized =
                rawRoomCode.trim().toUpperCase(Locale.ROOT);

        if (!ROOM_CODE_PATTERN.matcher(normalized).matches()) {
            throw new IllegalArgumentException(
                    "Invalid room code. Enter a 6-character alphanumeric code."
            );
        }

        return normalized;
    }

    // GENERATE UNIQUE ROOM CODE
    private String generateUniqueRoomCode() {

        for (int i = 0; i < MAX_CODE_GENERATION_ATTEMPTS; i++) {

            StringBuilder sb =
                    new StringBuilder(ROOM_CODE_LENGTH);

            for (int c = 0; c < ROOM_CODE_LENGTH; c++) {

                int index =
                        secureRandom.nextInt(ROOM_CODE_ALPHABET.length());

                sb.append(ROOM_CODE_ALPHABET.charAt(index));
            }

            String candidate = sb.toString();

            if (!roomRepository.existsByRoomCode(candidate)) {
                return candidate;
            }
        }

        throw new IllegalStateException(
                "Unable to allocate a unique room code. Please try again."
        );
    }
}
