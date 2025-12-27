package be.kdg.banditgames.gamesession.adapter.out.gameInvitation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface GameInvitationJpaRepository extends JpaRepository<GameInvitationEntity, UUID> {
    List<GameInvitationEntity> findByInviteeIdAndStatus(UUID inviteeId, String status);
    List<GameInvitationEntity> findByInviterIdAndStatus(UUID inviterId, String status);

    @Query("SELECT i FROM GameInvitationEntity i WHERE (i.inviterId = :playerId OR i.inviteeId = :playerId) AND i.status = :status")
    List<GameInvitationEntity> findByPlayerIdAndStatus(@Param("playerId") UUID playerId, @Param("status") String status);
}
