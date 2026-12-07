package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.example.myapplication.adapter.CategoryPagerAdapter;
import com.example.myapplication.data.PreferenceManager;
import com.example.myapplication.ui.CategoryFragment;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ViewPager2 viewPager;
    private TabLayout tabLayout;
    private FloatingActionButton fabAdd;
    private PreferenceManager prefManager;

    private static final String[] TAB_TITLES = {
            "Domov",
            "Igralci",
            "Turnirji"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        prefManager = new PreferenceManager(this);
        if (prefManager.isDarkMode()) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        viewPager = findViewById(R.id.view_pager);
        tabLayout = findViewById(R.id.tab_layout);
        fabAdd = findViewById(R.id.fab_add);

        // Navigation Drawer Toggle (Hamburger Icon)
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.app_name, R.string.app_name
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(this);

        // ViewPager2 & TabLayout setup
        CategoryPagerAdapter pagerAdapter = new CategoryPagerAdapter(this);
        viewPager.setAdapter(pagerAdapter);

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            tab.setText(TAB_TITLES[position]);
        }).attach();

        // Sync navigation drawer check status when page changes
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                switch (position) {
                    case 0:
                        navigationView.setCheckedItem(R.id.nav_home);
                        break;
                    case 1:
                        navigationView.setCheckedItem(R.id.nav_players);
                        break;
                    case 2:
                        navigationView.setCheckedItem(R.id.nav_tournaments);
                        break;
                }
            }
        });

        // FAB to Add new item
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, FormActivity.class);
            startActivity(intent);
        });
    }

    public void selectTab(int position) {
        if (position >= 0 && position < TAB_TITLES.length) {
            viewPager.setCurrentItem(position, true);
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_home) {
            viewPager.setCurrentItem(0, true);
        } else if (id == R.id.nav_players) {
            viewPager.setCurrentItem(1, true);
        } else if (id == R.id.nav_tournaments) {
            viewPager.setCurrentItem(2, true);
        } else if (id == R.id.nav_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
        } else if (id == R.id.nav_share) {
            shareApp();
        } else if (id == R.id.nav_about) {
            showAboutDialog();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.options_menu, menu);

        MenuItem searchItem = menu.findItem(R.id.action_search);
        if (searchItem != null) {
            SearchView searchView = (SearchView) searchItem.getActionView();
            if (searchView != null) {
                searchView.setQueryHint(getString(R.string.search_hint));
                searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                    @Override
                    public boolean onQueryTextSubmit(String query) {
                        filterCurrentFragment(query);
                        return true;
                    }

                    @Override
                    public boolean onQueryTextChange(String newText) {
                        filterCurrentFragment(newText);
                        return true;
                    }
                });
            }
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_add) {
            startActivity(new Intent(this, FormActivity.class));
            return true;
        } else if (id == R.id.action_toggle_view) {
            toggleCurrentFragmentView();
            return true;
        } else if (id == R.id.action_sort_name_asc) {
            sortCurrentFragment("name_asc");
            return true;
        } else if (id == R.id.action_sort_name_desc) {
            sortCurrentFragment("name_desc");
            return true;
        } else if (id == R.id.action_sort_rating) {
            sortCurrentFragment("rating");
            return true;
        } else if (id == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        } else if (id == R.id.action_about) {
            showAboutDialog();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private Fragment getCurrentFragment() {
        int currentPos = viewPager.getCurrentItem();
        return getSupportFragmentManager().findFragmentByTag("f" + currentPos);
    }

    private void filterCurrentFragment(String query) {
        Fragment current = getCurrentFragment();
        if (current instanceof CategoryFragment) {
            ((CategoryFragment) current).filterAndSortData(query, prefManager.getSortOrder());
        }
    }

    private void sortCurrentFragment(String sortOrder) {
        prefManager.setSortOrder(sortOrder);
        Fragment current = getCurrentFragment();
        if (current instanceof CategoryFragment) {
            ((CategoryFragment) current).filterAndSortData("", sortOrder);
        }
        Toast.makeText(this, "Razvrščeno!", Toast.LENGTH_SHORT).show();
    }

    private void toggleCurrentFragmentView() {
        Fragment current = getCurrentFragment();
        if (current instanceof CategoryFragment) {
            ((CategoryFragment) current).toggleViewMode();
        }
    }

    private void shareApp() {
        Intent sendIntent = new Intent(Intent.ACTION_SEND);
        sendIntent.setType("text/plain");
        sendIntent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.app_name));
        sendIntent.putExtra(Intent.EXTRA_TEXT, "Preizkusite aplikacijo Odbojka Master za spremljanje odbojkarskih vsebin!");
        startActivity(Intent.createChooser(sendIntent, "Deli aplikacijo"));
    }

    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.about_dialog_title)
                .setMessage(R.string.about_dialog_message)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}