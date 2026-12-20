CREATE TABLE IF NOT EXISTS intersections (
    id UUID PRIMARY KEY,
    name TEXT NOT NULL,
    type TEXT NOT NULL,
    ring_lanes INT NOT NULL,
    step_count INT NOT NULL,
    seq INT NOT NULL
);

CREATE TABLE IF NOT EXISTS roads (
    id UUID PRIMARY KEY,
    intersection_id UUID REFERENCES intersections(id) ON DELETE CASCADE,
    road_index INT NOT NULL,
    name TEXT NOT NULL,
    lanes INT NOT NULL,
    length INT NOT NULL,
    light_green BOOLEAN,
    sign_type TEXT
);

CREATE TABLE IF NOT EXISTS vehicles (
    id UUID PRIMARY KEY,
    intersection_id UUID REFERENCES intersections(id) ON DELETE CASCADE,
    road_index INT NOT NULL,
    label TEXT NOT NULL,
    type TEXT NOT NULL,
    maneuver TEXT NOT NULL,
    lane INT NOT NULL,
    head_pos INT NOT NULL,
    target_road_index INT NOT NULL
);