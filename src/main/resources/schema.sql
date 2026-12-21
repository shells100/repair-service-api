CREATE TABLE IF NOT EXISTS repair_request (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL,
    device VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    status VARCHAR(30)
);

CREATE TABLE IF NOT EXISTS repair_result (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    request_id BIGINT NOT NULL REFERENCES repair_request(id),
    work_description TEXT NOT NULL,
    price NUMERIC(12, 2) NOT NULL
);