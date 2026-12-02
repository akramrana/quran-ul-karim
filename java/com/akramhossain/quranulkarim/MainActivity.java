package com.akramhossain.quranulkarim;

import java.io.InputStream;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.TimeZone;

import android.Manifest;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.AlarmManager;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.AnimationDrawable;
import android.graphics.drawable.GradientDrawable;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.preference.PreferenceManager;
import android.provider.Settings;
import android.util.Log;
import android.view.Menu;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.GridView;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.akramhossain.quranulkarim.adapter.HadithBookViewAdapter;
import com.akramhossain.quranulkarim.adapter.PopularRecyclerViewAdapter;
import com.akramhossain.quranulkarim.adapter.TafsirBookViewAdapter;
import com.akramhossain.quranulkarim.dialog.PrayerBackgroundGuideDialog;
import com.akramhossain.quranulkarim.helper.AudioPlay;
import com.akramhossain.quranulkarim.helper.DatabaseHelper;
import com.akramhossain.quranulkarim.listener.RecyclerTouchListener;
import com.akramhossain.quranulkarim.model.HadithBook;
import com.akramhossain.quranulkarim.model.Sura;
import com.akramhossain.quranulkarim.model.TafsirBook;
import com.akramhossain.quranulkarim.service.HuaweiTokenManager;
import com.akramhossain.quranulkarim.service.PushTokenManager;
import com.akramhossain.quranulkarim.task.BannerJsonFromUrlTask;
import com.akramhossain.quranulkarim.task.JsonFromUrlTask;
import com.akramhossain.quranulkarim.task.PrayerScheduler;
import com.akramhossain.quranulkarim.util.ConnectionDetector;
import com.akramhossain.quranulkarim.util.PrayTime;
import com.akramhossain.quranulkarim.util.Utils;
import com.google.firebase.messaging.FirebaseMessaging;
import com.squareup.picasso.Picasso;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import io.sentry.Sentry;

import static com.akramhossain.quranulkarim.BugReportActivity.host;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = MainActivity.class.getSimpleName();

    private GridviewAdapter mAdapter;
    private ArrayList<String> listText;
    private ArrayList<Integer> listImage;

    private GridView gridView;

    //private DatabaseHelper mDBHelper;
    //private SQLiteDatabase mDb;
    TextView start_from_last;
    TextView txtNightMode;
    TextView name_title_ar;
    TextView name_title_en;
    TextView daily_ayah_ref;

    View horizontal_line;
    DatabaseHelper dbhelper;
    LinearLayout sura_link, bookmark_link, search_link, quick_links_link, word_collection_link, about_link, juz_link, hizb_link, rub_link, time_link, setting_link, masjid_link, feedback_link, privacy_link, terms_link, qibla_compass, daily_goal;
    Button btnPrayerTime;

    public static final String NIGHT_MODE = "APP_NIGHT_MODE";
    SharedPreferences mPrefs;
    String appTheme;

    private RecyclerView popularSearchView;
    private ArrayList<Sura> popularSearches;
    private PopularRecyclerViewAdapter rvAdapter;

    TextView mosque_near_me, settings, bugReport;

    ConnectionDetector cd;
    Boolean isInternetPresent = false;

    Typeface fontUthmani, fontAlmajeed, fontAlQalam, fontNooreHidayat, fontSaleem, font, fontTahaNaskh, fontKitab;

    TextView txtPer;

    ProgressBar prog;

    public static String URL;

    ImageView img;

    boolean gps_enabled=false;
    boolean network_enabled=false;
    int calcMethod = 4;
    int asrJuristicMethod = 1;
    TextView ftime,stime,ztime,atime,mtime,itime;
    double selectedLatitude = -1;
    double selectedlongitude = -1;
    LinearLayout night_recite_section;
    LinearLayout friday_section;

    private RecyclerView hbRecyclerview;
    LinearLayoutManager hbLayoutManager;
    private ArrayList<HadithBook> hadithBook;
    public HadithBookViewAdapter hbRvAdapter;
    public static String HB_URL;
    public static String hb_host = "https://quran.codxplore.com/";

    LinearLayout ramadan_planner_sec;
    LinearLayout ramadan_planner_main_sec;

    private RecyclerView tafsirRecyclerview;
    LinearLayoutManager tafsirLayoutManager;
    private ArrayList<TafsirBook> tafsirBook;
    public TafsirBookViewAdapter tafsirRvAdapter;

    private static final int DEFAULT_CALC_METHOD = 4;
    private static final int DEFAULT_ASR_METHOD  = 1;

    LinearLayout prayer_times_section;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        Bundle extras = getIntent().getExtras();

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);

        setContentView(R.layout.activity_main);

        View bottomBar = findViewById(R.id.root_view);

        ViewCompat.setOnApplyWindowInsetsListener(bottomBar, (v, insets) -> {
            int bottomInset = insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom;
            v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(), bottomInset);
            return insets;
        });

        mPrefs = getApplicationContext().getSharedPreferences(Utils.PREF_NAME, 0);
        appTheme = mPrefs.getString(NIGHT_MODE, "-1");

//        SwitchCompat switchCompat = findViewById(R.id.switchCompat);
        CheckBox switchCompat = findViewById(R.id.switchCompat);
        txtNightMode = findViewById(R.id.txtNightMode);

        Log.d("APP THEME", String.valueOf(appTheme));

        if (appTheme.equals("1")) {
            switchCompat.setChecked(true);
            txtNightMode.setText("Dark mode enabled");
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else if (appTheme.equals("0")) {
            switchCompat.setChecked(false);
            txtNightMode.setText("Dark mode disabled");
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            switchCompat.setChecked(true);
            txtNightMode.setText("Dark mode enabled");
        }
        switchCompat.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    SharedPreferences.Editor editor = mPrefs.edit();
                    editor.putString(NIGHT_MODE, "1");
                    editor.apply();
                    //
                    Intent intent = getIntent();
                    intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                    finish();
                    startActivity(intent);
                } else {
                    SharedPreferences.Editor editor = mPrefs.edit();
                    editor.putString(NIGHT_MODE, "0");
                    editor.apply();
                    //
                    Intent intent = getIntent();
                    intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                    finish();
                    startActivity(intent);
                }
            }
        });

        //prepareList();

        start_from_last = (TextView) findViewById(R.id.start_from_last);
        horizontal_line = (View) findViewById(R.id.horizontal_line);
        name_title_ar = (TextView) findViewById(R.id.name_title_ar);
        name_title_en = (TextView) findViewById(R.id.name_title_en);
        daily_ayah_ref = (TextView) findViewById(R.id.daily_ayah_ref);

        sura_link = (LinearLayout) findViewById(R.id.sura_link);
        sura_link.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(getApplicationContext(), SuraListV2Activity.class);
                startActivity(i);
            }
        });

        bookmark_link = (LinearLayout) findViewById(R.id.bookmark_link);
        bookmark_link.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(getApplicationContext(), BookmarkActivity.class);
                startActivity(i);
            }
        });

        search_link = (LinearLayout) findViewById(R.id.search_link);
        search_link.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(getApplicationContext(), SearchActivity.class);
                startActivity(i);
            }
        });

        quick_links_link = (LinearLayout) findViewById(R.id.quick_links_link);
        quick_links_link.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(getApplicationContext(), QuickLinksActivity.class);
                startActivity(i);
            }
        });

        word_collection_link = (LinearLayout) findViewById(R.id.word_collection_link);
        word_collection_link.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(getApplicationContext(), DictionaryActivity.class);
                startActivity(i);
            }
        });

        about_link = (LinearLayout) findViewById(R.id.about_link);
        about_link.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(getApplicationContext(), AboutActivity.class);
                startActivity(i);
            }
        });

        time_link = (LinearLayout) findViewById(R.id.time_link);
        time_link.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(getApplicationContext(), PrayerTimesActivity.class);
                startActivity(i);
            }
        });

        juz_link = (LinearLayout) findViewById(R.id.juz_link);
        juz_link.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(getApplicationContext(), JuzActivity.class);
                startActivity(i);
            }
        });

        hizb_link = (LinearLayout) findViewById(R.id.hizb_link);
        hizb_link.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(getApplicationContext(), HizbActivity.class);
                startActivity(i);
            }
        });

        rub_link = (LinearLayout) findViewById(R.id.rub_link);
        rub_link.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(getApplicationContext(), RubActivity.class);
                startActivity(i);
            }
        });

        dbhelper = DatabaseHelper.getInstance(getApplicationContext());

        start_from_last.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SQLiteDatabase db = DatabaseHelper.getInstance(getApplicationContext()).getWritableDatabase();
                String sql = "SELECT last_position.sura_id,position,name_english,name_arabic " +
                        "FROM last_position " +
                        "LEFT JOIN sura ON last_position.sura_id = sura.surah_id " +
                        "ORDER BY last_position_id DESC " +
                        "LIMIT 1";
                Log.d("Last Position SQL", sql);
                Cursor cursor = db.rawQuery(sql, null);
                try {
                    if (cursor.moveToFirst()) {
                        String sura_id = cursor.getString(cursor.getColumnIndexOrThrow("sura_id")).toString();
                        String position = cursor.getString(cursor.getColumnIndexOrThrow("position")).toString();
                        String sura_name = cursor.getString(cursor.getColumnIndexOrThrow("name_english")).toString();
                        String sura_name_arabic = cursor.getString(cursor.getColumnIndexOrThrow("name_arabic")).toString();

                        Log.d("Last Position Sura", sura_id);
                        Log.d("Last Position Sura POS", position);
                        //
                        Intent in = new Intent(getApplicationContext(), SuraDetailsActivity.class);
                        in.putExtra("sura_id", sura_id);
                        in.putExtra("sura_name", sura_name);
                        in.putExtra("sura_name_arabic", sura_name_arabic);
                        in.putExtra("position", position);
                        startActivityForResult(in, 100);
                    }
                } catch (Exception e) {
                    Log.e("Last Position Select", e.getMessage());
                    //throw new RuntimeException("SQL Query: " + sql, e);
                    Sentry.captureException(new RuntimeException("SQL Query: " + sql, e));
                } finally {
                    db.close();
                }
            }
        });

        //popular searches
        popularSearchView = (RecyclerView) findViewById(R.id.popularSearchView);
        LinearLayoutManager rLinearLayoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        popularSearchView.setLayoutManager(rLinearLayoutManager);
        setPopularSearchViewAdapter();

        cd = new ConnectionDetector(getApplicationContext());
        isInternetPresent = cd.isConnectingToInternet();


        //mosque_near_me = (TextView) findViewById(R.id.mosque_near_me);
        masjid_link = (LinearLayout) findViewById(R.id.masjid_link);
        masjid_link.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isInternetPresent) {
                    Intent in = new Intent(getApplicationContext(), MosqueNearActivity.class);
                    startActivityForResult(in, 100);
                } else {
                    Toast.makeText(MainActivity.this, R.string.text_enable_internet, Toast.LENGTH_LONG).show();
                }
            }
        });

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        //settings = (TextView) findViewById(R.id.settings);
        setting_link = (LinearLayout) findViewById(R.id.setting_link);
        setting_link.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent in = new Intent(getApplicationContext(), SettingActivity.class);
                startActivityForResult(in, 100);
            }
        });

        fontUthmani = Typeface.createFromAsset(getApplicationContext().getAssets(),"fonts/KFGQPC_Uthmanic_Script_HAFS_Regular.ttf");
        fontAlmajeed = Typeface.createFromAsset(getApplicationContext().getAssets(),"fonts/AlMajeedQuranicFont_shiped.ttf");
        fontAlQalam = Typeface.createFromAsset(getApplicationContext().getAssets(),"fonts/AlQalamQuran.ttf");
        fontNooreHidayat = Typeface.createFromAsset(getApplicationContext().getAssets(),"fonts/noorehidayat.ttf");
        fontSaleem = Typeface.createFromAsset(getApplicationContext().getAssets(),"fonts/PDMS_Saleem_QuranFont.ttf");
        font = Typeface.createFromAsset(getApplicationContext().getAssets(),"fonts/Siyamrupali.ttf");
        fontTahaNaskh = Typeface.createFromAsset(getApplicationContext().getAssets(),"fonts/KFGQPC_Uthman_Taha_Naskh_Regular.ttf");
        fontKitab = Typeface.createFromAsset(getApplicationContext().getAssets(),"fonts/kitab.ttf");

        String mp_arabicFontFamily = mPrefs.getString("arabicFontFamily", "Noore Huda");
        if(mp_arabicFontFamily.equals("Al Majeed Quranic Font")){
            name_title_ar.setTypeface(fontAlmajeed);
        }
        if(mp_arabicFontFamily.equals("Al Qalam Quran")){
            name_title_ar.setTypeface(fontAlQalam);
        }
        if(mp_arabicFontFamily.equals("Noore Huda")){
            name_title_ar.setTypeface(fontUthmani);
        }
        if(mp_arabicFontFamily.equals("Noore Hidayat")){
            name_title_ar.setTypeface(fontNooreHidayat);
        }
        if(mp_arabicFontFamily.equals("Saleem Quran")){
            name_title_ar.setTypeface(fontSaleem);
        }
        if(mp_arabicFontFamily.equals("KFGQPC Uthman Taha Naskh")){
            name_title_ar.setTypeface(fontTahaNaskh);
        }
        if(mp_arabicFontFamily.equals("Arabic Regular")){
            name_title_ar.setTypeface(fontKitab);
        }

        TextView textView11 = (TextView) findViewById(R.id.textView11);
        textView11.setTypeface(font);

        TextView juzTextView11 = (TextView) findViewById(R.id.juzTextView11);
        juzTextView11.setTypeface(font);

        TextView hizbTextView11 = (TextView) findViewById(R.id.hizbTextView11);
        hizbTextView11.setTypeface(font);

        TextView rubTextView11 = (TextView) findViewById(R.id.rubTextView11);
        rubTextView11.setTypeface(font);

        TextView textView33 = (TextView) findViewById(R.id.textView33);
        textView33.setTypeface(font);

        TextView textView22 = (TextView) findViewById(R.id.textView22);
        textView22.setTypeface(font);

        TextView textView44 = (TextView) findViewById(R.id.textView44);
        textView44.setTypeface(font);

        TextView textView55 = (TextView) findViewById(R.id.textView55);
        textView55.setTypeface(font);

        TextView timeTextView11 = (TextView) findViewById(R.id.timeTextView11);
        timeTextView11.setTypeface(font);

        TextView textView66 = (TextView) findViewById(R.id.textView66);
        textView66.setTypeface(font);

        TextView textView77 = (TextView) findViewById(R.id.textView77);
        textView77.setTypeface(font);

        TextView textView88 = (TextView) findViewById(R.id.textView88);
        textView88.setTypeface(font);

        TextView textView99 = (TextView) findViewById(R.id.textView99);
        textView99.setTypeface(font);

        TextView textView1010 = (TextView) findViewById(R.id.textView1010);
        textView1010.setTypeface(font);

        TextView textView1212 = (TextView) findViewById(R.id.textView1212);
        textView1212.setTypeface(font);

        TextView qc_text_view_bn = (TextView) findViewById(R.id.qc_text_view_bn);
        qc_text_view_bn.setTypeface(font);

        TextView dg_text_view_bn = (TextView) findViewById(R.id.dg_text_view_bn);
        dg_text_view_bn.setTypeface(font);

        TextView subj_text_view_bn = (TextView) findViewById(R.id.subj_text_view_bn);
        subj_text_view_bn.setTypeface(font);

        TextView hadith_text_view_bn = (TextView) findViewById(R.id.hadith_text_view_bn);
        hadith_text_view_bn.setTypeface(font);

        TextView noa_text_view_bn = (TextView) findViewById(R.id.noa_text_view_bn);
        noa_text_view_bn.setTypeface(font);

        //bugReport = (TextView) findViewById(R.id.bugReport);
        feedback_link = (LinearLayout) findViewById(R.id.feedback_link);
        feedback_link.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent in = new Intent(getApplicationContext(), BugReportActivity.class);
                startActivityForResult(in, 100);
            }
        });

        privacy_link = (LinearLayout) findViewById(R.id.privacy_link);
        privacy_link.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(getApplicationContext(), MoreMenuActivity.class);
                i.putExtra("cms_title", "Privacy Policy");
                i.putExtra("cms_page", "privacy-policy");
                startActivity(i);
            }
        });

        terms_link = (LinearLayout) findViewById(R.id.terms_link);
        terms_link.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(getApplicationContext(), MoreMenuActivity.class);
                i.putExtra("cms_title", "Terms and Conditions");
                i.putExtra("cms_page", "terms-quran");
                startActivity(i);
            }
        });

        qibla_compass = (LinearLayout) findViewById(R.id.qibla_compass);
        qibla_compass.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(getApplicationContext(), QiblaCompassActivity.class);
                startActivity(i);
            }
        });

        daily_goal = (LinearLayout) findViewById(R.id.daily_goal);
        daily_goal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(getApplicationContext(), DailyGoalsActivity.class);
                startActivity(i);
            }
        });

        txtPer = (TextView) findViewById(R.id.txtPer);
        prog = (ProgressBar) findViewById(R.id.prog);

        LinearLayout subj_sec = (LinearLayout) findViewById(R.id.subj_sec);
        subj_sec.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(getApplicationContext(), SubjectWiseActivity.class);
                startActivity(i);
            }
        });

        LinearLayout hadith_sec = (LinearLayout) findViewById(R.id.hadith_sec);
        hadith_sec.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(getApplicationContext(), HadithBookActivity.class);
                startActivity(i);
            }
        });

        LinearLayout name_of_allah = (LinearLayout) findViewById(R.id.name_of_allah);
        name_of_allah.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(getApplicationContext(), NameOfAllahActivity.class);
                startActivity(i);
            }
        });
        start_from_last.setTypeface(font);
        img = (ImageView) findViewById(R.id.img);
        //
        TextView dz_text_view_bn = (TextView) findViewById(R.id.dz_text_view_bn);
        dz_text_view_bn.setTypeface(font);
        LinearLayout dua_zikr = (LinearLayout) findViewById(R.id.dua_zikr);
        dua_zikr.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(getApplicationContext(), TagActivity.class);
                startActivity(i);
            }
        });
        TextView bcre_text_view_bn = (TextView) findViewById(R.id.bcre_text_view_bn);
        bcre_text_view_bn.setTypeface(font);
        LinearLayout back_restore = (LinearLayout) findViewById(R.id.back_restore);
        back_restore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(getApplicationContext(), BackupRestoreActivity.class);
                startActivity(i);
            }
        });
        //
        /*TextView friday_ttl_bn = (TextView) findViewById(R.id.friday_ttl_bn);
        friday_ttl_bn.setTypeface(font);

        TextView friday_subttl_bn = (TextView) findViewById(R.id.friday_subttl_bn);
        friday_subttl_bn.setTypeface(font);

        Button kahf_button = (Button) findViewById(R.id.kahf_button);*/
        TextView kahf_button = (TextView) findViewById(R.id.kahf_button);
        kahf_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(getApplicationContext(), SuraDetailsActivity.class);
                i.putExtra("sura_id", "18");
                i.putExtra("sura_name", "Al-Kahf");
                i.putExtra("sura_name_arabic", "الكهف");
                startActivity(i);
            }
        });
        //
        friday_section = (LinearLayout) findViewById(R.id.friday_section);
        //
        /*TextView night_ttl_bn = (TextView) findViewById(R.id.night_ttl_bn);
        night_ttl_bn.setTypeface(font);

        TextView night_subttl_bn = (TextView) findViewById(R.id.night_subttl_bn);
        night_subttl_bn.setTypeface(font);

        TextView night_subttl_10_verse_bn = (TextView) findViewById(R.id.night_subttl_10_verse_bn);
        night_subttl_10_verse_bn.setTypeface(font);*/
        //
        night_recite_section = (LinearLayout) findViewById(R.id.night_recite_section);
        //
        Button mulk_button = (Button) findViewById(R.id.mulk_button);
        mulk_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(getApplicationContext(), SuraDetailsActivity.class);
                i.putExtra("sura_id", "67");
                i.putExtra("sura_name", "Al-Mulk");
                i.putExtra("sura_name_arabic", "الملك");
                startActivity(i);
            }
        });

        Button baqara_button = (Button) findViewById(R.id.baqara_button);
        baqara_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(getApplicationContext(), SuraDetailsActivity.class);
                i.putExtra("sura_id", "2");
                i.putExtra("sura_name", "Al-Baqarah");
                i.putExtra("sura_name_arabic", "البقرة");
                i.putExtra("position", "276");
                startActivity(i);
            }
        });
        //
        Button enter_challenge_button = (Button) findViewById(R.id.enter_challenge_button);
        enter_challenge_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(getApplicationContext(), ChallengeDashboardActivity.class);
                startActivity(i);
            }
        });
        //
        ftime = (TextView) findViewById(R.id.ftime);
        ztime = (TextView) findViewById(R.id.ztime);
        atime = (TextView) findViewById(R.id.atime);
        mtime = (TextView) findViewById(R.id.mtime);
        itime = (TextView) findViewById(R.id.itime);
        //
        TimeZone tmzone = TimeZone.getDefault();
        double rawOffet = tmzone.getRawOffset();
        //double rawOffet = 19800000;
        double rawOffetDiv = 1000;
        double divBySec = 3600;
        //double hourDiff = (rawOffet/ rawOffetDiv)/divBySec;
        double hourDiff = tmzone.getRawOffset() / 3600000.0;
        System.out.println("Timezone: "+hourDiff);

        prayer_times_section = (LinearLayout) findViewById(R.id.prayer_times_section);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            if (checkPermission()) {
                LocationManager lm = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
                try{
                    gps_enabled=lm.isProviderEnabled(LocationManager.GPS_PROVIDER);
                }catch(Exception ex){
                    Log.d(TAG,ex.getMessage());
                }
                //
                try{
                    network_enabled=lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
                }catch(Exception ex){
                    Log.d(TAG,ex.getMessage());
                }
                //
                Location networkLoacation = null, gpsLocation = null, location = null;
                //
                if(gps_enabled){
                    gpsLocation = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                }
                if(network_enabled){
                    networkLoacation = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
                }
                //
                if (gpsLocation != null && networkLoacation != null) {
                    if (gpsLocation.getAccuracy() > networkLoacation.getAccuracy()) {
                        location = networkLoacation;
                    }else {
                        location = gpsLocation;
                    }
                } else {
                    if (gpsLocation != null) {
                        location = gpsLocation;
                    } else if (networkLoacation != null) {
                        location = networkLoacation;
                    }
                }
                if(location!= null) {
                    double latitude = location.getLatitude();
                    double longitude = location.getLongitude();
                    double timezone = hourDiff;
                    selectedLatitude = latitude;
                    selectedlongitude = longitude;
                    getPrayerTimes(latitude, longitude, timezone);
                    //
                    prayer_times_section.setVisibility(View.VISIBLE);
                    //
                    Utils.saveLocation(this, latitude, longitude, timezone);
                    if (!mPrefs.contains("pr_calc_method") || !mPrefs.contains("pr_asr_method")) {
                        mPrefs.edit()
                                .putInt("pr_calc_method", DEFAULT_CALC_METHOD)
                                .putInt("pr_asr_method", DEFAULT_ASR_METHOD)
                                .apply();
                    }
                    maybeSchedulePrayerAlertsFirstTime();
                }else{
                    prayer_times_section.setVisibility(View.GONE);
                    nightlyRecitationWithoutPrayerTimes();
                    fridayRecitationWithoutPrayerTimes();
                }
            }else{
                prayer_times_section.setVisibility(View.GONE);
                nightlyRecitationWithoutPrayerTimes();
                fridayRecitationWithoutPrayerTimes();
            }
        }else{
            prayer_times_section.setVisibility(View.GONE);
            nightlyRecitationWithoutPrayerTimes();
            fridayRecitationWithoutPrayerTimes();
        }
        //
        URL = host+"api/banner";
        getBannerFromInternet();
        //
        hbRecyclerview = (RecyclerView) findViewById(R.id.hadith_book_list);
        hbLayoutManager = new LinearLayoutManager(this,LinearLayoutManager.HORIZONTAL, false);
        hbRecyclerview.setLayoutManager(hbLayoutManager);
        //
        HB_URL = hb_host+"api/v1/book-list.php";
        setHbRecyclerViewAdapter();
        String IS_HADITH_BOOK_JSON_DATA_STORED = mPrefs.getString("IS_HADITH_BOOK_JSON_DATA_STORED", "0");
        if(IS_HADITH_BOOK_JSON_DATA_STORED.equals("1")){
            String HADITH_BOOK_JSON_DATA = mPrefs.getString("HADITH_BOOK_JSON_DATA", "{}");
            Log.i(TAG, HADITH_BOOK_JSON_DATA);
            parseHadithJsonResponse(HADITH_BOOK_JSON_DATA);
        }else {
            getHbDataFromInternet();
        }
        hbRecyclerview.addOnItemTouchListener(new RecyclerTouchListener(getApplicationContext(), hbRecyclerview, new RecyclerTouchListener.ClickListener() {
            @Override
            public void onClick(View view, int position) {
                HadithBook hb = hadithBook.get(position);
                Intent in = new Intent(getApplicationContext(),HadithChapterActivity.class);
                in.putExtra("book_id", hb.getBook_id());
                in.putExtra("name_en", hb.getName_english());
                in.putExtra("name_ar", hb.getName_arabic());
                in.putExtra("name_bn", hb.getName_bangla());
                startActivity(in);
            }
            @Override
            public void onLongClick(View view, int position) {

            }
        }));

        TextView ramadan_planner_text_view_bn = (TextView) findViewById(R.id.ramadan_planner_text_view_bn);
        ramadan_planner_text_view_bn.setTypeface(font);

        ramadan_planner_main_sec = (LinearLayout) findViewById(R.id.ramadan_planner_main_sec);

        ramadan_planner_sec = (LinearLayout) findViewById(R.id.ramadan_planner_sec);
        ramadan_planner_sec.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(getApplicationContext(), RamadanPlannerActivity.class);
                startActivity(i);
            }
        });

        AnimationDrawable animationDrawable = (AnimationDrawable) ramadan_planner_sec.getBackground();
        if (animationDrawable != null) {
            animationDrawable.start();

            new Handler(Looper.getMainLooper()).postDelayed(() -> animationDrawable.stop(), 30000);
        }

        //Sentry.captureException(new RuntimeException("Test crash from Sentry"));
        tafsirRecyclerview = (RecyclerView) findViewById(R.id.tafsir_book_list);
        tafsirLayoutManager = new LinearLayoutManager(this,LinearLayoutManager.HORIZONTAL, false);
        tafsirRecyclerview.setLayoutManager(tafsirLayoutManager);
        setTafsirRecyclerViewAdapter();
        //
        mPrefs = getApplicationContext().getSharedPreferences(Utils.PREF_NAME, 0);
        String IS_TAFSIR_BOOK_JSON_DATA_STORED = mPrefs.getString("IS_TAFSIR_BOOK_JSON_DATA_STORED", "0");
        if(IS_TAFSIR_BOOK_JSON_DATA_STORED.equals("1")){
            String TAFSIR_BOOK_JSON_DATA = mPrefs.getString("TAFSIR_BOOK_JSON_DATA", "{}");
            Log.i(TAG, TAFSIR_BOOK_JSON_DATA);
            parseTafsirJsonResponse(TAFSIR_BOOK_JSON_DATA);
        }else {
            getTafsirDataFromInternet();
        }
        //
        tafsirRecyclerview.addOnItemTouchListener(new RecyclerTouchListener(getApplicationContext(), hbRecyclerview, new RecyclerTouchListener.ClickListener() {
            @Override
            public void onClick(View view, int position) {
                TafsirBook hb = tafsirBook.get(position);
                Intent in = new Intent(getApplicationContext(),PdfListActivity.class);
                in.putExtra("tafsir_book_id", hb.getTafsir_book_id());
                in.putExtra("name_en", hb.getName_english());
                in.putExtra("name_ar", hb.getName_arabic());
                in.putExtra("name_bn", hb.getName_bangla());
                in.putExtra("thumb", hb.getThumb());
                in.putExtra("pdf_list_url", hb.getPdf_list_url());
                startActivity(in);
            }
            @Override
            public void onLongClick(View view, int position) {

            }
        }));

        ImageView reload_button = findViewById(R.id.reload_button);
        reload_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SharedPreferences.Editor editor = mPrefs.edit();
                editor.putString("TAFSIR_BOOK_JSON_DATA", "{}");
                editor.putString("IS_TAFSIR_BOOK_JSON_DATA_STORED", "0");
                editor.apply();

                getTafsirDataFromInternet();
                Toast.makeText(getApplicationContext(), "Data refreshed", Toast.LENGTH_LONG).show();
            }
        });

        LinearLayout recitation_link = (LinearLayout) findViewById(R.id.recitation_link);
        recitation_link.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent in = new Intent(getApplicationContext(), ReciterActivity.class);
                startActivity(in);
            }
        });

        Intent i = getIntent();
        if (i != null && i.getBooleanExtra("from_prayer_notification", false)) {
            String key = i.getStringExtra("prayer_key");
        }

        ImageButton btnPrayerNotif = findViewById(R.id.btnPrayerNotif);
        btnPrayerNotif.setOnClickListener(v -> {

            boolean userEnabled = mPrefs.getBoolean("pr_alert_enabled", false);
            boolean systemEnabled = isNotificationEnabled() && isExactAlarmEnabled();

            if (userEnabled && systemEnabled) {
                showAlreadyEnabledDialog();
            }else {
                showPrayerPermissionDialog();
            }
        });

        updateBellIcon();

        LinearLayout ksa_quran_link = (LinearLayout) findViewById(R.id.ksa_quran_link);
        ksa_quran_link.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent in = new Intent(getApplicationContext(), QuranReaderActivity.class);
                startActivity(in);
            }
        });

        showDailyAyah();

        checkNotificationPermissionTiming();

        if (Utils.isGooglePlayServicesAvailable(this)) {
            Log.d("PushCheck", "Using FCM");
            getCurrentFCMToken();
        }else if (Utils.isHuaweiDevice()) {
            Log.d("PushCheck", "Using HMS");
            //call huawei device methods
            HuaweiTokenManager.getToken(this);
        } else {
            Log.e("Push", "No supported push service available.");
        }

        if(isDbHealthy()){
            Log.d("DB","Is Healthy");
        }else{
            AlertDialog.Builder alert = new AlertDialog.Builder(MainActivity.this);
            alert.setTitle(R.string.text_warning);
            alert.setMessage(R.string.text_db_corrupted);
            alert.setPositiveButton(R.string.text_ok,null);
            alert.show();
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            PackageInfo pkg = WebView.getCurrentWebViewPackage();

            if (pkg == null) {
                showWebViewUpdateDialog();
            }
        }

        maybeShowBackgroundPermissionGuide();

        LinearLayout game_sec = (LinearLayout) findViewById(R.id.game_sec);
        game_sec.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent in = new Intent(getApplicationContext(), DhikrGameActivity.class);
                startActivity(in);
            }
        });

        View dhikrIconBg = findViewById(R.id.dhikrIconBg);

        if (dhikrIconBg != null) {

            GradientDrawable drawable =
                    (GradientDrawable) dhikrIconBg.getBackground().mutate();

            int[] colors = {
                    Color.parseColor("#00A67E"), // emerald
                    Color.parseColor("#00B8D4"), // cyan
                    Color.parseColor("#7C4DFF"), // purple
                    Color.parseColor("#FF4081"), // pink
                    Color.parseColor("#00A67E")  // emerald
            };

            ValueAnimator colorAnimator = ValueAnimator.ofArgb(colors);

            colorAnimator.setDuration(5000);
            colorAnimator.setRepeatCount(ValueAnimator.INFINITE);
            colorAnimator.setRepeatMode(ValueAnimator.RESTART);

            colorAnimator.addUpdateListener(animation ->
                    drawable.setColor((int) animation.getAnimatedValue())
            );

            colorAnimator.start();

            // Gentle breathing animation
            ObjectAnimator scaleX = ObjectAnimator.ofFloat(
                    dhikrIconBg, "scaleX",
                    1f, 1.10f, 1f
            );

            ObjectAnimator scaleY = ObjectAnimator.ofFloat(
                    dhikrIconBg, "scaleY",
                    1f, 1.10f, 1f
            );

            scaleX.setDuration(1800);
            scaleY.setDuration(1800);

            scaleX.setRepeatCount(ValueAnimator.INFINITE);
            scaleY.setRepeatCount(ValueAnimator.INFINITE);

            scaleX.start();
            scaleY.start();
        }

        findViewById(R.id.dhikr_reflection).setOnClickListener(v -> {
            startActivity(new Intent(this, DhikrReflectionActivity.class));
        });
    }

    boolean isDbHealthy() {

        SQLiteDatabase db = DatabaseHelper
                .getInstance(getApplicationContext())
                .getReadableDatabase();

        String[] requiredTables = {
                "ayah",
                "ayah_indo",
                "bangla_name",
                "bookmark",
                "bywords",
                "hadith_bookmark",
                "introduction",
                "last_position",
                "quick_link",
                "quran_index",
                "reports",
                "sura",
                "tafsir_fathul_mazid",
                "tafsir_fezilalil_quran",
                "tafsir_tafhimul_quran",
                "transliteration",
                "uthmani",
                "uthmani_tajweed",
                "verses_content_tafsir_bayaan",
                "verses_content_tafsir_ibn_kasir",
                "verses_content_tafsir_jalalayn",
                "verses_content_tafsir_zakaria",
                "word_answers",
                "words"
        };

        HashSet<String> existingTables = new HashSet<>();

        Cursor c = db.rawQuery(
                "SELECT name FROM sqlite_master WHERE type='table'",
                null
        );

        while (c.moveToNext()) {
            existingTables.add(c.getString(0));
        }
        c.close();

        for(String table : requiredTables){
            if(!existingTables.contains(table)){
                return false;
            }
        }

        return true;
    }

    private void setHbRecyclerViewAdapter() {
        hadithBook = new ArrayList<HadithBook>();
        hbRvAdapter = new HadithBookViewAdapter(MainActivity.this, hadithBook, this, "MA");
        hbRecyclerview.setAdapter(hbRvAdapter);
    }

    private void getTafsirDataFromInternet(){
        String Url = hb_host+"api/v1/tafsir-book-list.php";
        String tag = "MainActivity.TafsirBookList";
        if (isInternetPresent) {
            new JsonFromUrlTask(this, Url, tag, "");
        }
        else{
            AlertDialog.Builder alert = new AlertDialog.Builder(MainActivity.this);
            alert.setTitle(R.string.text_warning);
            alert.setMessage(R.string.text_enable_internet);
            alert.setPositiveButton(R.string.text_ok,null);
            alert.show();
        }
    }

    public void parseTafsirJsonResponse(String result){
        tafsirBook.clear();
        tafsirRvAdapter.notifyDataSetChanged();
        //
        try {
            JSONObject response = new JSONObject(result);
            JSONArray jArray = new JSONArray(response.getString("data"));

            for (int i = 0; i < jArray.length(); i++) {
                JSONObject jObject = jArray.getJSONObject(i);
                Log.i(TAG, jObject.toString());

                TafsirBook tb = new TafsirBook();
                tb.setTafsir_book_id(jObject.getString("id"));
                tb.setName_english(jObject.getString("name_en"));
                tb.setName_bangla(jObject.getString("name_bn"));
                tb.setName_arabic(jObject.getString("name_ar"));
                tb.setThumb(jObject.getString("thumb"));
                tb.setPdf_list_url(jObject.getString("pdf_list_url"));
                tafsirBook.add(tb);
            }

            tafsirRvAdapter.notifyDataSetChanged();

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void getHbDataFromInternet() {
        Log.i(TAG, URL);
        if (isInternetPresent) {
            new JsonFromUrlTask(this, HB_URL, TAG, "");
        }
        else{
            AlertDialog.Builder alert = new AlertDialog.Builder(MainActivity.this);
            alert.setTitle(R.string.text_warning);
            alert.setMessage(R.string.text_enable_internet);
            alert.setPositiveButton(R.string.text_ok,null);
            alert.show();
        }
    }

    public void fridayRecitationWithoutPrayerTimes(){
        Date c = Calendar.getInstance().getTime();
        String dayWeekText = new SimpleDateFormat("EEEE", Locale.getDefault()).format(c);
        Log.d("day name",dayWeekText);
        if(dayWeekText.equals("Friday")){
            friday_section.setVisibility(View.VISIBLE);
        }else{
            friday_section.setVisibility(View.GONE);
        }
    }

    public void nightlyRecitationWithoutPrayerTimes(){
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            LocalTime currentTime = LocalTime.now();
            LocalTime nightTimeStart = LocalTime.of(20, 0); // 8 PM
            LocalTime nightTimeEnd = LocalTime.of(4, 0); // 4 AM
            if (currentTime.isAfter(nightTimeStart) || currentTime.isBefore(nightTimeEnd)) {
                // It's night time
                night_recite_section.setVisibility(View.VISIBLE);
            }else{
                night_recite_section.setVisibility(View.GONE);
            }
        }
    }

    public void getPrayerTimes(double latitude,double longitude,double timezone){
        Log.d("latlon_timezone", latitude+" "+longitude+" "+timezone);

        TextView pr_calc_method = findViewById(R.id.pr_calc_method);

        int calcMeth = mPrefs.getInt("pr_calc_method", DEFAULT_CALC_METHOD);
        int asrMethod  = mPrefs.getInt("pr_asr_method", DEFAULT_ASR_METHOD);

        String calcMethodName = Utils.getCalculationMethodName(calcMeth);

        pr_calc_method.setText("Based on: "+calcMethodName);

        PrayTime prayers = new PrayTime();
        prayers.setTimeFormat(prayers.Time12);
        prayers.setCalcMethod(calcMeth);
        prayers.setAsrJuristic(asrMethod);
        prayers.setAdjustHighLats(prayers.AngleBased);
        int[] offsets = {0, 0, 0, 0, 0, 0, 0}; // {Fajr,Sunrise,Dhuhr,Asr,Sunset,Maghrib,Isha}
        prayers.tune(offsets);

        Date now = new Date();
        Calendar cal = Calendar.getInstance();
        cal.setTime(now);

        ArrayList<String> prayerTimes = prayers.getPrayerTimes(cal,latitude, longitude, timezone);
        ArrayList<String> prayerNames = prayers.getTimeNames();

        String magribTime = "";
        String fajrTime = "";

        for (int i = 0; i < prayerTimes.size(); i++) {
            Log.d(TAG, prayerNames.get(i) + " - " + prayerTimes.get(i));
            if(i==0){
                ftime.setText(prayerTimes.get(i));
                fajrTime = prayerTimes.get(i);
            }
            if(i==2){
                ztime.setText(prayerTimes.get(i));
            }
            if(i==3){
                atime.setText(prayerTimes.get(i));
            }
            if(i==4){
                mtime.setText(prayerTimes.get(i));
                magribTime = prayerTimes.get(i);
            }
            if(i==6){
                itime.setText(prayerTimes.get(i));
            }
        }
        Log.d("Magrib Time",magribTime);
        Log.d("Fajr Time",fajrTime);

        if(magribTime != null && !magribTime.isEmpty() && fajrTime !=null && !fajrTime.isEmpty()){
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.US);
                LocalTime magPrayerTime = null, fjrPrayerTime = null;
                try {
                    magPrayerTime = LocalTime.parse(magribTime.toUpperCase(), formatter);
                }catch (DateTimeParseException e) {
                    System.out.println("Error parsing time: " + e.getMessage());
                }
                //
                try {
                    fjrPrayerTime = LocalTime.parse(fajrTime.toUpperCase(), formatter);
                }catch (DateTimeParseException e) {
                    System.out.println("Error parsing time: " + e.getMessage());
                }
                //
                LocalTime currentTime = LocalTime.now();

                Log.d("Parsed Magrib Time",magPrayerTime.toString());
                Log.d("Parsed Fajr Time",fjrPrayerTime.toString());
                Log.d("Parsed Current Time",currentTime.toString());

                if (currentTime.isAfter(magPrayerTime) || currentTime.isBefore(fjrPrayerTime)) {
                    night_recite_section.setVisibility(View.VISIBLE);
                }else{
                    night_recite_section.setVisibility(View.GONE);
                }
                //
                Date c = Calendar.getInstance().getTime();
                String dayWeekText = new SimpleDateFormat("EEEE", Locale.getDefault()).format(c);
                Log.d("day name",dayWeekText);
                if(dayWeekText.equals("Friday")){
                    if (currentTime.isAfter(magPrayerTime)) {
                        friday_section.setVisibility(View.GONE);
                    }else {
                        friday_section.setVisibility(View.VISIBLE);
                    }
                }else{
                    friday_section.setVisibility(View.GONE);
                }
            }else{
                nightlyRecitationWithoutPrayerTimes();
                fridayRecitationWithoutPrayerTimes();
            }
        }else{
            nightlyRecitationWithoutPrayerTimes();
            fridayRecitationWithoutPrayerTimes();
        }
    }

    private void getPopularSearchFromLocalDb() {
        SQLiteDatabase db = DatabaseHelper.getInstance(getApplicationContext()).getWritableDatabase();
        Log.i(TAG, "DB Path: " + db.getPath());
        //
        Cursor checkCursor = db.rawQuery("SELECT name FROM sqlite_master WHERE type='table' AND name='sura'", null);
        boolean tableExists = (checkCursor.getCount() > 0);
        checkCursor.close();

        if (!tableExists) {
            Log.e(TAG, "Table 'sura' not found in database.");
            Sentry.captureMessage("Missing table: sura");
            db.close();
        }else {
            String sql = "SELECT sura.*,bangla_name.name_bangla " +
                    "FROM sura " +
                    "left join bangla_name on sura.surah_id = bangla_name.surah_id " +
                    "WHERE sura.surah_id IN(17,18,19,36,49,51,55,56,67,71,72,73,77,78,85) " +
                    "order by RANDOM() " +
                    "LIMIT 10";
            Log.i(TAG, sql);
            Cursor cursor = db.rawQuery(sql, null);
            try {
                if (cursor.moveToFirst()) {
                    do {
                        Sura sura = new Sura();
                        sura.setSurah_id(cursor.getString(cursor.getColumnIndexOrThrow("surah_id")));
                        sura.setName_arabic(cursor.getString(cursor.getColumnIndexOrThrow("name_arabic")));
                        sura.setName_english(cursor.getString(cursor.getColumnIndexOrThrow("name_english")));
                        sura.setName_simple(cursor.getString(cursor.getColumnIndexOrThrow("name_simple")));
                        sura.setRevelation_place(cursor.getString(cursor.getColumnIndexOrThrow("revelation_place")));
                        sura.setAyat(cursor.getString(cursor.getColumnIndexOrThrow("ayat")));
                        sura.setRevelation_order(cursor.getString(cursor.getColumnIndexOrThrow("revelation_order")));
                        sura.setId(cursor.getString(cursor.getColumnIndexOrThrow("sid")));
                        sura.setName_bangla(cursor.getString(cursor.getColumnIndexOrThrow("name_bangla")));
                        popularSearches.add(sura);
                    } while (cursor.moveToNext());
                }
            } catch (Exception e) {
                Log.e(TAG, e.getMessage());
                //throw new RuntimeException("SQL Query: " + sql, e);
                Sentry.captureException(new RuntimeException("SQL Query: " + sql, e));
            } finally {
                if (cursor != null && !cursor.isClosed()) {
                    cursor.close();
                }
                db.close();
            }
            rvAdapter.notifyDataSetChanged();
        }
    }

    private void setPopularSearchViewAdapter() {
        popularSearches = new ArrayList<Sura>();
        rvAdapter = new PopularRecyclerViewAdapter(MainActivity.this, popularSearches, this);
        popularSearchView.setAdapter(rvAdapter);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

    public void prepareList() {
        listText = new ArrayList<String>();

        listText.add("Sura list");
        listText.add("Bookmarks");
        listText.add("Search");
        listText.add("Quick Links");
        listText.add("Dictionary");
        listText.add("About");

        listImage = new ArrayList<Integer>();
        listImage.add(R.drawable.menu_icon);
        listImage.add(R.drawable.bookmark);
        listImage.add(R.drawable.search);
        listImage.add(R.drawable.links);
        listImage.add(R.drawable.collection);
        listImage.add(R.drawable.about);
    }

    @Override
    public void onResume() {
        super.onResume();
        //Log.d("ACTIVTY","RESUME");
        SQLiteDatabase db = DatabaseHelper.getInstance(getApplicationContext()).getWritableDatabase();
        Log.i(TAG, "DB Path: " + db.getPath());
        //
        Cursor checkCursor = db.rawQuery("SELECT name FROM sqlite_master WHERE type='table' AND name='last_position'", null);
        boolean tableExists = (checkCursor.getCount() > 0);
        checkCursor.close();
        if (!tableExists) {
            Log.e(TAG, "Table 'last_position' not found in database.");
            Sentry.captureMessage("Missing table: last_position");
            db.close();
        }else {
            String sql = "SELECT last_position.sura_id,position,name_english,name_arabic " +
                    "FROM last_position " +
                    "LEFT JOIN sura ON last_position.sura_id = sura.surah_id " +
                    "ORDER BY last_position_id DESC " +
                    "LIMIT 1";
            Log.d("Last Position SQL", sql);
            Cursor cursor = null;
            try {
                cursor = db.rawQuery(sql, null);
                if (cursor.moveToFirst()) {
                    start_from_last.setVisibility(View.VISIBLE);
                    horizontal_line.setVisibility(View.VISIBLE);
                } else {
                    start_from_last.setVisibility(View.GONE);
                    horizontal_line.setVisibility(View.GONE);
                }
            } catch (Exception e) {
                Log.e("Last Position Select", e.getMessage());
                //throw new RuntimeException("SQL Query: " + sql, e);
                Sentry.captureException(new RuntimeException("SQL Query: " + sql, e));
            } finally {
                if (cursor != null && !cursor.isClosed()) {
                    cursor.close();
                }
                db.close();
            }
        }
        getPopularSearchFromLocalDb();
        calculateReportsValue();
        boolean systemEnabled = isNotificationEnabled() && isExactAlarmEnabled();
        if(systemEnabled) {
            maybeSchedulePrayerAlertsFirstTime();
        }
        updatePrayerTime();
        updateBellIcon();
        maybeShowBackgroundPermissionGuide();

        LinearLayout seerahCard = findViewById(R.id.seerahCard);

        TextView seerha_subttl_bn= (TextView) findViewById(R.id.seerha_subttl_bn);
        seerha_subttl_bn.setTypeface(font);

        seerahCard.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    SeerahActivity.class
            );
            startActivity(intent);
        });
    }

    public void calculateReportsValue(){
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date date = new Date();
        //System.out.println(dateFormat.format(date));
        String dtStr = dateFormat.format(date);
        SQLiteDatabase db = DatabaseHelper.getInstance(getApplicationContext()).getWritableDatabase();
        Log.i(TAG, "DB Path: " + db.getPath());
        //
        Cursor checkCursor = db.rawQuery("SELECT name FROM sqlite_master WHERE type='table' AND name='reports'", null);
        boolean tableExists = (checkCursor.getCount() > 0);
        checkCursor.close();
        //
        if (!tableExists) {
            Log.e(TAG, "Table 'reports' not found in database.");
            Sentry.captureMessage("Missing table: reports");
            db.close();
        }else {
            String sql = "select sum(perform_tahajjud+perform_fajr+morning_adhkar+quran_recitation+study_hadith+salat_ud_doha+dhuhr_prayer+asr_prayer+maghrib_prayer+isha_prayer+charity+literature+surah_mulk_recitation+recitation_last_2_surah_baqarah+ayatul_kursi+recitation_first_last_10_surah_kahf+tasbih+smoking+alcohol+haram_things+backbiting+slandering) as total_points\n" +
                    "from reports \n" +
                    "where date = '" + dtStr + "'";
            Cursor cursor = db.rawQuery(sql, null);
            Log.i("Report SQL", sql);
            try {
                if (cursor.moveToFirst()) {
                    Integer total_points = cursor.getInt(cursor.getColumnIndexOrThrow("total_points"));
                    System.out.println("Report value: " + total_points);
                    txtPer.setText("Daily Goals\n" + total_points + "%\nCompleted");
                    prog.setProgress(total_points, true);
                }
            } catch (Exception e) {
                Log.e("Report SQL", e.getMessage());
                //throw new RuntimeException("SQL Query: " + sql, e);
                Sentry.captureException(new RuntimeException("SQL Query: " + sql, e));
            } finally {
                if (cursor != null && !cursor.isClosed()) {
                    cursor.close();
                }
                db.close();
            }
        }
    }

    private void getBannerFromInternet() {
        if (isInternetPresent) {
            new BannerJsonFromUrlTask(this, URL);
        }
    }

    public void parseJsonResponse(String result) {
        //Log.i(TAG, result);
        try {
            JSONObject response = new JSONObject(result);
            JSONObject json = response.getJSONObject("data");
            if(json.length()==0){
                Log.d("banner","Banner is empty");
                img.setVisibility(View.GONE);
            }else{
                Picasso.get().load(json.getString("image"))
                        //.networkPolicy(NetworkPolicy.NO_CACHE)
                        //.memoryPolicy(MemoryPolicy.NO_CACHE)
                        .into(img);
                img.setVisibility(View.VISIBLE);

                Integer show_ramadan_planner = json.getInt("show_ramadan_planner");
                if(show_ramadan_planner==1){
                    ramadan_planner_sec.setVisibility(View.VISIBLE);
                    ramadan_planner_main_sec.setVisibility(View.VISIBLE);
                }else{
                    ramadan_planner_sec.setVisibility(View.INVISIBLE);
                    ramadan_planner_main_sec.setVisibility(View.GONE);
                }
                //
                Integer currentAppVersion = json.getInt("current_app_version");
                //Integer appVersion = mPrefs.getInt("app_version", -1);
                Integer appVersion = 115;
                Log.d("app_version",appVersion.toString());
                LinearLayout version_upgrade_warning = (LinearLayout) findViewById(R.id.version_upgrade_warning);
                if(appVersion < currentAppVersion){
                    version_upgrade_warning.setVisibility(View.VISIBLE);
                }else{
                    version_upgrade_warning.setVisibility(View.GONE);
                }
                SharedPreferences.Editor editor = mPrefs.edit();
                editor.putInt("app_version",currentAppVersion);
                editor.apply();
            }

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public void parseHadithJsonResponse(String result){
        try {
            JSONObject response = new JSONObject(result);
            JSONArray jArray = new JSONArray(response.getString("data"));

            for (int i = 0; i < jArray.length(); i++) {
                JSONObject jObject = jArray.getJSONObject(i);
                //Log.i(TAG, jObject.toString());
                HadithBook hb = new HadithBook();
                hb.setBook_id(jObject.getString("id"));
                hb.setName_english(jObject.getString("name_en"));
                hb.setName_arabic(jObject.getString("name_ar"));
                hb.setName_bangla(jObject.getString("name_bn"));
                hadithBook.add(hb);
            }

            hbRvAdapter.notifyDataSetChanged();

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void setTafsirRecyclerViewAdapter() {
        tafsirBook = new ArrayList<TafsirBook>();
        tafsirRvAdapter = new TafsirBookViewAdapter(MainActivity.this, tafsirBook, this, "MA");
        tafsirRecyclerview.setAdapter(tafsirRvAdapter);
    }

    private boolean checkPermission() {
        int result = ContextCompat.checkSelfPermission(MainActivity.this, android.Manifest.permission.ACCESS_FINE_LOCATION);
        if (result == PackageManager.PERMISSION_GRANTED) {
            return true;
        } else {
            return false;
        }
    }

    private void maybeSchedulePrayerAlertsFirstTime(){
        int calcMeth = mPrefs.getInt("pr_calc_method", DEFAULT_CALC_METHOD);
        int asrMethod  = mPrefs.getInt("pr_asr_method", DEFAULT_ASR_METHOD);

        Log.d("pr_calc_method",String.valueOf(calcMeth));
        Log.d("pr_asr_method",String.valueOf(asrMethod));

        boolean enabled = mPrefs.getBoolean("pr_alert_enabled", false);
        boolean alreadyScheduled = mPrefs.getBoolean("pr_first_schedule_done", false);
        boolean hasLocation = mPrefs.getBoolean("pr_has_location", false);

        Log.d("pr_alert_enabled",String.valueOf(enabled));
        Log.d("pr_first_schedule_done",String.valueOf(alreadyScheduled));
        Log.d("pr_has_location",String.valueOf(hasLocation));

        if (!enabled) return;
        if (alreadyScheduled) return;
        if (!hasLocation) return;

        double lat = Double.longBitsToDouble(mPrefs.getLong("pr_lat_bits", Double.doubleToLongBits(0)));
        double lon = Double.longBitsToDouble(mPrefs.getLong("pr_lon_bits", Double.doubleToLongBits(0)));
        double tz  = mPrefs.getFloat("pr_tz", 6.0f);

        Log.d("pr_lat_bits",String.valueOf(lat));
        Log.d("pr_lon_bits",String.valueOf(lon));
        Log.d("pr_tz",String.valueOf(tz));

        if (lat == 0 || lon == 0) {
            // Location not ready yet; call this again after you fetch location.
            return;
        }

        PrayerScheduler.cancelAll(this);
        PrayerScheduler.scheduleToday(this, lat, lon, tz, calcMeth, asrMethod);
        if (!PrayerScheduler.anyScheduled) {
            PrayerScheduler.scheduleTomorrow(this, lat, lon, tz, calcMeth, asrMethod);
        }
        mPrefs.edit().putBoolean("pr_first_schedule_done", true).apply();
    }

    private void updatePrayerTime(){
        TimeZone tmzone = TimeZone.getDefault();
        //double hourDiff = (tmzone.getRawOffset() / 1000) / 3600;
        double hourDiff = tmzone.getRawOffset() / 3600000.0;

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            if (checkPermission()) {
                LocationManager lm = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
                try{
                    gps_enabled=lm.isProviderEnabled(LocationManager.GPS_PROVIDER);
                }catch(Exception ex){
                    Log.d(TAG,ex.getMessage());
                }
                //
                try{
                    network_enabled=lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
                }catch(Exception ex){
                    Log.d(TAG,ex.getMessage());
                }
                //
                Location networkLoacation = null, gpsLocation = null, location = null;
                //
                if(gps_enabled){
                    gpsLocation = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                }
                if(network_enabled){
                    networkLoacation = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
                }
                //
                if (gpsLocation != null && networkLoacation != null) {
                    if (gpsLocation.getAccuracy() > networkLoacation.getAccuracy()) {
                        location = networkLoacation;
                    }else {
                        location = gpsLocation;
                    }
                } else {
                    if (gpsLocation != null) {
                        location = gpsLocation;
                    } else if (networkLoacation != null) {
                        location = networkLoacation;
                    }
                }
                if(location!= null) {
                    double latitude = location.getLatitude();
                    double longitude = location.getLongitude();
                    double timezone = hourDiff;
                    getPrayerTimes(latitude, longitude, timezone);
                    prayer_times_section.setVisibility(View.VISIBLE);
                }
            }
        }
    }

    private void showPrayerPermissionDialog() {
        boolean systemEnabled = isNotificationEnabled() && isExactAlarmEnabled();
        if(!systemEnabled) {
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Enable prayer alerts")
                    .setMessage("To alert you exactly at prayer times, please allow:\n\n" +
                            "• Notifications\n" +
                            "• Exact alarms")
                    .setNegativeButton("No", (d, which) -> d.dismiss())
                    .setPositiveButton("Yes", (d, which) -> {
                        d.dismiss();
                        enableAlertFirstTimePref();
                        ensureNotificationPermission();
                        ensureExactAlarmPermission();
                    }).show();
            return; //
        }
        enableAlertPref();
        maybeSchedulePrayerAlertsFirstTime();
        updateBellIcon();
    }

    private void enableAlertFirstTimePref(){
        mPrefs.edit()
                .putBoolean("pr_alert_enabled", true)
                .putBoolean("pr_first_schedule_done", false)
                .apply();
    }

    private void enableAlertPref(){
        mPrefs.edit()
                .putBoolean("pr_alert_enabled", true)
                .putBoolean("pr_first_schedule_done", false)
                .apply();
        Toast.makeText(getApplicationContext(),"Prayer alerts are now enabled",Toast.LENGTH_SHORT).show();
    }

    private void ensureNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 1001);
            }
        }
    }

    private void ensureExactAlarmPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AlarmManager am = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            if (am != null && !am.canScheduleExactAlarms()) {
                Intent i = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                startActivity(i);
            }
        }
    }

    private boolean isNotificationEnabled() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }

    private boolean isExactAlarmEnabled() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AlarmManager am = (AlarmManager) getSystemService(ALARM_SERVICE);
            return am != null && am.canScheduleExactAlarms();
        }
        return true;
    }

    private void updateBellIcon() {
        boolean userEnabled = mPrefs.getBoolean("pr_alert_enabled", false);
        boolean systemEnabled = isNotificationEnabled() && isExactAlarmEnabled();
        ImageButton btn = findViewById(R.id.btnPrayerNotif);
        if (userEnabled && systemEnabled) {
            btn.setImageResource(R.drawable.ic_notifications_active);
        } else {
            btn.setImageResource(R.drawable.ic_notifications_none);
        }
    }

    private void showAlreadyEnabledDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Prayer alerts enabled")
                .setMessage("Prayer alerts are already enabled. You can manage them from app settings.")
                .setPositiveButton("Settings", (d, w) -> {
                    d.dismiss();
                    Intent intent = new Intent(this, SettingActivity.class);
                    startActivity(intent);
                })
                .setNegativeButton("OK", (d, w) -> d.dismiss())
                .show();
    }

    private void showDailyAyah() {
        try {
            String category = getTodayCategory();

            String jsonString = loadJSONFromAssets("daily_ayahs.json");

            JSONObject root = new JSONObject(jsonString);
            JSONArray allAyahs = root.getJSONArray("items");

            List<JSONObject> filtered = new ArrayList<>();

            for (int i = 0; i < allAyahs.length(); i++) {
                JSONObject obj = allAyahs.getJSONObject(i);

                if (obj.getString("category").equals(category)) {
                    filtered.add(obj);
                }
            }

            if (filtered.size() == 0) {
                return;
            }

            Calendar cal = Calendar.getInstance();
            int dayOfYear = cal.get(Calendar.DAY_OF_YEAR);
            int year = cal.get(Calendar.YEAR);

            SharedPreferences prefs = getSharedPreferences("daily_ayah", MODE_PRIVATE);

            int savedDay = prefs.getInt("day", -1);
            int savedYear = prefs.getInt("year", -1);
            int index;

            if (savedDay == dayOfYear && savedYear == year) {
                index = prefs.getInt("index", 0);

                if (index >= filtered.size()) {
                    index = 0;
                }
            } else {
                index = dayOfYear % filtered.size();

                prefs.edit()
                        .putInt("day", dayOfYear)
                        .putInt("year", year)
                        .putInt("index", index)
                        .apply();
            }

            JSONObject ayah = filtered.get(index);

            name_title_ar.setText(ayah.getString("arabic"));
            name_title_en.setText(ayah.getString("english_meaning"));

            String ref = ayah.getString("surah_name") + " (" + ayah.getString("reference") + ")";
            daily_ayah_ref.setText(ref);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String getTodayCategory() {
        String[] categories = {"motivation", "anxiety", "rizq", "sabr"};

        Calendar cal = Calendar.getInstance();
        int dayOfYear = cal.get(Calendar.DAY_OF_YEAR);
        int year = cal.get(Calendar.YEAR);

        // Create a stable seed
        long seed = (long) dayOfYear + year * 1000L;

        Random random = new Random(seed);

        int index = random.nextInt(categories.length);

        return categories[index];
    }

    private String loadJSONFromAssets(String fileName) throws Exception {
        InputStream is = getAssets().open(fileName);

        int size = is.available();
        byte[] buffer = new byte[size];

        is.read(buffer);
        is.close();

        return new String(buffer, "UTF-8");
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (intent.getBooleanExtra("from_prayer_notification", false)) {
            String key = intent.getStringExtra("prayer_key");
        }
    }

    private final ActivityResultLauncher<String>
            notificationPermissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    isGranted -> {
                        if (isGranted) {
                            Log.d("FirebasePush", "Notification permission granted");
                        } else {
                            Log.d("FirebasePush", "Notification permission denied");
                        }
                    }
            );

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED) {

                notificationPermissionLauncher.launch(
                        Manifest.permission.POST_NOTIFICATIONS
                );
            }
        }
    }

    private void getCurrentFCMToken(){
        FirebaseMessaging.getInstance()
                .getToken()
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                        Log.e(
                                "FirebasePush",
                                "Fetching FCM token failed",
                                task.getException()
                        );
                        return;
                    }

                    String token = task.getResult();

                    Log.d("FirebasePush", "FCM token: " + token);

                    FirebaseMessaging.getInstance()
                            .subscribeToTopic("all")
                            .addOnCompleteListener(topicTask -> {
                                if (topicTask.isSuccessful()) {
                                    Log.d("FirebasePush", "Subscribed to topic: all");
                                } else {
                                    Log.e(
                                            "FirebasePush",
                                            "Topic subscription failed",
                                            topicTask.getException()
                                    );
                                }
                            });

                    PushTokenManager.sendTokenToServer(
                            getApplicationContext(),
                            token,
                            "fcm"
                    );
                });
    }

    private void showWebViewUpdateDialog() {
        if(Utils.isHuaweiDevice()){
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("WebView Update Required")
                    .setMessage(
                            "Your device WebView component is missing or outdated.\n\n" +
                                    "Please update:\n" +
                                    "• Android System WebView\n" +
                                    "• Google Chrome (if installed)\n" +
                                    "• Huawei System WebView (on some Huawei devices)"
                    )
                    .setPositiveButton("OK", null)
                    .show();
        }else {
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("WebView Update Required")
                    .setMessage("Your Android System WebView appears to be missing, disabled, or outdated. Please update Android System WebView and Google Chrome from the Play Store.")
                    .setPositiveButton("Open Play Store", (d, w) -> {
                        try {
                            startActivity(new Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("market://details?id=com.google.android.webview")
                            ));
                        } catch (Exception e) {
                            startActivity(new Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("https://play.google.com/store/apps/details?id=com.google.android.webview")
                            ));
                        }
                    })
                    .setNegativeButton("Close", null)
                    .show();
        }
    }

    public void onPause()
    {
        super.onPause();
        AudioPlay.stopAudio();
    }

    private void maybeShowBackgroundPermissionGuide() {
        SharedPreferences prefs = getSharedPreferences(Utils.PREF_NAME, MODE_PRIVATE);
        // Prayer alerts must be enabled
        if (!prefs.getBoolean("pr_alert_enabled", false)) {
            return;
        }
        // Only show once
        if (prefs.getBoolean("pr_background_guide_shown", false)) {
            return;
        }
        // Wait a little so permission dialogs finish first
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            PrayerBackgroundGuideDialog dialog = new PrayerBackgroundGuideDialog(this);
            dialog.setOnDismissListener(d -> {
                prefs.edit()
                        .putBoolean("pr_background_guide_shown", true)
                        .apply();
            });
            dialog.show();
        }, 800);
    }

    private void checkNotificationPermissionTiming() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return;
        }

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED) {
            return;
        }

        SharedPreferences prefs = getSharedPreferences(
                "app_preferences", MODE_PRIVATE
        );

        long now = System.currentTimeMillis();

        long firstLaunch = prefs.getLong("first_launch", 0);
        int launchCount = prefs.getInt("launch_count", 0);
        boolean alreadyRequested = prefs.getBoolean(
                "notification_permission_requested", false
        );

        if (firstLaunch == 0) {
            firstLaunch = now;
        }

        launchCount++;

        prefs.edit()
                .putLong("first_launch", firstLaunch)
                .putInt("launch_count", launchCount)
                .apply();

        long daysPassed = (now - firstLaunch)
                / (1000L * 60 * 60 * 24);

        if (!alreadyRequested &&
                (launchCount >= 10 || daysPassed >= 5)) {

            prefs.edit()
                    .putBoolean(
                            "notification_permission_requested", true
                    )
                    .apply();

            requestNotificationPermission();
        }
    }
}
