USE studentshareetf_db;
SET NAMES utf8mb4;

SET @stari_safe_updates = @@SQL_SAFE_UPDATES;
SET SQL_SAFE_UPDATES = 0;

UPDATE student SET Smjer = 'Softversko inženjerstvo'
WHERE Smjer = 'Softversko inzenjerstvo';

UPDATE student SET Smjer = 'Računarsko inženjerstvo'
WHERE Smjer = 'Računarsko inzenjerstvo';

SET SQL_SAFE_UPDATES = @stari_safe_updates;

SELECT s.Smjer, COUNT(*) AS broj
FROM student s
LEFT JOIN smjer sm ON BINARY sm.Naziv = BINARY s.Smjer
WHERE sm.SmjerId IS NULL
GROUP BY s.Smjer;
