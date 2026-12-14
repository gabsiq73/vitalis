CREATE TABLE account_payable (
    id uuid PRIMARY KEY,
    name varchar(255) NOT NULL,
    amount numeric(12, 2) NOT NULL CHECK (amount > 0),
    purchase_date date NOT NULL,
    due_date date NOT NULL,
    paid_date date,
    payment_description varchar(2000)
);

CREATE INDEX idx_account_payable_due_date ON account_payable (due_date, id);
