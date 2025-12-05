package be.kdg.banditgames.player.adapter.in.response;

public record FriendRequestResponse(String friendshipId, String requesterId, String requesterName, String sentAt) {}
