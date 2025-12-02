-- DROP TABLE IF EXISTS games;
CREATE TABLE IF NOT EXISTS games (
                                     id UUID PRIMARY KEY,
                                     owner UUID PRIMARY KEY,
                                     url VARCHAR(255) NOT NULL,
                                     game_name VARCHAR(255) NOT NULL,
                                     picture_url VARCHAR(255) NOT NULL,
                                     description VARCHAR(255) NOT NULL,
                                     rules VARCHAR(255) NOT NULL,
                                     max_players INTEGER NOT NULL
    );

-- Insert a sample game
INSERT INTO games (id, owner, url, game_name, picture_url, description, rules, max_players)
VALUES (
           '123e4567-e89b-12d3-a456-426614174000',
           'aa4ed995-ec65-4a03-b23b-de3c9b4b9a39',
           'http://localhost:5172',
           'Tic Tac Toe',
           'https://thumbs.dreamstime.com/b/tic-tac-toe-1181202.jpg',
           'Your Average Tic Tac Toe',
           'You Should Know',
           2
       ) ON CONFLICT (id) DO NOTHING;

-- Insert achievements for Tic Tac Toe
INSERT INTO achievements (id, game_id, name, description, criteria) VALUES
                                                                        ('123e4567-e89b-12d3-a456-426614174001', '123e4567-e89b-12d3-a456-426614174000', 'First Victory', 'Win your first Tic Tac Toe game', '{"type":"WINS_COUNT","threshold":1}'),
                                                                        ('123e4567-e89b-12d3-a456-426614174002', '123e4567-e89b-12d3-a456-426614174000', 'Speed Demon', 'Win in 5 moves (perfect X game)', '{"type":"PERFECT_GAME","threshold":1}'),
                                                                        ('123e4567-e89b-12d3-a456-426614174003', '123e4567-e89b-12d3-a456-426614174000', 'Winning Streak', 'Win 3 games in a row', '{"type":"WIN_STREAK","threshold":3}'),
                                                                        ('123e4567-e89b-12d3-a456-426614174004', '123e4567-e89b-12d3-a456-426614174000', 'Tic Tac Master', 'Win 10 games', '{"type":"WINS_COUNT","threshold":10}'),
                                                                        ('123e4567-e89b-12d3-a456-426614174005', '123e4567-e89b-12d3-a456-426614174000', 'Century Scorer', 'Score 100 points total', '{"type":"SCORE_THRESHOLD","threshold":100}')
    ON CONFLICT (id) DO NOTHING;



