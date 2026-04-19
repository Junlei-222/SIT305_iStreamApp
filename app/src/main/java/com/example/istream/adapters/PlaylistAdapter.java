package com.example.istream.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.istream.R;
import com.example.istream.data.PlaylistItem;
import java.util.List;

public class PlaylistAdapter extends RecyclerView.Adapter<PlaylistAdapter.ViewHolder> {
    private List<PlaylistItem> items;
    private OnItemClickListener listener;
    private OnDeleteClickListener deleteListener;

    public interface OnItemClickListener {
        void onItemClick(String url);
    }
    public interface OnDeleteClickListener {
        void onDelete(PlaylistItem item);
    }

    public PlaylistAdapter(List<PlaylistItem> items, OnItemClickListener listener, OnDeleteClickListener deleteListener) {
        this.items = items;
        this.listener = listener;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_playlist, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PlaylistItem item = items.get(position);
        holder.urlText.setText(item.videoUrl);
        holder.urlText.setOnClickListener(v -> listener.onItemClick(item.videoUrl));
        holder.deleteBtn.setOnClickListener(v -> deleteListener.onDelete(item));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView urlText;
        Button deleteBtn;
        ViewHolder(View itemView) {
            super(itemView);
            urlText = itemView.findViewById(R.id.playlist_url);
            deleteBtn = itemView.findViewById(R.id.delete_btn);
        }
    }
}
