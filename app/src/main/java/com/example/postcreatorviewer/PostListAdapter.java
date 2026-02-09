package com.example.postcreatorviewer;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for ListView of posts: bold title, 2-line body preview, #id User userId.
 */
public class PostListAdapter extends BaseAdapter {
    private final Context context;
    private final List<Post> posts = new ArrayList<>();

    public PostListAdapter(Context context) {
        this.context = context;
    }

    public void setPosts(List<Post> posts) {
        this.posts.clear();
        if (posts != null) {
            this.posts.addAll(posts);
        }
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return posts.size();
    }

    @Override
    public Object getItem(int position) {
        return posts.get(position);
    }

    @Override
    public long getItemId(int position) {
        return posts.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_post, parent, false);
        }
        Post post = posts.get(position);
        ((TextView) convertView.findViewById(R.id.itemTitle)).setText(post.getTitle());
        ((TextView) convertView.findViewById(R.id.itemBodyPreview)).setText(post.getBody());
        ((TextView) convertView.findViewById(R.id.itemIds)).setText("#" + post.getId() + " User " + post.getUserId());
        return convertView;
    }
}
