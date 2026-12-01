CREATE TABLE stages (
  id BIGINT NOT NULL PRIMARY KEY,
  slug VARCHAR(64) NOT NULL UNIQUE,
  title VARCHAR(120) NOT NULL,
  description VARCHAR(1000) NOT NULL,
  display_order INT NOT NULL UNIQUE,
  status VARCHAR(20) NOT NULL CHECK (status IN ('available', 'coming-soon'))
);
CREATE TABLE exercises (
  id BIGINT NOT NULL PRIMARY KEY,
  stage_id BIGINT NOT NULL,
  slug VARCHAR(64) NOT NULL,
  title VARCHAR(120) NOT NULL,
  description VARCHAR(1000) NOT NULL,
  exercise_type VARCHAR(64) NOT NULL,
  display_order INT NOT NULL,
  status VARCHAR(20) NOT NULL CHECK (status IN ('available', 'coming-soon')),
  CONSTRAINT fk_exercise_stage FOREIGN KEY (stage_id) REFERENCES stages(id),
  CONSTRAINT uq_exercise_slug UNIQUE (stage_id, slug),
  CONSTRAINT uq_exercise_order UNIQUE (stage_id, display_order)
);
CREATE TABLE exercise_modes (
  id BIGINT NOT NULL PRIMARY KEY,
  exercise_id BIGINT NOT NULL,
  slug VARCHAR(64) NOT NULL,
  title VARCHAR(120) NOT NULL,
  description VARCHAR(1000) NOT NULL,
  mode_type VARCHAR(64) NOT NULL,
  display_order INT NOT NULL,
  status VARCHAR(20) NOT NULL CHECK (status IN ('available', 'coming-soon')),
  CONSTRAINT fk_mode_exercise FOREIGN KEY (exercise_id) REFERENCES exercises(id),
  CONSTRAINT uq_mode_slug UNIQUE (exercise_id, slug),
  CONSTRAINT uq_mode_order UNIQUE (exercise_id, display_order)
);
CREATE TABLE exercise_configurations (
  id BIGINT NOT NULL PRIMARY KEY,
  exercise_id BIGINT NOT NULL,
  configuration_json LONGTEXT NOT NULL CHECK (JSON_VALID(configuration_json)),
  version INT NOT NULL CHECK (version > 0),
  updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  CONSTRAINT fk_configuration_exercise FOREIGN KEY (exercise_id) REFERENCES exercises(id),
  CONSTRAINT uq_configuration_version UNIQUE (exercise_id, version)
);
