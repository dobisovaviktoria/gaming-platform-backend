package be.kdg.banditgames.game.adapter.out.achievement;

import be.kdg.banditgames.game.domain.Achievement;
import be.kdg.banditgames.game.port.out.LoadAchievementPort;
import be.kdg.banditgames.game.port.out.SaveAchievementPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class AchievementJpaAdapter implements LoadAchievementPort, SaveAchievementPort {

    private final AchievementJpaRepository repository;
    private final AchievementEntityMapper mapper;

    public AchievementJpaAdapter(
            AchievementJpaRepository repository,
            AchievementEntityMapper mapper
    ) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public List<Achievement> findByGameId(UUID gameId) {
        return repository.findByGameId(gameId).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Achievement> findById(UUID id) {
        return repository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public Achievement save(Achievement achievement) {
        AchievementJpaEntity entity = mapper.toEntity(achievement);
        AchievementJpaEntity savedEntity = repository.save(entity);
        return mapper.toDomain(savedEntity);
    }
}
