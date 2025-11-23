package be.kdg.banditgames.player.port.in;

import be.kdg.banditgames.player.domain.model.Player;

public interface PlayerQueryService {
    Player getCurrentPlayer(GetCurrentUserQuery command);
}
