package be.kdg.banditgames.game.adapter.out.data;

import be.kdg.banditgames.game.domain.GeneratedData;
import be.kdg.banditgames.game.domain.valueObject.GeneratedDataId;
import org.springframework.stereotype.Component;

@Component
public class GeneratedDataEntityMapper {

    public GeneratedData toDomain(GeneratedDataEntity entity) {
        return new GeneratedData(
                new GeneratedDataId(entity.getId()),
                entity.getWins(),
                entity.getDraws(),
                entity.getLosses(),
                entity.getGame(),
                entity.getPath(),
                entity.getPlayer1(),
                entity.getPlayer2()
        );
    }

    public GeneratedDataEntity toEntity(GeneratedData data) {
        return new GeneratedDataEntity(
                data.getId().id(),
                data.getWins(),
                data.getDraws(),
                data.getLosses(),
                data.getGame(),
                data.getPath(),
                data.getPlayer1(),
                data.getPlayer2()
        );
    }
}
