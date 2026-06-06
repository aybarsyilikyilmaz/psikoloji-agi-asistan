package com.psikolojiagi.asistan;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ExploreAdapter extends RecyclerView.Adapter<ExploreAdapter.BlogViewHolder> {

    private final List<BlogItem> blogItems;

    public ExploreAdapter(List<BlogItem> blogItems) {
        this.blogItems = blogItems;
    }

    @NonNull
    @Override
    public BlogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_blog_card, parent, false);
        return new BlogViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BlogViewHolder holder, int position) {
        BlogItem item = blogItems.get(position);
        holder.tvCategory.setText(item.category);
        holder.tvTitle.setText(item.title);
        holder.tvDescription.setText(item.description);
        holder.tvAuthor.setText(item.author);
        holder.tvReadTime.setText(item.readTime);
    }

    @Override
    public int getItemCount() {
        return blogItems != null ? blogItems.size() : 0;
    }

    // ---------- ViewHolder ----------

    static class BlogViewHolder extends RecyclerView.ViewHolder {

        final TextView tvCategory;
        final TextView tvTitle;
        final TextView tvDescription;
        final TextView tvAuthor;
        final TextView tvReadTime;

        BlogViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvAuthor = itemView.findViewById(R.id.tvAuthor);
            tvReadTime = itemView.findViewById(R.id.tvReadTime);
        }
    }

    // ---------- Data Model ----------

    public static class BlogItem {

        public final String category;
        public final String title;
        public final String description;
        public final String author;
        public final String readTime;

        public BlogItem(String category, String title, String description,
                        String author, String readTime) {
            this.category = category;
            this.title = title;
            this.description = description;
            this.author = author;
            this.readTime = readTime;
        }
    }
}
