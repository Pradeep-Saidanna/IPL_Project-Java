package iplpackage;

import java.io.*;
import java.util.*;

public class Main {

    //Method to load Match data (useful for project)
    public static List<Match> loadMatches() {
        List<Match> matches = new ArrayList<>();

        try {
            BufferedReader br = new BufferedReader(new FileReader("data/matches.csv"));
            br.readLine();
            String line;
            while((line = br.readLine()) != null) {
                String [] data = line.split(",");
                Match m = new Match(
                        Integer.parseInt(data[0]),
                        Integer.parseInt(data[1]),
                        data[4],
                        data[5],
                        data[10]
                );
                matches.add(m);
            }
            br.close();
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return matches;
    }

    //Method to load Delivery data (useful for project)
    public static List<Delivery> loadDeliveries() {
        List<Delivery> deliveries = new ArrayList<>();
        try {
            BufferedReader br = new BufferedReader(new FileReader("data/deliveries.csv"));
            br.readLine();
            String line;
            while((line = br.readLine()) != null) {
                String[] data = line.split(",");
                Delivery d = new Delivery(
                        Integer.parseInt(data[0]),
                        data[3],
                        data[4],
                        Integer.parseInt(data[16]),
                        Integer.parseInt(data[17]),
                        data[8],
                        Integer.parseInt(data[12]),
                        Integer.parseInt(data[13])
                );
                deliveries.add(d);
            }
            br.close();
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return deliveries;
    }

    public static void main(String[] args) {
        List<Match> matches = loadMatches();
        List<Delivery> deliveries = loadDeliveries();

        System.out.println("Matches loaded : " + matches.size());
        System.out.println("Deliveries loaded : " + deliveries.size());

        //Matches played per year;
        Map<Integer, Integer> mp1 = getMatchesPlayed(matches);
        System.out.println("\n\tMatches Played per year\t");
        for(int year : mp1.keySet()) {
            System.out.println(year + " -> " + mp1.get(year));
        }

        //Matches won by all teams over all the years
        Map<String, Integer> mp2 = getMatchesWon(matches);
        System.out.println("\n\tMatches Won by Each team\t");
        for(String team : mp2.keySet()) {
            System.out.println(team + " -> " + mp2.get(team));
        }

        //Extra runs conceded by each team in 2016
        Map<String, Integer> mp3 = getExtraRun(matches, deliveries);
        System.out.println("\n\tExtra runs conceded by each team in 2016\t");
        for(String team : mp3.keySet()) {
            System.out.println(team + " -> " + mp3.get(team));
        }

        //Top economic bowlers of year 2015
        List<Map.Entry<String, Double>> economic = getBowlersEconomy(matches, deliveries);
        System.out.println("\n\tTop economic bowlers of year 2016\t");
        for(Map.Entry<String, Double> e : economic) {
            System.out.println(e.getKey() + " -> " + e.getValue());
        }

        //Scenario - Total runs scored by winning teams per year
        Map<Integer, Map<String, Integer>> map = getWinningTeamScore(matches, deliveries);
        System.out.println("\n\tTotal runs scored by winning team in year");
        for(int year : map.keySet()) {
            for(String team : map.get(year).keySet()) {
                System.out.println(year + " -> winning scores : " + team + " -> " + map.get(year).get(team));
            }
        }
    }

    public static Map<Integer, Integer> getMatchesPlayed(List<Match> matches) {
        HashMap<Integer, Integer> map = new HashMap<>();
        for(Match m : matches) {
            map.put(m.season, map.getOrDefault(m.season, 0)+1);
        }
        return map;
    }

    public static Map<String, Integer> getMatchesWon(List<Match> matches) {
        HashMap<String, Integer> map = new HashMap<>();
        for(Match m : matches) {
            if(m.winner != null && !m.winner.isEmpty() && !m.winner.equals("NA")) {
                map.put(m.winner, map.getOrDefault(m.winner, 0) + 1);
            }
        }
        return map;
    }

    public static Map<String, Integer> getExtraRun(List<Match> matches, List<Delivery> deliveries) {
        Map<String, Integer> map = new HashMap<>();
        Set<Integer> set = new HashSet<>();
        for(Match m : matches) {
            if(m.season == 2016) {
                set.add(m.id);
            }
        }
        for(Delivery d : deliveries) {
            if(set.contains(d.matchId)) {
                map.put(d.bowlingTeam, map.getOrDefault(d.bowlingTeam, 0) + d.extraRuns);
            }
        }
        return map;
    }

    public static List<Map.Entry<String, Double>> getBowlersEconomy(List<Match> matches, List<Delivery> deliveries){
        Set<Integer> set = new HashSet<>();
        for(Match m : matches) {
            if(m.season == 2015) {
                set.add(m.id);
            }
        }
        Map<String, int[]> map1 = new HashMap<>();
        for(Delivery d : deliveries) {
            if(set.contains(d.matchId)) {
                if(d.bowler == null || d.bowler.isEmpty()) {
                    continue;
                }
                String bowler = d.bowler;
                map1.putIfAbsent(bowler, new int[2]);
                map1.get(bowler)[0] += (d.totalRuns - (d.byeRuns + d.legByeRuns));
                map1.get(bowler)[1] += 1;
            }
        }
        List<Map.Entry<String, Double>> list = new ArrayList<>();
        for(String bowler : map1.keySet()) {
            int runs = map1.get(bowler)[0];
            int balls = map1.get(bowler)[1];

            if(balls > 0) {
                double eco = (runs * 6.0) / balls;
                list.add(new AbstractMap.SimpleEntry<>(bowler, eco));
            }
        }
        list.sort(Comparator.comparingDouble(Map.Entry::getValue));
        return list;
    }

    public static Map<Integer,Map<String, Integer>> getWinningTeamScore(List<Match> matches, List<Delivery> deliveries) {
        Map<Integer, Match> match = new HashMap<>();
        for(Match m : matches) {
            match.put(m.id, m);
        }
        Map<Integer, Map<String, Integer>> winTeamScore = new HashMap<>();
        for(Delivery d : deliveries) {
            Match mat = match.get(d.matchId);
            if(mat == null) {
                continue;
            }
            String winner = mat.winner;
            if(winner == null || winner.equals("NA") || winner.isEmpty()) {
                continue;
            }
            String battingTeam = d.battingTeam;
            if(!winner.equals(battingTeam)) {
                continue;
            }
            int year = mat.season;
            int runs = d.totalRuns;
            winTeamScore.putIfAbsent(year, new HashMap<>());
            Map<String, Integer> team = winTeamScore.get(year);
            team.put(winner, team.getOrDefault(winner, 0) + runs);
        }
        return winTeamScore;
    }
}
