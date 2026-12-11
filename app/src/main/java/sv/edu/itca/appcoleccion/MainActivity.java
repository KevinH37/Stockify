package sv.edu.itca.appcoleccion;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import android.app.Activity;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;

import sv.edu.itca.appcoleccion.ui.collection.CollectionFragment;
import sv.edu.itca.appcoleccion.ui.consolas.ConsolaFormActivity;
import sv.edu.itca.appcoleccion.ui.consoles.ConsolesFragment;
import sv.edu.itca.appcoleccion.ui.games.GamesFragment;
import sv.edu.itca.appcoleccion.ui.profile.ProfileFragment;

public class MainActivity extends AppCompatActivity {
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private FloatingActionButton fabMain;

    // DAOs para contar items
    private sv.edu.itca.appcoleccion.database.dao.VideojuegoDAO videojuegoDAO;
    private sv.edu.itca.appcoleccion.database.dao.ConsolaDAO consolaDAO;
    private sv.edu.itca.appcoleccion.database.dao.MonedaDAO monedaDAO;

    private final ActivityResultLauncher<Intent> addItemLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    // Recarga los badges cuando se añade/edita un item desde el bottom sheet
                    updateNavCounts();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Configurar Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Inicializar vistas
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);

        // Inicializar DAOs
        videojuegoDAO = new sv.edu.itca.appcoleccion.database.dao.VideojuegoDAO(this);
        consolaDAO = new sv.edu.itca.appcoleccion.database.dao.ConsolaDAO(this);
        monedaDAO = new sv.edu.itca.appcoleccion.database.dao.MonedaDAO(this);

        // Configurar el toggle del drawer
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Configurar el manejo del botón de retroceso
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    if (isEnabled()) {
                        setEnabled(false);
                        MainActivity.super.onBackPressed();
                    }
                }
            }
        });

        // Configurar navegación
        setupNavigation();

        // Mostrar el fragmento inicial
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.nav_host_fragment_content_main, new CollectionFragment())
                    .commit();
            if (navigationView != null) navigationView.setCheckedItem(R.id.nav_collection);

            // Establecer título inicial
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle(R.string.menu_collection);
            }
        }

        // Conectar el FAB inferior
        fabMain = findViewById(R.id.fab_add_main);
        if (fabMain != null) {
            fabMain.setOnClickListener(v -> showAddSheet());
        }

        // Actualizar badges al iniciar
        updateNavCounts();
    }

    public void showMainFab(boolean show) {
        if (fabMain == null) return;
        fabMain.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private void setupNavigation() {
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_logout) {
                Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(MainActivity.this, sv.edu.itca.appcoleccion.ui.auth.LoginActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
                return true;
            }

            Fragment selectedFragment = null;
            String title = getString(R.string.app_name);

            if (id == R.id.nav_collection) {
                selectedFragment = new CollectionFragment();
                title = getString(R.string.menu_collection);
                showMainFab(true);
            } else if (id == R.id.nav_games) {
                selectedFragment = new GamesFragment();
                title = getString(R.string.menu_games);
                showMainFab(false);
            } else if (id == R.id.nav_consoles) {
                selectedFragment = new ConsolesFragment();
                title = getString(R.string.menu_consoles);
                showMainFab(false);
            } else if (id == R.id.nav_coins) {
                selectedFragment = new sv.edu.itca.appcoleccion.ui.coins.CoinsFragment();
                title = getString(R.string.menu_coins);
                showMainFab(false);
            } else if (id == R.id.nav_profile) {
                selectedFragment = new ProfileFragment();
                title = getString(R.string.menu_profile);
                showMainFab(false);
            }

            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.nav_host_fragment_content_main, selectedFragment)
                        .commit();

                // Actualizar título
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setTitle(title);
                }
            }

            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });
    }

    private void showAddSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(MainActivity.this);
        View sheet = getLayoutInflater().inflate(R.layout.bottom_sheet_add_item, null, false);
        dialog.setContentView(sheet);

        View btnAddGame = sheet.findViewById(R.id.option_add_videojuego);
        View btnAddConsole = sheet.findViewById(R.id.option_add_consola);
        View btnAddCoin = sheet.findViewById(R.id.option_add_moneda);

        if (btnAddGame != null) {
            btnAddGame.setOnClickListener(x -> {
                Intent i = new Intent(MainActivity.this, sv.edu.itca.appcoleccion.VideojuegoFormActivity.class);
                addItemLauncher.launch(i);
                dialog.dismiss();
            });
        }

        if (btnAddConsole != null) {
            btnAddConsole.setOnClickListener(x -> {
                Intent i = new Intent(MainActivity.this, sv.edu.itca.appcoleccion.ui.consolas.ConsolaFormActivity.class);
                addItemLauncher.launch(i);
                dialog.dismiss();
            });
        }
        if (btnAddCoin != null) {
            btnAddCoin.setOnClickListener(x -> {
                Intent i = new Intent(MainActivity.this, sv.edu.itca.appcoleccion.ui.coins.MonedaFormActivity.class);
                addItemLauncher.launch(i);
                dialog.dismiss();
            });
        }

        dialog.show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            getOnBackPressedDispatcher().onBackPressed();
        }
        return true;
    }

    // ---------- NUEVO: actualizar badges en el NavigationView ----------
    @Override
    protected void onResume() {
        super.onResume();
        updateNavCounts();
    }

    /**
     * Actualiza los contadores (badges) de Videojuegos, Consolas y Monedas.
     * Corre la consulta en un hilo separado y actualiza UI en runOnUiThread.
     */
    private void updateNavCounts() {
        if (navigationView == null) return;

        new Thread(() -> {
            int gamesCount = 0;
            int consolesCount = 0;
            int coinsCount = 0;

            try {
                videojuegoDAO.open();
                java.util.List<?> games = videojuegoDAO.obtenerTodosLosVideojuegos();
                if (games != null) gamesCount = games.size();
                videojuegoDAO.close();
            } catch (Exception e) {
                android.util.Log.e("MainActivity", "Error counting games", e);
            }

            try {
                consolaDAO.open();
                java.util.List<?> cons = consolaDAO.obtenerTodasLasConsolas();
                if (cons != null) consolesCount = cons.size();
                consolaDAO.close();
            } catch (Exception e) {
                android.util.Log.e("MainActivity", "Error counting consoles", e);
            }

            try {
                monedaDAO.open();
                java.util.List<?> coins = monedaDAO.obtenerTodasLasMonedas();
                if (coins != null) coinsCount = coins.size();
                monedaDAO.close();
            } catch (Exception e) {
                android.util.Log.e("MainActivity", "Error counting coins", e);
            }

            // Copias finales para la lambda (solución al error)
            final int finalGames = gamesCount;
            final int finalConsoles = consolesCount;
            final int finalCoins = coinsCount;

            runOnUiThread(() -> {
                MenuItem itemGames = navigationView.getMenu().findItem(R.id.nav_games);
                MenuItem itemConsoles = navigationView.getMenu().findItem(R.id.nav_consoles);
                MenuItem itemCoins = navigationView.getMenu().findItem(R.id.nav_coins);

                setMenuItemBadge(itemGames, finalGames);
                setMenuItemBadge(itemConsoles, finalConsoles);
                setMenuItemBadge(itemCoins, finalCoins);
            });
        }).start();
    }

    private void setMenuItemBadge(MenuItem item, int count) {
        if (item == null) return;

        if (count <= 0) {
            // quitar actionView si no hay items
            item.setActionView(null);
            return;
        }

        try {
            LayoutInflater inflater = LayoutInflater.from(this);
            View v = inflater.inflate(R.layout.menu_count_badge, null, false);
            TextView tv = v.findViewById(R.id.tvMenuCount);
            if (tv != null) {
                tv.setText(String.valueOf(count));
                item.setActionView(tv);
            } else {
                // fallback: agregar el número al título si algo falla
                item.setActionView(null);
                item.setTitle(item.getTitle() + " (" + count + ")");
            }
        } catch (Exception e) {
            android.util.Log.e("MainActivity", "Error setting menu badge", e);
            item.setActionView(null);
        }
    }
    // -------------------------------------------------------------------
}
