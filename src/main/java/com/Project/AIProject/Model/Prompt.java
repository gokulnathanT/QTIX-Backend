package com.Project.AIProject.Model;


import java.util.List;
import java.util.Map;

public class Prompt {
    private String input;
    private List<Map<String,Object>> history;
    private String base ;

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
}
