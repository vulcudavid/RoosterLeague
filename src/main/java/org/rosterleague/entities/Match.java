package org.rosterleague.entities;

import java.io.Serial;
import java.io.Serializable;
import java.util.Collection;

import jakarta.persistence.*;

@Entity
@Table(name = "PERSISTENCE_ROSTER_MATCH")

public class Match implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @ManyToOne
    private League league;

    @ManyToOne
    private Team homeTeam;

    @ManyToOne
    private Team awayTeam;

    private int homeScore;
    private int awayScore;
    private int homePoints;
    private int awayPoints;

    public Match(){}

    public Match(League league, Team homeTeam, Team awayTeam, int homePoints, int homeScore, int awayPoints, int awayScore){
        this.homePoints=homePoints;
        this.homeScore=homeScore;
        this.awayScore=awayScore;
        this.awayPoints=awayPoints;
        this.league=league;
        this.homeTeam=homeTeam;
        this.awayTeam=awayTeam;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setLeague(League league) {
        this.league = league;
    }

    public void setHomeTeam(Team homeTeam) {
        this.homeTeam = homeTeam;
    }

    public void setAwayTeam(Team awayTeam) {
        this.awayTeam = awayTeam;
    }

    public void setHomeScore(int homeScore) {
        this.homeScore = homeScore;
    }

    public void setAwayScore(int awayScore) {
        this.awayScore = awayScore;
    }

    public void setHomePoints(int homePoints) {
        this.homePoints = homePoints;
    }

    public void setAwayPoints(int awayPoints) {
        this.awayPoints = awayPoints;
    }

    public Long getId() {
        return id;
    }

    public int getAwayPoints() {
        return awayPoints;
    }

    public int getHomePoints() {
        return homePoints;
    }

    public int getAwayScore() {
        return awayScore;
    }

    public int getHomeScore() {
        return homeScore;
    }

    public Team getAwayTeam() {
        return awayTeam;
    }

    public Team getHomeTeam() {
        return homeTeam;
    }

    public League getLeague() {
        return league;
    }
}
