package com.jecelyin.common.github;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Issue implements Serializable {

    private static final long serialVersionUID = 6358575015023539051L;

    private int id;
    private int number;

    private String body;
    private List<String> labels;
    private String title;

    public String getBody() {
        return body;
    }

    public Issue setBody(String body) {
        this.body = body;
        return this;
    }

    public String getTitle() {
        return title;
    }

    public Issue setTitle(String title) {
        this.title = title;
        return this;
    }

    public int getId() {
        return id;
    }

    public Issue setId(int id) {
        this.id = id;
        return this;
    }

    public int getNumber() {
        return number;
    }

    public Issue setNumber(int number) {
        this.number = number;
        return this;
    }

    public List<String> getLabels() {
        return labels;
    }

    public Issue setLabels(List<String> labels) {
        this.labels = labels != null ? new ArrayList<String>(labels) : null;
        return this;
    }

    public Issue setLabel(String label) {
        if (this.labels == null)
            this.labels = new ArrayList<>();
        labels.add(label);
        return this;
    }
}
