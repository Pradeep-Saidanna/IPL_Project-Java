package iplpackage;

public class Delivery {
    int matchId;
    String battingTeam;
    String bowlingTeam;
    int extraRuns;
    int totalRuns;
    String bowler;
    int byeRuns;
    int legByeRuns;

    public Delivery(int matchId, String battingTeam, String bowlingTeam, int extraRuns, int totalRuns, String bowler, int byeRuns, int legByeRuns) {
        this.matchId = matchId;
        this.battingTeam = battingTeam;
        this.bowlingTeam = bowlingTeam;
        this.extraRuns = extraRuns;
        this.totalRuns = totalRuns;
        this.bowler = bowler;
        this.byeRuns = byeRuns;
        this.legByeRuns = legByeRuns;
    }
}