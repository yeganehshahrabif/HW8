

CREATE TABLE IF NOT EXISTS users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(50) NOT NULL
);

CREATE TABLE IF NOT EXISTS bank_cards (
    id SERIAL PRIMARY KEY,
    card_number VARCHAR(30) UNIQUE NOT NULL,
    cvv2 VARCHAR(3) NOT NULL,
    exp_date DATE NOT NULL,
    balance NUMERIC(15,2) NOT NULL,
    bank_name VARCHAR(50) NOT NULL,
    user_id INT REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS transactions (
    id SERIAL PRIMARY KEY,
    amount NUMERIC(20) NOT NULL,
    transfer_type VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    sender_card_id INT REFERENCES bank_cards(id),
    receiver_card_id INT REFERENCES bank_cards(id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
