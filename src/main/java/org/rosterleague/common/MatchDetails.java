package org.rosterleague.common;

import java.io.Serializable;

public class MatchDetails implements Serializable{
    private final String homeTeamName;
    private final String awayTeamName;
    private final int homePoints;
    private final int awayPoints;
    private final int homeScore;
    private final int awayScore;

    public MatchDetails(String homeTeamName, String awayTeamName, int homePoints, int awayPoints, int homeScore, int awayScore) {
        this.homeTeamName = homeTeamName;
        this.awayTeamName = awayTeamName;
        this.homePoints = homePoints;
        this.awayPoints = awayPoints;
        this.homeScore = homeScore;
        this.awayScore = awayScore;
    }

    public String getHomeTeamName() {
        return homeTeamName;
    }

    public String getAwayTeamName() {
        return awayTeamName;
    }

    public int getHomePoints() {
        return homePoints;
    }

    public int getAwayPoints() {
        return awayPoints;
    }

    public int getHomeScore() {
        return homeScore;
    }

    public int getAwayScore() {
        return awayScore;
    }

    @Override
    public String toString() {
        return homeTeamName + ":" + homePoints + " - " + awayTeamName + ":" + awayPoints
                + " - match:" + homeScore + "-" + awayScore;
    }
}
