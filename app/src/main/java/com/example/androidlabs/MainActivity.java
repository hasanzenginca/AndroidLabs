package com.example.androidlabs;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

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

        // Keep the views clear of the status and navigation bars (edge-to-edge on Android 15+)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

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

        // Shared between the background thread and the UI thread, so marked volatile
        private volatile Bitmap currentCat;    // the current cat picture
        private volatile boolean newCatReady;  // true when onProgressUpdate should swap the image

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
                    Bitmap picture = null;
                    if (file.exists()) {
                        Log.i(TAG, "Found local image: " + file.getName());
                        picture = BitmapFactory.decodeFile(file.getAbsolutePath());
                        if (picture == null) {
                            // The saved file is broken (e.g. app closed while saving): download again
                            Log.w(TAG, "Local image is unreadable, deleting: " + file.getName());
                            file.delete();
                        }
                    }
                    if (picture == null) {
                        Log.i(TAG, "Downloading image: " + imageUrl);
                        picture = downloadBitmap(imageUrl);
                        if (picture != null) {
                            try (FileOutputStream out = new FileOutputStream(file)) {
                                picture.compress(Bitmap.CompressFormat.PNG, 100, out);
                            }
                        }
                    }
                    if (picture != null) {
                        currentCat = picture;
                        newCatReady = true;
                    }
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
