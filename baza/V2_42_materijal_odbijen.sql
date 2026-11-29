USE studentshareetf_db;

ALTER TABLE materijal
  ADD COLUMN Odbijen     BIT(1)   NOT NULL DEFAULT b'0',
  ADD COLUMN DatumObrade DATETIME NULL;

CREATE INDEX IX_MATERIJAL_DATUM     ON materijal (DatumPostavljanja);
CREATE INDEX IX_MATERIJAL_MODERATOR ON materijal (ModeratorId, DatumObrade);
