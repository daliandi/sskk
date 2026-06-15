CREATE TABLE IF NOT EXISTS drone (
    id                       INTEGER PRIMARY KEY AUTOINCREMENT,
    name                     VARCHAR(128)  NOT NULL,
    serial_number            VARCHAR(64)   NOT NULL,
    empty_weight_kg          REAL,
    max_takeoff_weight_kg    REAL,
    endurance_minutes        INTEGER,
    battery_capacity_mah     INTEGER,
    max_altitude_meters      INTEGER,
    max_horizontal_speed_kmh REAL,
    camera_spec              VARCHAR(256),
    wind_resistance_level    INTEGER,
    ai_attributes            TEXT,
    remark                   VARCHAR(512),
    created_at               VARCHAR(32),
    updated_at               VARCHAR(32)
);

CREATE INDEX IF NOT EXISTS idx_drone_serial ON drone (serial_number);
