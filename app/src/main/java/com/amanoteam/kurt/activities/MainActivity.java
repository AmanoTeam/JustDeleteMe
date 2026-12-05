package com.amanoteam.kurt.activities;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.SharedPreferences.OnSharedPreferenceChangeListener;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.OnBackPressedDispatcher;
import androidx.appcompat.app.AppCompatActivity;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.NavDestination;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import androidx.preference.PreferenceManager;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.behavior.HideViewOnScrollBehavior;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import com.amanoteam.kurt.R;
import com.amanoteam.kurt.databinding.ActivityMainBinding;
import com.amanoteam.kurt.models.KurtViewModel;
import com.amanoteam.kurt.utilities.PackageUtils;
import com.amanoteam.kurt.widgets.SearchBar;

public class MainActivity extends AppCompatActivity {
	
	private NavController navController = null;
	private KurtViewModel viewModel = null;
	
	OnBackPressedDispatcher onBackPressedDispatcher = null;
	
	private AppBarLayout appBarLayout = null;
	private BottomNavigationView bottomNavigationView = null;
	
	private SearchBar searchBar = null;
	
	private int currentDestinationId = View.NO_ID;
	
	private final OnBackPressedCallback closeSearchCallback = new OnBackPressedCallback(false) {
		@Override
		public void handleOnBackPressed() {
			searchBar.close();
		}
	};
	
	private OnSharedPreferenceChangeListener onSharedPreferenceChangeListener = (final SharedPreferences settings, final String key) -> {
		if (key.equals("appTheme")) {
			final String appTheme = settings.getString("appTheme", "follow_system");
			PackageUtils.setAppTheme(appTheme);
		}
	};
	
	@Override
	protected void onCreate(final Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		
		final ActivityMainBinding binding = ActivityMainBinding.inflate(getLayoutInflater());
		setContentView(binding.getRoot());
		
		final View fragmentContainer = findViewById(R.id.fragment_container_view);
		
		bottomNavigationView = binding.bottomNavigation;
		
		final CoordinatorLayout.LayoutParams bottomNavigationLayout = (CoordinatorLayout.LayoutParams) bottomNavigationView.getLayoutParams();
		
		@SuppressWarnings("unchecked")
		final HideViewOnScrollBehavior<BottomNavigationView> bottomNavigationBehavior = (HideViewOnScrollBehavior<BottomNavigationView>) bottomNavigationLayout.getBehavior();
		
		appBarLayout = findViewById(R.id.main_appbar);
		
		final MaterialToolbar toolbar = findViewById(R.id.main_toolbar);
		setSupportActionBar(toolbar);
		
		final SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(this);
		preferences.registerOnSharedPreferenceChangeListener(onSharedPreferenceChangeListener);
		
		viewModel = (
			new ViewModelProvider(this)
				.get(KurtViewModel.class)
		);
		
		viewModel.websiteEntriesFragment = null;
		
		final InputMethodManager inputMethodManager = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
		
		searchBar = binding.searchField;
		
		searchBar.setOnStateChangeListener((final boolean open) -> {
			closeSearchCallback.setEnabled(open);
			invalidateOptionsMenu();
		});
		
		onBackPressedDispatcher = getOnBackPressedDispatcher();
		onBackPressedDispatcher.addCallback(this, closeSearchCallback);
		
		final AppBarConfiguration appBarConfiguration = new AppBarConfiguration.Builder(
			R.id.navigation_website_entries, R.id.navigation_settings)
			.build();
		navController = Navigation.findNavController(this, R.id.fragment_container_view);
		NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
		NavigationUI.setupWithNavController(binding.bottomNavigation, navController);
		
		navController.addOnDestinationChangedListener((final NavController controller, final NavDestination destination, final Bundle arguments) -> {
			appBarLayout.setExpanded(true, true);
			bottomNavigationBehavior.slideIn(bottomNavigationView, true);
			
			currentDestinationId = destination.getId();
			
			if (currentDestinationId == R.id.navigation_website_entries) {
				appBarLayout.setLiftOnScrollTargetViewId(R.id.website_entries);
			} else {
				appBarLayout.setLiftOnScrollTargetViewId(View.NO_ID);
				
				if (searchBar.isOpen()) {
					searchBar.close();
				}
			}
			
			invalidateOptionsMenu();
			
			final View view = getCurrentFocus();
			
			if (view == null) {
				return;
			}
			
			final IBinder windowToken = view.getWindowToken();
			inputMethodManager.hideSoftInputFromWindow(windowToken, 0);
			view.clearFocus();
		});
		
		final Window window = getWindow();
		window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
		
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
			final WindowManager.LayoutParams params = window.getAttributes();
			params.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
			window.setAttributes(params);
		}
		
		WindowCompat.setDecorFitsSystemWindows(window, false);
		
		ViewCompat.setOnApplyWindowInsetsListener(toolbar, (final View view, final WindowInsetsCompat insets) -> {
			final Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
			final boolean imeVisible = insets.isVisible(WindowInsetsCompat.Type.ime());
			
			bottomNavigationView.setVisibility((imeVisible) ? View.GONE : View.VISIBLE);
			
			if (toolbar.getPaddingTop() == systemBars.top) {
				return insets;
			}
			
			toolbar.setPaddingRelative(
				systemBars.left,
				systemBars.top,
				systemBars.right,
				toolbar.getPaddingBottom()
			);
			
			return insets;
		});
		
		ViewCompat.setOnApplyWindowInsetsListener(fragmentContainer, (final View view, final WindowInsetsCompat insets) -> {
			final Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
			
			view.setPadding(
				view.getPaddingLeft(),
				view.getPaddingTop(),
				view.getPaddingRight(),
				systemBars.bottom
			);
			
			return insets;
			
		});
	}
	
	@Override
	public void onDestroy() {
		final SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(this);
		preferences.unregisterOnSharedPreferenceChangeListener(onSharedPreferenceChangeListener);
		
		super.onDestroy();
	}
	
	@Override
	public boolean onCreateOptionsMenu(final Menu menu) {
		getMenuInflater().inflate(R.menu.main_toolbar_menu, menu);
		return true;
	}
	
	@Override
	public boolean onPrepareOptionsMenu(final Menu menu) {
		final MenuItem searchItem = menu.findItem(R.id.action_search);
		searchItem.setVisible(currentDestinationId == R.id.navigation_website_entries && !searchBar.isOpen());
		
		return super.onPrepareOptionsMenu(menu);
	}
	
	@Override
	public boolean onOptionsItemSelected(final MenuItem item) {
		if (item.getItemId() == R.id.action_search) {
			appBarLayout.setExpanded(true, true);
			searchBar.open();
			return true;
		}
		
		return super.onOptionsItemSelected(item);
	}
	
	public EditText getSearchInput() {
		return searchBar.getInput();
	}
	
	@Override
	public boolean onSupportNavigateUp() {
		return navController.navigateUp();
	}
	
	public AppBarLayout getAppBarLayout() {
		return appBarLayout;
	}
	
	public BottomNavigationView getBottomNavigation() {
		return bottomNavigationView;
	}
	
}
