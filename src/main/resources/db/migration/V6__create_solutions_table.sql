-- Create solutions table
CREATE TABLE solutions (
    id BIGSERIAL PRIMARY KEY,
    question_id BIGINT NOT NULL REFERENCES questions(id) ON DELETE CASCADE,
    approach_name VARCHAR(100) NOT NULL,
    approach_order INTEGER NOT NULL DEFAULT 1,
    explanation TEXT,
    code TEXT NOT NULL,
    language VARCHAR(50) NOT NULL,
    time_complexity VARCHAR(100),
    space_complexity VARCHAR(100),
    active BOOLEAN NOT NULL DEFAULT TRUE
);

-- Create indexes for solutions
CREATE INDEX idx_solution_question ON solutions(question_id);
CREATE INDEX idx_solution_order ON solutions(question_id, approach_order);
