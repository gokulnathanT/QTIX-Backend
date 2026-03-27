package com.Project.AIProject.Model;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Prompt {
    private String input;
    private List<Map<String,Object>> history;
    private String base ;
    private static List<String> previousKeywords;

    private Map<String,Double> aggregateNlpScores=new HashMap<>();
    private int responseCount=0;

    public Prompt(String input,List<Map<String,Object>> history){
        this.input=input;
        this.history=history;
    }
    public Prompt() {
    }

    public String getInput() {
        return input;
    }

    public void setInput(String input) {
        this.input = input;
    }

    public String getBase() {
        return base;
    }

    public void setBase(String base) {
        this.base = base;
    }

    public List<Map<String,Object>> getHistory() {
        return history;
    }

    public void setHistory(List<Map<String,Object>> history) {
        this.history = history;
    }

    public List<String> getPreviousKeywords() {
        return previousKeywords;
    }

    public void setPreviousKeywords(List<String> previousKeywords) {
        Prompt.previousKeywords = previousKeywords;
    }


    public void addNlpScores(Map<String, Double> turnScores) {
        if (turnScores != null && !turnScores.isEmpty()) {
            turnScores.forEach((key, value) ->
                    aggregateNlpScores.merge(key, value, Double::sum)
            );
            responseCount++;
        }
    }

    public Map<String, Double> getAverageNlpScores() {
        Map<String, Double> averages = new HashMap<>();
        if (responseCount == 0) return averages;

        aggregateNlpScores.forEach((key, total) -> {
            // Round to 2 decimal places for cleaner frontend display
            double avg = Math.round((total / responseCount) * 100.0) / 100.0;
            averages.put(key, avg);
        });
        return averages;
    }
}
