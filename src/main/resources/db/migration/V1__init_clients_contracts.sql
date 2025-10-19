-- V1__init_clients_contracts.sql

CREATE TABLE client (
    id VARCHAR(36) PRIMARY KEY,
    type VARCHAR(10) NOT NULL CHECK (type IN ('person', 'company')),
    name VARCHAR(255) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    email VARCHAR(255) NOT NULL,
    birthdate DATE,
    company_identifier VARCHAR(50),
    CONSTRAINT unique_company_identifier UNIQUE (company_identifier),
    CONSTRAINT chk_person_birthdate CHECK (
        (type = 'person' AND birthdate IS NOT NULL AND company_identifier IS NULL)
        OR
        (type = 'company' AND company_identifier IS NOT NULL AND birthdate IS NULL)
    )
);

CREATE TABLE contract (
    id VARCHAR(36) PRIMARY KEY,
    client_id VARCHAR(36) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE,
    cost_amount DECIMAL(12,2) NOT NULL CHECK (cost_amount >= 0),
    update_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_client FOREIGN KEY (client_id) REFERENCES client(id) ON DELETE CASCADE
);

CREATE INDEX idx_contract_client_id ON contract(client_id);
CREATE INDEX idx_contract_end_date ON contract(end_date);
CREATE INDEX idx_contract_update_date ON contract(update_date);