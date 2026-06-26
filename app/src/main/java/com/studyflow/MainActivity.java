package com.studyflow;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.studyflow.databinding.ActivityMainBinding;
import com.studyflow.util.NotificationUtils;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private NavController navController;

    private final ActivityResultLauncher<String> permissaoNotificacao =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {});

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        configurarNavegacao();
        NotificationUtils.createNotificationChannel(this);
        solicitarPermissaoNotificacao();
    }

    private void configurarNavegacao() {
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        navController = navHostFragment.getNavController();

        AppBarConfiguration appBarConfig = new AppBarConfiguration.Builder(
                R.id.dashboardFragment,
                R.id.planosFragment,
                R.id.sessoesFragment,
                R.id.historicoFragment
        ).build();

        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfig);

        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (navController.getCurrentDestination() != null
                    && navController.getCurrentDestination().getId() == itemId) {
                return true;
            }
            NavOptions options = new NavOptions.Builder()
                    .setLaunchSingleTop(true)
                    .setPopUpTo(R.id.dashboardFragment, false)
                    .build();
            try {
                navController.navigate(itemId, null, options);
            } catch (IllegalArgumentException ignored) {}
            return true;
        });

        navController.addOnDestinationChangedListener((ctrl, destination, args) -> {
            int tabId = getTabIdParaDestino(destination.getId());
            if (tabId != -1) {
                android.view.MenuItem menuItem = binding.bottomNavigation.getMenu().findItem(tabId);
                if (menuItem != null && !menuItem.isChecked()) {
                    menuItem.setChecked(true);
                }
            }
        });
    }

    private int getTabIdParaDestino(int destId) {
        if (destId == R.id.dashboardFragment) return R.id.dashboardFragment;
        if (destId == R.id.planosFragment
                || destId == R.id.novoPlanoFragment
                || destId == R.id.detalhePlanoFragment) return R.id.planosFragment;
        if (destId == R.id.sessoesFragment
                || destId == R.id.sessaoAtivaFragment) return R.id.sessoesFragment;
        if (destId == R.id.historicoFragment
                || destId == R.id.detalheSessaoFragment) return R.id.historicoFragment;
        return -1;
    }

    private void solicitarPermissaoNotificacao() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                permissaoNotificacao.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_configuracoes) {
            navController.navigate(R.id.configuracoesFragment);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onSupportNavigateUp() {
        return navController.navigateUp() || super.onSupportNavigateUp();
    }
}
