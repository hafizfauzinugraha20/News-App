package id.hafizzz.newsapp.ui;

import android.app.ActivityOptions;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.squareup.picasso.Picasso;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import id.hafizzz.newsapp.R;
import id.hafizzz.newsapp.adapter.NewsAdapter;
import id.hafizzz.newsapp.model.DataNews;
import id.hafizzz.newsapp.model.NewsResponse;
import id.hafizzz.newsapp.util.Constans;

public class MainActivity extends AppCompatActivity {
    RecyclerView recData;
    NewsAdapter posterAdapter;
    ArrayList<DataNews> newsList;
    ArrayList<DataNews> allNewsList;

    ImageView imgCover;
    CardView heroCard;
    TextView txtHeroTitle;
    ImageView imgHeroAuthor;
    TextView txtHeroAuthorName;
    TextView txtHeroDate;

    // --- DEKLARASI FILTER DIUBAH ---
    TextView txtFilterAll, txtFilterBasketball, txtFilterVolleyball, txtFilterSoccer, txtFilterFootball, txtFilterMMA;
    List<TextView> filterTextViews;
    // -------------------------------


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        allNewsList = new ArrayList<>();

        imgCover = findViewById(R.id.img_cover);
        heroCard = findViewById(R.id.heroCard);
        txtHeroTitle = findViewById(R.id.txtHeroTitle);
        imgHeroAuthor = findViewById(R.id.imgHeroAuthor);
        txtHeroAuthorName = findViewById(R.id.txtHeroAuthorName);
        txtHeroDate = findViewById(R.id.txtHeroDate);

        // --- findViewById DIUBAH ---
        txtFilterAll = findViewById(R.id.filterAll);
        txtFilterBasketball = findViewById(R.id.filterBasketball);
        txtFilterVolleyball = findViewById(R.id.filterVolleyball);
        txtFilterSoccer = findViewById(R.id.filterSoccer);
        txtFilterFootball = findViewById(R.id.filterFootball);
        txtFilterMMA = findViewById(R.id.filterMMA);
        // ---------------------------

        // --- Daftar filter DIUBAH ---
        filterTextViews = Arrays.asList(txtFilterAll, txtFilterBasketball, txtFilterVolleyball,
                txtFilterSoccer, txtFilterFootball, txtFilterMMA);
        // ---------------------------

        recData = findViewById(R.id.rec_data);
        recData.setHasFixedSize(true);
        // --- INI HARUS HORIZONTAL SESUAI DESAIN ---
        recData.setLayoutManager(new LinearLayoutManager(MainActivity.this, LinearLayoutManager.HORIZONTAL, false));
        // ------------------------------------------

        newsList = new ArrayList<>();
        posterAdapter = new NewsAdapter(MainActivity.this, newsList);
        recData.setAdapter(posterAdapter);

        getDataNews();
        setupFilterListeners();
    }

    public String loadJSONFromAsset() {
        String json = null;
        try {
            InputStream is = getAssets().open("image/news.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            json = new String(buffer, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            ex.printStackTrace();
            return null;
        }
        return json;
    }

    public void getDataNews() {
        try {
            Gson gson = new Gson();
            NewsResponse newsResponse = gson.fromJson(loadJSONFromAsset(), NewsResponse.class);

            if (newsResponse != null && newsResponse.dataNews != null && !newsResponse.dataNews.isEmpty()) {
                allNewsList.clear();
                allNewsList.addAll(newsResponse.dataNews);

                // Asumsi item pertama (Hero) selalu ada
                DataNews coverNews = allNewsList.remove(0);

                Picasso.get().load(coverNews.image).into(imgCover);
                txtHeroTitle.setText(coverNews.title);
                // Kita gunakan 'date' sebagai sub-judul di Hero
                txtHeroDate.setText(coverNews.date);

                // Sembunyikan author di Hero agar sesuai gambar
                // txtHeroAuthorName.setText(coverNews.authorName);
                // Picasso.get().load(coverNews.authorImage).placeholder(R.mipmap.ic_launcher_round).into(imgHeroAuthor);

                heroCard.setOnClickListener(v -> {
                    Intent intent = new Intent(MainActivity.this, NewsActivity.class);
                    intent.putExtra(Constans.EXTRA_NEWS, coverNews);

                    ActivityOptions options = ActivityOptions.makeSceneTransitionAnimation(
                            MainActivity.this,
                            imgCover,
                            ViewCompat.getTransitionName(imgCover));

                    startActivity(intent, options.toBundle());
                });

                filterNewsList("All");
                setActiveFilter(txtFilterAll);

            } else {
                Toast.makeText(MainActivity.this, "Gagal memuat data berita.", Toast.LENGTH_LONG).show();
            }

        } catch (Exception e) {
            Toast.makeText(MainActivity.this, "Error parsing JSON", Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    // --- LISTENER FILTER DIUBAH TOTAL ---
    private void setupFilterListeners() {
        txtFilterAll.setOnClickListener(v -> {
            filterNewsList("All");
            setActiveFilter(txtFilterAll);
        });

        txtFilterBasketball.setOnClickListener(v -> {
            filterNewsList("Basketball");
            setActiveFilter(txtFilterBasketball);
        });

        txtFilterVolleyball.setOnClickListener(v -> {
            filterNewsList("Volleyball");
            setActiveFilter(txtFilterVolleyball);
        });

        txtFilterSoccer.setOnClickListener(v -> {
            filterNewsList("Soccer");
            setActiveFilter(txtFilterSoccer);
        });

        txtFilterFootball.setOnClickListener(v -> {
            filterNewsList("Football");
            setActiveFilter(txtFilterFootball);
        });

        txtFilterMMA.setOnClickListener(v -> {
            filterNewsList("MMA");
            setActiveFilter(txtFilterMMA);
        });
    }
    // ------------------------------------

    private void filterNewsList(String category) {
        ArrayList<DataNews> filteredList = new ArrayList<>();

        if (category.equals("All")) {
            filteredList.addAll(allNewsList);
        } else {
            for (DataNews news : allNewsList) {
                if (news.category != null && news.category.equalsIgnoreCase(category)) {
                    filteredList.add(news);
                }
            }
        }
        posterAdapter.updateData(filteredList);
    }

    private void setActiveFilter(TextView activeTextView) {
        for (TextView tv : filterTextViews) {
            // Style non-aktif (dari style FilterChip)
            tv.setTextColor(Color.parseColor("#888888"));
            tv.setTypeface(null, Typeface.NORMAL);
            // Anda perlu drawable untuk background non-aktif (transparan)
            // tv.setBackgroundResource(R.drawable.bg_filter_inactive);
        }
        // Style aktif (dari style FilterChip.Selected)
        activeTextView.setTextColor(Color.BLACK);
        activeTextView.setTypeface(null, Typeface.BOLD);
        // Anda perlu drawable untuk background aktif (abu-abu)
        // tv.setBackgroundResource(R.drawable.bg_filter_active);
    }
}