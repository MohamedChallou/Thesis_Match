-- Für Optimistic Locking.
ALTER TABLE betreuer ADD COLUMN version INTEGER NOT NULL DEFAULT 0;

-- Die Anwendung sucht Betreuende über die GitHub-ID, sie darf nur einmal vorkommen.
ALTER TABLE betreuer ADD CONSTRAINT betreuer_fach_id_eindeutig UNIQUE (fach_id);
