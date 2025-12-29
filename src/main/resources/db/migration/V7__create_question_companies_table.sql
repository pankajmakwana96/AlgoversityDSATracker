-- Create question_companies junction table
CREATE TABLE question_companies (
    question_id BIGINT NOT NULL REFERENCES questions(id) ON DELETE CASCADE,
    company_id BIGINT NOT NULL REFERENCES companies(id) ON DELETE CASCADE,
    PRIMARY KEY (question_id, company_id)
);

-- Create indexes for question_companies
CREATE INDEX idx_qc_question ON question_companies(question_id);
CREATE INDEX idx_qc_company ON question_companies(company_id);
