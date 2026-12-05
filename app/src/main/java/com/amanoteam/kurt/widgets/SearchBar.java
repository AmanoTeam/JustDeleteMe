package com.amanoteam.kurt.widgets;

import android.app.Activity;
import android.content.Context;
import android.util.AttributeSet;
import android.view.KeyEvent;
import android.view.View;
import android.view.animation.Interpolator;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.core.view.animation.PathInterpolatorCompat;

import com.amanoteam.kurt.R;

public class SearchBar extends FrameLayout {
	
	public interface OnStateChangeListener {
		void onStateChanged(boolean open);
	}
	
	private static final Interpolator EASE_OUT_QUINT = PathInterpolatorCompat.create(0.23f, 1f, 0.32f, 1f);
	
	private EditText searchInput = null;
	private ImageView searchClose = null;
	
	private OnStateChangeListener onStateChangeListener = null;
	
	public SearchBar(final Context context, final AttributeSet attrs) {
		super(context, attrs);
	}
	
	@Override
	protected void onFinishInflate() {
		super.onFinishInflate();
		
		searchInput = findViewById(R.id.search_input);
		searchClose = findViewById(R.id.search_close);
		
		searchClose.setOnClickListener((final View view) -> close());
		
		searchInput.setOnEditorActionListener((final TextView view, final int actionId, final KeyEvent event) -> {
			if (actionId != EditorInfo.IME_ACTION_SEARCH) {
				return false;
			}
			
			hideKeyboard();
			
			return true;
		});
	}
	
	public void setOnStateChangeListener(final OnStateChangeListener listener) {
		onStateChangeListener = listener;
	}
	
	public boolean isOpen() {
		return getVisibility() == View.VISIBLE;
	}
	
	public EditText getInput() {
		return searchInput;
	}
	
	public void open() {
		if (!isOpen()) {
			setVisibility(View.VISIBLE);
			
			setAlpha(0f);
			animate()
				.alpha(1f)
				.setDuration(200)
				.setInterpolator(EASE_OUT_QUINT);
			
			searchClose.setAlpha(0f);
			searchClose.setScaleX(0.4f);
			searchClose.setScaleY(0.4f);
			searchClose.setRotation(90f);
			searchClose.animate()
				.alpha(1f)
				.scaleX(1f)
				.scaleY(1f)
				.rotation(0f)
				.setDuration(380)
				.setInterpolator(EASE_OUT_QUINT);
		}
		
		notifyStateChanged();
		
		searchInput.requestFocus();
		searchInput.post(() -> getInsetsController().show(WindowInsetsCompat.Type.ime()));
	}
	
	public void close() {
		if (searchInput.length() > 0) {
			searchInput.getText().clear();
		}
		
		hideKeyboard();
		setVisibility(View.GONE);
		notifyStateChanged();
	}
	
	private void hideKeyboard() {
		getInsetsController().hide(WindowInsetsCompat.Type.ime());
		searchInput.clearFocus();
	}
	
	private void notifyStateChanged() {
		if (onStateChangeListener != null) {
			onStateChangeListener.onStateChanged(isOpen());
		}
	}
	
	private WindowInsetsControllerCompat getInsetsController() {
		final Activity activity = (Activity) getContext();
		return WindowCompat.getInsetsController(activity.getWindow(), searchInput);
	}
	
}
