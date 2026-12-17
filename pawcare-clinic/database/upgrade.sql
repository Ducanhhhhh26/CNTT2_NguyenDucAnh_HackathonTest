-- Run once on the original V1 schema, before starting the new backend.
USE pawcare_db;
ALTER TABLE stays
  ADD COLUMN reschedule_count INT NOT NULL DEFAULT 0,
  ADD COLUMN total_fee INT NOT NULL DEFAULT 0,
  ADD COLUMN discount INT NOT NULL DEFAULT 0,
  ADD COLUMN final_amount INT NOT NULL DEFAULT 0;
UPDATE stays SET final_amount = total_price WHERE status = 'COMPLETED';

CREATE TABLE reschedule_logs (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  stay_id BIGINT NOT NULL,
  old_date DATE NOT NULL,
  new_date DATE NOT NULL,
  days_before INT NOT NULL,
  fee INT NOT NULL,
  action_date DATE NOT NULL,
  FOREIGN KEY (stay_id) REFERENCES stays(id)
);
