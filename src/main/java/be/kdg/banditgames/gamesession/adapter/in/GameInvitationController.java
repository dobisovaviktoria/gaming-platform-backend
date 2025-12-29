package be.kdg.banditgames.gamesession.adapter.in;

import be.kdg.banditgames.gamesession.adapter.in.request.RespondInvitationRequest;
import be.kdg.banditgames.gamesession.adapter.in.request.SendInvitationRequest;
import be.kdg.banditgames.gamesession.adapter.in.response.CreateSessionResponse;
import be.kdg.banditgames.gamesession.adapter.in.response.InvitationResponse;
import be.kdg.banditgames.gamesession.adapter.in.response.InvitationStatusResponse;
import be.kdg.banditgames.gamesession.domain.GameInvitation;
import be.kdg.banditgames.gamesession.domain.GameSession;
import be.kdg.banditgames.gamesession.domain.valueobject.InvitationId;
import be.kdg.banditgames.gamesession.port.in.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/invitations")
public class GameInvitationController {

    private final SendInvitationUseCase sendInvitationUseCase;
    private final RespondToInvitationUseCase respondToInvitationUseCase;
    private final GetPendingInvitationsUseCase getPendingInvitationsUseCase;
    private final GetInvitationStatusUseCase getInvitationStatusUseCase;

    public GameInvitationController(SendInvitationUseCase sendInvitationUseCase, 
                                    RespondToInvitationUseCase respondToInvitationUseCase,
                                    be.kdg.banditgames.gamesession.port.in.GetPendingInvitationsUseCase getPendingInvitationsUseCase,
                                    GetInvitationStatusUseCase getInvitationStatusUseCase) {
        this.sendInvitationUseCase = sendInvitationUseCase;
        this.respondToInvitationUseCase = respondToInvitationUseCase;
        this.getPendingInvitationsUseCase = getPendingInvitationsUseCase;
        this.getInvitationStatusUseCase = getInvitationStatusUseCase;
    }

    @PostMapping("/{inviterId}")
    public ResponseEntity<InvitationResponse> sendInvitation(@PathVariable UUID inviterId, @RequestBody SendInvitationRequest request) {
        GameInvitation invitation = sendInvitationUseCase.sendInvitation(new SendInvitationCommand(inviterId, request.inviteeId(), request.gameId(), request.url()));
        return ResponseEntity.ok(new InvitationResponse(
                invitation.id().value(),
                invitation.inviterId(),
                invitation.inviteeId(),
                invitation.gameId(),
                invitation.url(),
                invitation.status().name()
        ));
    }

    @GetMapping("/pending/{inviteeId}")
    public ResponseEntity<java.util.List<InvitationResponse>> getPendingInvitations(@PathVariable UUID inviteeId) {
        java.util.List<GameInvitation> invitations = getPendingInvitationsUseCase.getPendingInvitations(inviteeId);
        return ResponseEntity.ok(invitations.stream()
                .map(inv -> new InvitationResponse(
                        inv.id().value(),
                        inv.inviterId(),
                        inv.inviteeId(),
                        inv.gameId(),
                        inv.url(),
                        inv.status().name()
                ))
                .toList());
    }

    @GetMapping("/{invitationId}/status")
    public ResponseEntity<InvitationStatusResponse> getInvitationStatus(@PathVariable UUID invitationId) {
        var result = getInvitationStatusUseCase.getInvitationStatus(new InvitationId(invitationId));
        return ResponseEntity.ok(new InvitationStatusResponse(
                result.invitation().id().value(),
                result.invitation().status().name(),
                result.session().map(s -> s.id().value()).orElse(null)
        ));
    }

    @PostMapping("/{invitationId}/respond/{responderId}")
    public ResponseEntity<?> respondToInvitation(@PathVariable UUID invitationId, @PathVariable UUID responderId, @RequestBody RespondInvitationRequest request) {
        GameSession session = respondToInvitationUseCase.respondToInvitation(new RespondToInvitationCommand(
                new InvitationId(invitationId),
                responderId,
                request.accept()
        ));

        if (session != null) {
            return ResponseEntity.ok(new CreateSessionResponse(
                    session.id().value(),
                    session.gameId(),
                    session.playerIds()
            ));
        } else {
            return ResponseEntity.ok().build();
        }
    }
}
