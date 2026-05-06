package iplpackage;

public class Match {
    public int id;
    public int season;
    public String team1;
    public String team2;
    public String winner;

    public Match(int id, int season, String team1, String team2, String winner) {
        this.id = id;
        this.season = season;
        this.team1 = team1;
        this.team2 = team2;
        this.winner = winner;
    }
}