package com.example.postcreatorviewer;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import androidx.cardview.widget.CardView;

import com.google.android.material.textfield.TextInputEditText;

/**
 * Screen A: Add Post – POST request, then show response in a card.
 */
public class MainActivity extends AppCompatActivity {

    private static final String API_URL = "https://jsonplaceholder.typicode.com/posts";

    private TextInputEditText editTitle, editBody, editUserId;
    private Button btnSubmitPost, btnViewAllPosts;
    private CardView responseCard;
    private TextView responseTitle, responseBody, responseIds, textError;
    private RequestQueue requestQueue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        requestQueue = Volley.newRequestQueue(this);

        editTitle = findViewById(R.id.editTitle);
        editBody = findViewById(R.id.editBody);
        editUserId = findViewById(R.id.editUserId);
        btnSubmitPost = findViewById(R.id.btnSubmitPost);
        btnViewAllPosts = findViewById(R.id.btnViewAllPosts);
        responseCard = findViewById(R.id.responseCard);
        responseTitle = findViewById(R.id.responseTitle);
        responseBody = findViewById(R.id.responseBody);
        responseIds = findViewById(R.id.responseIds);
        textError = findViewById(R.id.textError);

        btnSubmitPost.setOnClickListener(v -> submitPost());
        btnViewAllPosts.setOnClickListener(v -> {
            startActivity(new Intent(this, ViewPostsActivity.class));
        });
    }

    private void submitPost() {
        String title = editTitle.getText() != null ? editTitle.getText().toString().trim() : "";
        String body = editBody.getText() != null ? editBody.getText().toString().trim() : "";
        String userIdStr = editUserId.getText() != null ? editUserId.getText().toString().trim() : "";

        textError.setVisibility(View.GONE);
        responseCard.setVisibility(View.GONE);

        if (title.isEmpty() || body.isEmpty() || userIdStr.isEmpty()) {
            textError.setText("Please fill Title, Body and User ID.");
            textError.setVisibility(View.VISIBLE);
            return;
        }

        int userId;
        try {
            userId = Integer.parseInt(userIdStr);
        } catch (NumberFormatException e) {
            textError.setText("User ID must be a number.");
            textError.setVisibility(View.VISIBLE);
            return;
        }

        JSONObject bodyJson = new JSONObject();
        try {
            bodyJson.put("title", title);
            bodyJson.put("body", body);
            bodyJson.put("userId", userId);
        } catch (JSONException e) {
            textError.setText("Error building request.");
            textError.setVisibility(View.VISIBLE);
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, API_URL, bodyJson,
                response -> {
                    try {
                        int id = response.getInt("id");
                        String resTitle = response.optString("title", "");
                        String resBody = response.optString("body", "");
                        int resUserId = response.optInt("userId", 0);
                        responseTitle.setText(getString(R.string.success) + "\n" + resTitle);
                        responseBody.setText(resBody);
                        responseIds.setText("#" + id + " User " + resUserId);
                        responseCard.setVisibility(View.VISIBLE);
                        textError.setVisibility(View.GONE);
                    } catch (JSONException e) {
                        textError.setText("Error reading response.");
                        textError.setVisibility(View.VISIBLE);
                    }
                },
                error -> {
                    textError.setText(getString(R.string.error) + ": " + (error.getMessage() != null ? error.getMessage() : "Request failed"));
                    textError.setVisibility(View.VISIBLE);
                    responseCard.setVisibility(View.GONE);
                }
        );

        requestQueue.add(request);
    }
}
