package be.kdg.banditgames.player.core;

import be.kdg.banditgames.player.domain.valueobject.Email;
import be.kdg.banditgames.player.domain.model.Player;
import be.kdg.banditgames.player.domain.valueobject.Username;
import be.kdg.banditgames.player.port.in.GetCurrentUserQuery;
import be.kdg.banditgames.player.port.in.PlayerQueryService;
import be.kdg.banditgames.player.port.out.PlayerRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlayerQueryServiceImpl implements PlayerQueryService {
    
    private final PlayerRepositoryPort playerRepositoryPort;
    
    public PlayerQueryServiceImpl(PlayerRepositoryPort playerRepositoryPort) {
        this.playerRepositoryPort = playerRepositoryPort;
    }
    
    @Override
    @Transactional
    public Player getCurrentPlayer(GetCurrentUserQuery query) {
        return playerRepositoryPort.findByAuthId(query.keycloakId())
            .orElseGet(() -> createNewPlayer(query));
    }


    private Player createNewPlayer(GetCurrentUserQuery query) {
        Player newPlayer = Player.createNew(
            new Username(query.username()),
            new Email(query.email())
        );
        
        return playerRepositoryPort.save(newPlayer, query.keycloakId());
    }
}
