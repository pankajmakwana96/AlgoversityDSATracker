-- Create user_progress table
CREATE TABLE user_progress (
    id BIGSERIAL PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    question_id BIGINT NOT NULL REFERENCES questions(id) ON DELETE CASCADE,
    status VARCHAR(20) NOT NULL DEFAULT 'NOT_STARTED',
    attempt_count INTEGER NOT NULL DEFAULT 0,
    time_spent_seconds BIGINT NOT NULL DEFAULT 0,
    first_solved_at TIMESTAMP,
    last_attempt_at TIMESTAMP,
    notes TEXT,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    CONSTRAINT uk_user_question UNIQUE (user_id, question_id)
);

-- Create indexes for user_progress
CREATE INDEX idx_progress_user ON user_progress(user_id);
CREATE INDEX idx_progress_question ON user_progress(question_id);
CREATE INDEX idx_progress_status ON user_progress(user_id, status);

-- Add constraints
ALTER TABLE user_progress ADD CONSTRAINT chk_progress_status
    CHECK (status IN ('NOT_STARTED', 'IN_PROGRESS', 'SOLVED', 'REVISION'));
