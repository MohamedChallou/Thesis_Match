-- Das Formular erlaubt E-Mail-Adressen bis 254 Zeichen.
ALTER TABLE betreuer ALTER COLUMN email TYPE VARCHAR(254);

-- Der Katalog enthielt "Programmierpraktikum 1 " mit Leerzeichen am Ende.
UPDATE thema_requirement SET requirement = TRIM(requirement) WHERE requirement <> TRIM(requirement);
