CREATE TABLE stocks (
    id UUID PRIMARY KEY,
    product_id VARCHAR(100) NOT NULL UNIQUE,
    product_name VARCHAR(255) NOT NULL,
    available_quantity INTEGER NOT NULL,
    reserved_quantity INTEGER NOT NULL,
    version BIGINT NOT NULL
);

INSERT INTO stocks (
    id,
    product_id,
    product_name,
    available_quantity,
    reserved_quantity,
    version
)
VALUES
    (
        gen_random_uuid(),
        'PROD-001',
        'Laptop',
        10,
        0,
        0
    ),
    (
        gen_random_uuid(),
        'PROD-002',
        'Keyboard',
        20,
        0,
        0
    ),
    (
        gen_random_uuid(),
        'PROD-003',
        'Mouse',
        50,
        0,
        0
    );