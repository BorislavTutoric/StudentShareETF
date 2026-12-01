USE studentshareetf_db;

ALTER TABLE obaveza
  ADD COLUMN Obavljena       BIT(1)   NOT NULL DEFAULT b'0',
  ADD COLUMN DatumObavljanja DATETIME NULL;

CREATE INDEX IX_OBAVEZA_STUDENT_DATUM ON obaveza (StudentId, DatumVrijeme);
