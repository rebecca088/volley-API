package com.example.postcreatorviewer;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;

/**
 * Screen B: View All Posts – GET request, ListView with title (bold), 2-line body preview, #id User userId.
 * On item click: dialog with full post details.
 */
public class ViewPostsActivity extends AppCompatActivity {

    private static final String API_URL = "https://jsonplaceholder.typicode.com/posts";

    private ListView listPosts;
    private ProgressBar progressBar;
    private PostListAdapter adapter;
    private RequestQueue requestQueue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_posts);

        listPosts = findViewById(R.id.listPosts);
        progressBar = findViewById(R.id.progressBar);
        adapter = new PostListAdapter(this);
        listPosts.setAdapter(adapter);
        requestQueue = Volley.newRequestQueue(this);

        listPosts.setOnItemClickListener((parent, view, position, id) -> {
            Post post = (Post) adapter.getItem(position);
            showPostDetailDialog(post);
        });

        loadPosts();
    }

    private void loadPosts() {
        progressBar.setVisibility(View.VISIBLE);
        listPosts.setVisibility(View.VISIBLE);

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, API_URL, null,
                response -> {
                    progressBar.setVisibility(View.GONE);
                    try {
                        List<Post> posts = parsePosts(response);
                        adapter.setPosts(posts);
                    } catch (JSONException e) {
                        Toast.makeText(this, getString(R.string.error) + ": " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, getString(R.string.error) + ": " + (error.getMessage() != null ? error.getMessage() : "Failed to load posts"), Toast.LENGTH_LONG).show();
                }
        );

        requestQueue.add(request);
    }

    private List<Post> parsePosts(JSONArray array) throws JSONException {
        List<Post> posts = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            posts.add(Post.fromJson(array.getJSONObject(i)));
        }
        return posts;
    }

    private void showPostDetailDialog(Post post) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_post_detail, null);
        TextView dialogTitle = dialogView.findViewById(R.id.dialogTitle);
        TextView dialogIds = dialogView.findViewById(R.id.dialogIds);
        TextView dialogBody = dialogView.findViewById(R.id.dialogBody);
        Button btnClose = dialogView.findViewById(R.id.btnCloseDialog);

        dialogTitle.setText(post.getTitle());
        dialogIds.setText("#" + post.getId() + " User " + post.getUserId());
        dialogBody.setText(post.getBody());

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        btnClose.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }
}
