package com.example.androidlabs;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "Lab6_CatImages";
    private static final String CAT_API = "https://cataas.com/cat?json=true";

    private ImageView catImage;
    private ProgressBar progressBar;
    private CatImages catTask;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        catImage = findViewById(R.id.catImage);
        progressBar = findViewById(R.id.progressBar);

        catTask = new CatImages();
        catTask.execute(CAT_API);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Stop the endless loop when the activity is closed
        if (catTask != null) {
            catTask.cancel(true);
        }
    }

    /** Downloads random cat pictures in a loop and shows each one for a few seconds. */
    private class CatImages extends AsyncTask<String, Integer, String> {

        private Bitmap currentCat;       // the current cat picture
        private boolean newCatReady;     // true when onProgressUpdate should swap the image

        @Override
        protected String doInBackground(String... args) {
            while (!isCancelled()) {     // endless loop (stops only when the activity closes)
                try {
                    // 1. Ask the server for a random cat (JSON)
                    JSONObject cat = new JSONObject(readUrl(args[0]));
                    String id = cat.getString("id");
                    String imageUrl = cat.getString("url");
                    if (imageUrl.startsWith("/")) {
                        imageUrl = "https://cataas.com" + imageUrl;
                    }

                    // 2. Use the local file if it exists, otherwise download and save it
                    File file = new File(getFilesDir(), id + ".png");
                    if (file.exists()) {
                        Log.i(TAG, "Found local image: " + file.getName());
                        currentCat = BitmapFactory.decodeFile(file.getAbsolutePath());
                    } else {
                        Log.i(TAG, "Downloading image: " + imageUrl);
                        currentCat = downloadBitmap(imageUrl);
                        if (currentCat != null) {
                            try (FileOutputStream out = new FileOutputStream(file)) {
                                currentCat.compress(Bitmap.CompressFormat.PNG, 100, out);
                            }
                        }
                    }
                    newCatReady = currentCat != null;
                } catch (Exception e) {
                    Log.e(TAG, "Could not load cat picture", e);
                }

                // 3. Let the user enjoy the picture while the progress bar fills up
                for (int i = 0; i < 100 && !isCancelled(); i++) {
                    try {
                        publishProgress(i);
                        Thread.sleep(30);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
            return "Done";
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            // Runs on the UI thread, so it is safe to update the views here
            progressBar.setProgress(values[0]);
            if (newCatReady) {
                catImage.setImageBitmap(currentCat);
                newCatReady = false;
            }
        }

        private String readUrl(String address) throws Exception {
            HttpURLConnection conn = (HttpURLConnection) new URL(address).openConnection();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), "UTF-8"))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line).append('\n');
                }
                return sb.toString();
            } finally {
                conn.disconnect();
            }
        }

        private Bitmap downloadBitmap(String address) throws Exception {
            HttpURLConnection conn = (HttpURLConnection) new URL(address).openConnection();
            try (InputStream in = conn.getInputStream()) {
                return BitmapFactory.decodeStream(in);
            } finally {
                conn.disconnect();
            }
        }
    }
}
