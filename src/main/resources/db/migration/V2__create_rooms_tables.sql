CREATE TABLE rooms (
    id BIGINT NOT NULL AUTO_INCREMENT,
    room_code VARCHAR(6) NOT NULL,
    host_id BIGINT NOT NULL,
    max_players INT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'WAITING',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    started_at TIMESTAMP NULL,

    PRIMARY KEY (id),
    UNIQUE KEY uk_rooms_room_code (room_code),
    KEY idx_rooms_host_id (host_id),
    KEY idx_rooms_status (status),
    CONSTRAINT fk_rooms_host FOREIGN KEY (host_id) REFERENCES users (id)
);

CREATE TABLE room_participants (
    id BIGINT NOT NULL AUTO_INCREMENT,
    room_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    joined_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    UNIQUE KEY uk_room_participants_room_user (room_id, user_id),
    KEY idx_room_participants_user_id (user_id),
    CONSTRAINT fk_room_participants_room FOREIGN KEY (room_id) REFERENCES rooms (id) ON DELETE CASCADE,
    CONSTRAINT fk_room_participants_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);
