package com.example.postcreatorviewer;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Model for a post from JSONPlaceholder API.
 */
public class Post {
    private int id;
    private int userId;
    private String title;
    private String body;

    public Post(int id, int userId, String title, String body) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.body = body;
    }

    public static Post fromJson(JSONObject json) throws JSONException {
        return new Post(
                json.getInt("id"),
                json.getInt("userId"),
                json.getString("title"),
                json.getString("body")
        );
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public String getTitle() { return title; }
    public String getBody() { return body; }
}
