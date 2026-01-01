package model;

import java.util.*;

public class ThreadPost {
    private int id;
    private String title;
    private List<String> posts = new ArrayList<>();

    public ThreadPost(int id, String title) {
        this.id = id;
        this.title = title;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public List<String> getPosts() { return posts; }

    public void addPost(String content) {
        posts.add(content);
    }
}
