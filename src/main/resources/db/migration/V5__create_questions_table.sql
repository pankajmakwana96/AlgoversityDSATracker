-- Create questions table
CREATE TABLE questions (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    problem_statement TEXT,
    difficulty VARCHAR(20) NOT NULL,
    topic_id BIGINT REFERENCES topics(id) ON DELETE SET NULL,
    pattern_id BIGINT REFERENCES patterns(id) ON DELETE SET NULL,
    concept_explanation TEXT,
    external_link VARCHAR(500),
    hints TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

-- Create indexes for questions
CREATE INDEX idx_question_title ON questions(title);
CREATE INDEX idx_question_difficulty ON questions(difficulty);
CREATE INDEX idx_question_active ON questions(is_active);
CREATE INDEX idx_question_topic ON questions(topic_id);
CREATE INDEX idx_question_pattern ON questions(pattern_id);

-- Add constraints
ALTER TABLE questions ADD CONSTRAINT chk_difficulty CHECK (difficulty IN ('EASY', 'MEDIUM', 'HARD'));
