package be.kdg.banditgames.player.adapter.out.playerAchievement;

import be.kdg.banditgames.player.domain.PlayerAchievementProgress;
import be.kdg.banditgames.player.domain.valueobject.PlayerId;
import be.kdg.banditgames.player.port.out.LoadPlayerAchievementPort;
import be.kdg.banditgames.player.port.out.SavePlayerAchievementPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class PlayerAchievementJpaAdapter implements LoadPlayerAchievementPort, SavePlayerAchievementPort {

    private final PlayerAchievementRepository jpaRepo;
    private final PlayerAchievementEntityMapper mapper;

    public PlayerAchievementJpaAdapter(PlayerAchievementRepository jpaRepo,
                                       PlayerAchievementEntityMapper mapper) {
        this.jpaRepo = jpaRepo;
        this.mapper = mapper;
    }

    @Override
    public Optional<PlayerAchievementProgress> findByPlayerIdAndAchievementId(PlayerId playerId, String achievementId) {
        return jpaRepo.findByPlayerIdAndAchievementId(playerId.value(), achievementId)
                .map(mapper::toDomain);
    }

    @Override
    public PlayerAchievementProgress save(PlayerAchievementProgress progress) {
        PlayerAchievementEntity entity = mapper.toEntity(progress);
        return mapper.toDomain(jpaRepo.save(entity));
    }

    @Override
    public List<PlayerAchievementProgress> findByPlayerId(PlayerId playerId) {
        return jpaRepo.findByPlayerId(playerId.value())
                .stream()
                .map(mapper::toDomain)
                .toList();
    }
}
