package be.kdg.banditgames.player.adapter.out;

import be.kdg.banditgames.player.domain.model.Player;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import be.kdg.banditgames.player.port.out.PlayerRepositoryPort;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class PlayerJpaAdapter implements PlayerRepositoryPort {
    
    private final PlayerRepository playerRepository;
    private final PlayerEntityMapper playerEntityMapper;
    
    public PlayerJpaAdapter(PlayerRepository playerRepository, PlayerEntityMapper playerEntityMapper) {
        this.playerRepository = playerRepository;
        this.playerEntityMapper = playerEntityMapper;
    }
    
    @Override
    public Optional<Player> findByAuthId(String authId) {
        return playerRepository.findByAuthId(authId)
                .map(playerEntityMapper::toDomain);
    }
    
    @Override
    public Optional<Player> findById(PlayerId playerId) {
        return playerRepository.findById(playerId.value())
                .map(playerEntityMapper::toDomain);
    }

    @Override
    public Player save(Player player, String authId) {
        PlayerEntity entity = playerEntityMapper.toEntity(player);
        entity.setAuthId(authId); // Map the Keycloak ID to authjId
        return playerEntityMapper.toDomain(playerRepository.save(entity));
    }
}
