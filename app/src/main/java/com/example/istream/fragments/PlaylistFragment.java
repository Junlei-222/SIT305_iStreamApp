package com.example.istream.fragments;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.istream.R;
import com.example.istream.adapters.PlaylistAdapter;
import com.example.istream.data.AppDatabase;
import com.example.istream.data.PlaylistItem;
import java.util.List;

public class PlaylistFragment extends Fragment {
    private RecyclerView recyclerView;
    private AppDatabase db;
    private int currentUserId;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_playlist, container, false);
        recyclerView = view.findViewById(R.id.playlist_recycler_view);
        db = AppDatabase.getInstance(getContext());
        SharedPreferences prefs = requireActivity().getSharedPreferences("app", 0);
        currentUserId = prefs.getInt("userId", -1);

        loadPlaylist();
        return view;
    }

    private void loadPlaylist() {
        List<PlaylistItem> items = db.playlistDao().getPlaylistForUser(currentUserId);
        PlaylistAdapter adapter = new PlaylistAdapter(items,
                url -> {
                    // 点击视频后回到 HomeFragment 并自动播放
                    HomeFragment home = new HomeFragment();
                    Bundle bundle = new Bundle();
                    bundle.putString("auto_play_url", url);
                    home.setArguments(bundle);
                    requireActivity().getSupportFragmentManager().beginTransaction()
                            .replace(R.id.fragment_container, home)
                            .commit();
                },
                item -> {
                    db.playlistDao().deleteById(item.id);
                    loadPlaylist(); // 刷新列表
                });
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);
    }
}
