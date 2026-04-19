package com.example.istream.fragments;

import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import com.example.istream.R;
import com.example.istream.data.AppDatabase;
import com.example.istream.data.PlaylistItem;

public class HomeFragment extends Fragment {
    private WebView webView;
    private EditText urlInput;
    private int currentUserId;
    private AppDatabase db;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        db = AppDatabase.getInstance(getContext());
        SharedPreferences prefs = requireActivity().getSharedPreferences("app", 0);
        currentUserId = prefs.getInt("userId", -1);
        if (currentUserId == -1) {
            Toast.makeText(getContext(), "Please login again", Toast.LENGTH_SHORT).show();
            requireActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new LoginFragment())
                    .commit();
            return view;
        }

        webView = view.findViewById(R.id.youtube_webview);
        setupWebView();

        urlInput = view.findViewById(R.id.youtube_url);
        Button playBtn = view.findViewById(R.id.play_btn);
        Button addBtn = view.findViewById(R.id.add_btn);
        Button playlistBtn = view.findViewById(R.id.playlist_btn);
        Button logoutBtn = view.findViewById(R.id.logout_btn);

        playBtn.setOnClickListener(v -> {
            String url = urlInput.getText().toString().trim();
            String videoId = extractVideoId(url);
            if (videoId == null) {
                Toast.makeText(getContext(), "Invalid YouTube URL", Toast.LENGTH_SHORT).show();
                return;
            }
            // 使用 iframe 嵌入，并启用相关参数
            String embedUrl = "https://www.youtube.com/embed/" + videoId + "?autoplay=1&rel=0&modestbranding=1";
            webView.loadUrl(embedUrl);
        });

        addBtn.setOnClickListener(v -> {
            String url = urlInput.getText().toString().trim();
            if (extractVideoId(url) == null) {
                Toast.makeText(getContext(), "Invalid YouTube URL", Toast.LENGTH_SHORT).show();
                return;
            }
            PlaylistItem item = new PlaylistItem(currentUserId, url);
            db.playlistDao().insert(item);
            Toast.makeText(getContext(), "Added to playlist", Toast.LENGTH_SHORT).show();
        });

        playlistBtn.setOnClickListener(v -> {
            PlaylistFragment pf = new PlaylistFragment();
            requireActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, pf)
                    .addToBackStack(null).commit();
        });

        logoutBtn.setOnClickListener(v -> {
            prefs.edit().remove("userId").apply();
            requireActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new LoginFragment())
                    .commit();
        });

        if (getArguments() != null && getArguments().containsKey("auto_play_url")) {
            String url = getArguments().getString("auto_play_url");
            urlInput.setText(url);
            String videoId = extractVideoId(url);
            if (videoId != null) {
                webView.loadUrl("https://www.youtube.com/embed/" + videoId + "?autoplay=1");
            }
        }

        return view;
    }

    private void setupWebView() {
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        settings.setSupportZoom(true);
        settings.setDefaultTextEncodingName("utf-8");
        settings.setLoadsImagesAutomatically(true);
        settings.setMediaPlaybackRequiresUserGesture(false); // 允许自动播放
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        }
        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                // 如果点击了网页内的链接，也在当前 WebView 中加载
                if (url.startsWith("https://www.youtube.com/") || url.startsWith("https://youtu.be/")) {
                    String videoId = extractVideoId(url);
                    if (videoId != null) {
                        view.loadUrl("https://www.youtube.com/embed/" + videoId + "?autoplay=1");
                    } else {
                        view.loadUrl(url);
                    }
                    return true;
                }
                return false;
            }
        });
    }

    private String extractVideoId(String url) {
        if (url.contains("youtube.com/watch?v=")) {
            String[] parts = url.split("v=");
            if (parts.length > 1) {
                String id = parts[1];
                int ampIndex = id.indexOf('&');
                if (ampIndex != -1) id = id.substring(0, ampIndex);
                return id;
            }
        } else if (url.contains("youtu.be/")) {
            String[] parts = url.split("youtu.be/");
            if (parts.length > 1) {
                String id = parts[1];
                int qIndex = id.indexOf('?');
                if (qIndex != -1) id = id.substring(0, qIndex);
                return id;
            }
        } else if (url.contains("youtube.com/embed/")) {
            String[] parts = url.split("embed/");
            if (parts.length > 1) {
                String id = parts[1];
                int qIndex = id.indexOf('?');
                if (qIndex != -1) id = id.substring(0, qIndex);
                return id;
            }
        }
        return null;
    }
}
