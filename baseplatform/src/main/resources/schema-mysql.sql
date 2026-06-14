CREATE TABLE IF NOT EXISTS drone (
    id                       BIGINT PRIMARY KEY AUTO_INCREMENT,
    name                     VARCHAR(128)  NOT NULL,
    serial_number            VARCHAR(64)   NOT NULL,
    empty_weight_kg          DOUBLE,
    max_takeoff_weight_kg    DOUBLE,
    endurance_minutes        INT,
    battery_capacity_mah     INT,
    max_altitude_meters      INT,
    max_horizontal_speed_kmh DOUBLE,
    camera_spec              VARCHAR(256),
    wind_resistance_level    INT,
    ai_attributes            TEXT,
    remark                   VARCHAR(512),
    created_at               VARCHAR(32),
    updated_at               VARCHAR(32)
);

CREATE INDEX idx_drone_serial ON drone (serial_number);
