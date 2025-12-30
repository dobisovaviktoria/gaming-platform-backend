CREATE TABLE IF NOT EXISTS games (
                       game_id UUID PRIMARY KEY,
                       player_x_name TEXT NOT NULL,       -- X player name
                       player_x_id UUID,                  -- Only for human, NULL for AI
                       player_o_name TEXT NOT NULL,       -- O player name (AI or human)
                       player_o_id UUID,                  -- Only for human, NULL for AI
                       player_x_ai_level TEXT,            -- NULL if human
                       player_o_ai_level TEXT,            -- AI difficulty or NULL if human
                       game_start_timestamp TIMESTAMP NOT NULL,
                       game_end_timestamp TIMESTAMP,
                       game_type TEXT NOT NULL,           -- 'human_vs_ai' or 'ai_vs_ai'
                       status TEXT NOT NULL,              -- 'in_progress', 'won', 'draw'
                       winner TEXT                        -- 'X', 'O', or NULL for draw
);


CREATE TABLE IF NOT EXISTS game_states (
                             state_id SERIAL PRIMARY KEY,
                             game_id UUID NOT NULL REFERENCES games(game_id),
                             move_number INTEGER NOT NULL,
                             board_state TEXT NOT NULL,
                             current_turn VARCHAR(1) NOT NULL,
                             legal_moves TEXT NOT NULL,
                             evaluation_score FLOAT NOT NULL,
                             timestamp TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS moves (
                       move_id UUID PRIMARY KEY,
                       game_id UUID NOT NULL REFERENCES games(game_id) ON DELETE CASCADE,
                       move_number INT NOT NULL,
                       player_symbol TEXT NOT NULL,       -- 'X' or 'O'
                       player_name TEXT NOT NULL,         -- Human or AI name
                       player_id UUID,                    -- Only for human, NULL for AI
                       player_ai_level TEXT,              -- NULL for human, AI difficulty for AI
                       position INT NOT NULL,             -- 1–9
                       timestamp TIMESTAMP NOT NULL
);


CREATE TABLE IF NOT EXISTS ai_decisions (
                              decision_id SERIAL PRIMARY KEY,
                              game_id UUID NOT NULL REFERENCES games(game_id),
                              move_number INTEGER NOT NULL,
                              ai_name VARCHAR(50) NOT NULL,
                              simulations_used INTEGER NOT NULL,

                              chosen_move INTEGER NOT NULL,
                              chosen_move_visits INTEGER NOT NULL,
                              chosen_move_winrate FLOAT NOT NULL,

                              all_child_visits JSONB NOT NULL,
                              all_child_winrates JSONB NOT NULL,
                              all_child_ucb_scores JSONB NOT NULL,

                              timestamp TIMESTAMP NOT NULL
);


CREATE INDEX idx_games_players ON games(player_x_id, player_o_id);
CREATE INDEX idx_game_states_game ON game_states(game_id);
CREATE INDEX idx_moves_game ON moves(game_id);