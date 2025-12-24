package be.kdg.banditgames.messaging;// GameCompletionMessage.java

public record DataGeneratedMessage(
        int wins,
        int draws,
        int losses,
        String game,
        String path,
        String player1,
        String player2
) {}
