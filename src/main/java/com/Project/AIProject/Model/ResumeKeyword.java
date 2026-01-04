package com.Project.AIProject.Model;

import java.util.List;

public class ResumeKeyword {
    public List<String> technical;
    public List<String> behavioural;

    public List<String> getTechnical() {
        return technical;
    }

    public void setTechnical(List<String> technical) {
        this.technical = technical;
    }

    public List<String> getBehavioural() {
        return behavioural;
    }

    public void setBehavioural(List<String> behavioural) {
        this.behavioural = behavioural;
    }

    public ResumeKeyword(List<String> technical, List<String> behavioural) {
        this.technical = technical;
        this.behavioural = behavioural;
    }

    public ResumeKeyword() {
    }
}
