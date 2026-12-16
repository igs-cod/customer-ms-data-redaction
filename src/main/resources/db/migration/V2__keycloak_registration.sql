
ALTER TABLE customer
    ADD COLUMN keycloak_id varchar(36),
    ADD COLUMN registration_id VARCHAR(36),
    ADD COLUMN registration_status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE';

ALTER TABLE customer
    ADD CONSTRAINT uk_customer_keycloak_id UNIQUE  (keycloak_id),
    ADD CONSTRAINT uk_customer_registration_id UNIQUE (registration_id);