CREATE TABLE IF NOT EXISTS brands (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    active BOOLEAN DEFAULT TRUE,
    create_by VARCHAR(255),
    create_at TIMESTAMP,
    update_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    active BOOLEAN DEFAULT TRUE,
    create_by VARCHAR(255),
    create_at TIMESTAMP,
    update_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS stores (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    create_by VARCHAR(255),
    active BOOLEAN DEFAULT TRUE,
    create_at TIMESTAMP,
    update_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS products (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    presentation VARCHAR(255),
    description TEXT,
    price DECIMAL(19, 2),
    stock INTEGER DEFAULT 0,
    brand_id BIGINT,
    categorie_id BIGINT,
    create_by VARCHAR(255),
    active BOOLEAN DEFAULT TRUE,
    create_at TIMESTAMP,
    update_at TIMESTAMP
);
