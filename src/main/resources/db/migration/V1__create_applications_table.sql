CREATE TABLE companies (
    id   INTEGER PRIMARY KEY,
    name TEXT    NOT NULL UNIQUE COLLATE NOCASE
);

CREATE TABLE locations (
    id   INTEGER PRIMARY KEY,
    name TEXT    NOT NULL UNIQUE COLLATE NOCASE
);

CREATE TABLE applications (
    id             INTEGER PRIMARY KEY,
    company_id     INTEGER NOT NULL REFERENCES companies (id),
    position       TEXT    NOT NULL,
    status         TEXT    NOT NULL CHECK (status IN ('applied', 'pending', 'rejected')),
    submitted_date TEXT    NOT NULL,
    closed_date    TEXT,
    resume_version TEXT,
    url            TEXT,

    CHECK ((status = 'rejected') = (closed_date IS NOT NULL))
);

CREATE TABLE application_locations (
    application_id INTEGER NOT NULL REFERENCES applications (id) ON DELETE CASCADE,
    location_id    INTEGER NOT NULL REFERENCES locations (id),

    PRIMARY KEY (application_id, location_id)
) WITHOUT ROWID;

