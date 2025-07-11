package com.Project.AIProject.Model;

import java.util.List;
import java.util.Map;

public class Summary {
    public List<String > topics;
    public Map<String,Integer> score;
    public String summary;

    public List<String> getTopics() {
        return topics;
    }

    public void setTopics(List<String> topics) {
        this.topics = topics;
    }

    public Map<String, Integer> getScore() {
        return score;
    }

    public void setScore(Map<String, Integer> score) {
        this.score = score;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public Summary(List<String> topics, Map<String, Integer> score, String summary) {
        this.topics = topics;
        this.score = score;
        this.summary = summary;
    }

    public Summary() {
    }
}
