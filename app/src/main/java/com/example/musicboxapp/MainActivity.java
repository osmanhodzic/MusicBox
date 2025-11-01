package com.example.musicboxapp;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    private MediaPlayer mediaPlayer;
    private ImageView imageView;
    private TextView songName, leftTime, rightTime;
    private SeekBar seekBar;
    private Button prevButton, playButton, nextButton;

    private Thread thread;

    // Lista pjesama
    private int[] songs = {
            R.raw.sam_smith_diamonds,
            R.raw.adele_hello,
            R.raw.bruno_grenade
    };
    private String[] songTitles = {
            "Diamonds - Sam Smith",
            "Hello - Adele",
            "Grenade - Bruno Mars"
    };

    private int currentSongIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setUpUI();
        loadSong(currentSongIndex);

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && mediaPlayer != null) {
                    mediaPlayer.seekTo(progress);
                }
                updateTimeLabels();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });
    }

    private void setUpUI() {
        imageView = findViewById(R.id.imageView);
        songName = findViewById(R.id.songName);
        leftTime = findViewById(R.id.leftTime);
        rightTime = findViewById(R.id.rightTime);
        seekBar = findViewById(R.id.seekBar);

        prevButton = findViewById(R.id.prevButton);
        playButton = findViewById(R.id.playButton);
        nextButton = findViewById(R.id.nextButton);

        prevButton.setOnClickListener(this);
        playButton.setOnClickListener(this);
        nextButton.setOnClickListener(this);
    }

    private void loadSong(int index) {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.release();
        }

        mediaPlayer = MediaPlayer.create(getApplicationContext(), songs[index]);
        songName.setText(songTitles[index]);
        seekBar.setMax(mediaPlayer.getDuration());
        startMusic();
    }

    private void startMusic() {
        if (mediaPlayer != null && !mediaPlayer.isPlaying()) {
            mediaPlayer.start();
            playButton.setBackgroundResource(android.R.drawable.ic_media_pause);
            updateThread();
        }
    }

    private void pauseMusic() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            playButton.setBackgroundResource(android.R.drawable.ic_media_play);
        }
    }

    private void updateThread() {
        thread = new Thread(() -> {
            try {
                while (mediaPlayer != null && mediaPlayer.isPlaying()) {
                    Thread.sleep(100);
                    runOnUiThread(this::updateTimeLabels);
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        });
        thread.start();
    }

    private void updateTimeLabels() {
        if (mediaPlayer != null) {
            int currentPos = mediaPlayer.getCurrentPosition();
            int duration = mediaPlayer.getDuration();
            seekBar.setProgress(currentPos);

            SimpleDateFormat sdf = new SimpleDateFormat("mm:ss");
            leftTime.setText(sdf.format(new Date(currentPos)));
            rightTime.setText(sdf.format(new Date(duration - currentPos)));
        }
    }

    @Override
    public void onClick(View view) {
        int id = view.getId();

        if (id == R.id.prevButton) {
            currentSongIndex--;
            if (currentSongIndex < 0) currentSongIndex = songs.length - 1;
            loadSong(currentSongIndex);
        } else if (id == R.id.playButton) {
            if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                pauseMusic();
            } else {
                startMusic();
            }
        } else if (id == R.id.nextButton) {
            currentSongIndex++;
            if (currentSongIndex >= songs.length) currentSongIndex = 0;
            loadSong(currentSongIndex);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}
