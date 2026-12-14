ALTER TABLE account_payable
    ADD COLUMN supplier varchar(255),
    ADD COLUMN category varchar(20) NOT NULL DEFAULT 'PURCHASE',
    ADD CONSTRAINT account_payable_category_check CHECK (category IN ('PURCHASE', 'FIXED_COST'));

CREATE INDEX idx_account_payable_category_due_date ON account_payable (category, due_date, id);
