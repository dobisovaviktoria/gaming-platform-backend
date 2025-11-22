CREATE TABLE IF NOT EXISTS games (
    id UUID PRIMARY KEY,
    max_players INTEGER NOT NULL,
    description VARCHAR(255) NOT NULL,
    is_available BOOLEAN NOT NULL DEFAULT true
);

-- Insert a sample game (Connect Four)
INSERT INTO games (id, max_players, description, is_available)
VALUES (
    '123e4567-e89b-12d3-a456-426614174000',
    2,
    'Tic Tac Toe',
    true
) ON CONFLICT (id) DO NOTHING;
