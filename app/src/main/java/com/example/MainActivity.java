package com.example;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.NestedScrollView;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.data.LinkHistoryEntity;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final String STATE_DIRECT_LINK = "state_direct_link";

    private NestedScrollView scrollContainer;
    private EditText etDriveLink;
    private TextView tvError;
    private TextView tvDirectLink;
    private MaterialButton btnPaste;
    private MaterialButton btnCreateLink;
    private MaterialButton btnCopy;
    private View dividerHistory;
    private TextView tvHistoryTitle;
    private MaterialButton btnClearHistory;
    private TextView tvHistoryEmpty;
    private RecyclerView rvHistory;

    private LinkHistoryViewModel historyViewModel;
    private LinkHistoryAdapter historyAdapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        int statusBarColor = ContextCompat.getColor(this, R.color.color_primary_dark);
        EdgeToEdge.enable(this, SystemBarStyle.dark(statusBarColor));

        setContentView(R.layout.activity_main);
        setupWindowInsets();
        bindViews();
        setupToolbar();
        setupHistoryList();
        setupListeners();

        if (savedInstanceState != null) {
            String savedDirectLink = savedInstanceState.getString(STATE_DIRECT_LINK, "");
            tvDirectLink.setText(savedDirectLink);
        } else {
            handleShareIntent(getIntent());
        }
    }

    @Override
    protected void onNewIntent(@NonNull Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleShareIntent(intent);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (tvDirectLink != null) {
            outState.putString(STATE_DIRECT_LINK, tvDirectLink.getText().toString());
        }
    }

    private void setupWindowInsets() {
        View appBarContainer = findViewById(R.id.app_bar_container);
        View scrollView = findViewById(R.id.scroll_container);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.root_container), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime());

            appBarContainer.setPadding(
                    systemBars.left,
                    systemBars.top,
                    systemBars.right,
                    0
            );

            int bottomPadding = Math.max(systemBars.bottom, imeInsets.bottom);
            scrollView.setPadding(
                    systemBars.left,
                    0,
                    systemBars.right,
                    bottomPadding
            );
            return insets;
        });
    }

    private void bindViews() {
        scrollContainer = findViewById(R.id.scroll_container);
        etDriveLink = findViewById(R.id.et_drive_link);
        tvError = findViewById(R.id.tv_error);
        tvDirectLink = findViewById(R.id.tv_direct_link);
        btnPaste = findViewById(R.id.btn_paste);
        btnCreateLink = findViewById(R.id.btn_create_link);
        btnCopy = findViewById(R.id.btn_copy);
        dividerHistory = findViewById(R.id.divider_history);
        tvHistoryTitle = findViewById(R.id.tv_history_title);
        btnClearHistory = findViewById(R.id.btn_clear_history);
        tvHistoryEmpty = findViewById(R.id.tv_history_empty);
        rvHistory = findViewById(R.id.rv_history);
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.action_clear) {
                clearCurrentFields();
                return true;
            } else if (itemId == R.id.action_history) {
                scrollToHistorySection();
                return true;
            }
            return false;
        });
    }

    private void setupHistoryList() {
        historyViewModel = new ViewModelProvider(this).get(LinkHistoryViewModel.class);
        historyAdapter = new LinkHistoryAdapter(new LinkHistoryAdapter.OnHistoryItemListener() {
            @Override
            public void onItemSelected(@NonNull LinkHistoryEntity item) {
                etDriveLink.setText(item.originalLink);
                etDriveLink.setSelection(item.originalLink.length());
                tvDirectLink.setText(item.directLink);
                hideError();
                scrollContainer.smoothScrollTo(0, 0);
                showToast(R.string.msg_history_loaded);
            }

            @Override
            public void onCopyClicked(@NonNull LinkHistoryEntity item) {
                copyTextToClipboard(item.directLink);
            }

            @Override
            public void onDeleteClicked(@NonNull LinkHistoryEntity item) {
                historyViewModel.deleteLink(item.id);
                showToast(R.string.msg_history_deleted);
            }
        });

        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        rvHistory.setAdapter(historyAdapter);

        historyViewModel.getRecentLinks().observe(this, this::renderHistory);
    }

    private void renderHistory(@Nullable List<LinkHistoryEntity> historyItems) {
        int count = historyItems != null ? historyItems.size() : 0;
        historyAdapter.submitList(historyItems);

        if (count == 0) {
            tvHistoryTitle.setText(R.string.history_title);
            btnClearHistory.setVisibility(View.GONE);
            tvHistoryEmpty.setVisibility(View.VISIBLE);
            rvHistory.setVisibility(View.GONE);
        } else {
            tvHistoryTitle.setText(getString(R.string.history_title_count, count));
            btnClearHistory.setVisibility(View.VISIBLE);
            tvHistoryEmpty.setVisibility(View.GONE);
            rvHistory.setVisibility(View.VISIBLE);
        }
    }

    private void setupListeners() {
        btnPaste.setOnClickListener(v -> pasteFromClipboard());
        btnCreateLink.setOnClickListener(v -> createDirectLink(true));
        btnCopy.setOnClickListener(v -> copyDirectLinkToClipboard());
        btnClearHistory.setOnClickListener(v -> confirmClearHistory());

        etDriveLink.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // No action needed
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                hideError();
            }

            @Override
            public void afterTextChanged(Editable s) {
                // No action needed
            }
        });
    }

    private void handleShareIntent(@Nullable Intent intent) {
        if (intent == null) {
            return;
        }
        if (Intent.ACTION_SEND.equals(intent.getAction()) && "text/plain".equals(intent.getType())) {
            String sharedText = intent.getStringExtra(Intent.EXTRA_TEXT);
            if (sharedText != null && !sharedText.trim().isEmpty()) {
                etDriveLink.setText(sharedText.trim());
                etDriveLink.setSelection(etDriveLink.getText().length());
                createDirectLink(false);
            }
        }
    }

    private void pasteFromClipboard() {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard == null || !clipboard.hasPrimaryClip()) {
            showToast(R.string.msg_clipboard_empty);
            return;
        }

        ClipData clipData = clipboard.getPrimaryClip();
        if (clipData == null || clipData.getItemCount() == 0) {
            showToast(R.string.msg_clipboard_empty);
            return;
        }

        CharSequence pastedChars = clipData.getItemAt(0).coerceToText(this);
        String pastedText = pastedChars != null ? pastedChars.toString().trim() : "";
        if (pastedText.isEmpty()) {
            showToast(R.string.msg_clipboard_empty);
            return;
        }

        etDriveLink.setText(pastedText);
        etDriveLink.setSelection(pastedText.length());
        hideError();
        showToast(R.string.msg_pasted);
    }

    private boolean createDirectLink(boolean showFeedbackToast) {
        hideKeyboard();
        String rawLink = etDriveLink.getText().toString();
        DriveLinkConverter.Result result = DriveLinkConverter.convert(rawLink);

        if (result.isSuccess() && result.getDirectLink() != null && result.getFileId() != null) {
            hideError();
            tvDirectLink.setText(result.getDirectLink());
            historyViewModel.saveLink(result.getFileId(), rawLink, result.getDirectLink());
            if (showFeedbackToast) {
                showToast(R.string.msg_link_created);
            }
            return true;
        }

        tvDirectLink.setText("");
        int errorMessageRes;
        switch (result.getErrorType()) {
            case EMPTY:
                errorMessageRes = R.string.err_empty_link;
                break;
            case FOLDER_NOT_SUPPORTED:
                errorMessageRes = R.string.err_folder_link;
                break;
            default:
                errorMessageRes = R.string.err_invalid_link;
                break;
        }
        showError(errorMessageRes);
        return false;
    }

    private void copyDirectLinkToClipboard() {
        String directLink = tvDirectLink.getText().toString().trim();
        if (directLink.isEmpty()) {
            String currentInput = etDriveLink.getText().toString().trim();
            if (!currentInput.isEmpty() && createDirectLink(false)) {
                directLink = tvDirectLink.getText().toString().trim();
            }
        }

        if (directLink.isEmpty()) {
            showToast(R.string.msg_nothing_to_copy);
            return;
        }

        copyTextToClipboard(directLink);
    }

    private void copyTextToClipboard(@NonNull String text) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            ClipData clip = ClipData.newPlainText(
                    getString(R.string.clip_label_direct_link),
                    text
            );
            clipboard.setPrimaryClip(clip);
            showToast(R.string.msg_copied);
        }
    }

    private void confirmClearHistory() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.history_clear_dialog_title)
                .setMessage(R.string.history_clear_dialog_message)
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_delete_all, (dialog, which) -> {
                    historyViewModel.clearAllHistory();
                    showToast(R.string.msg_history_cleared);
                })
                .show();
    }

    private void scrollToHistorySection() {
        hideKeyboard();
        scrollContainer.post(() -> scrollContainer.smoothScrollTo(0, dividerHistory.getTop()));
    }

    private void clearCurrentFields() {
        etDriveLink.setText("");
        tvDirectLink.setText("");
        hideError();
        showToast(R.string.msg_cleared);
    }

    private void showError(int messageResId) {
        tvError.setText(messageResId);
        tvError.setVisibility(View.VISIBLE);
    }

    private void hideError() {
        if (tvError.getVisibility() != View.GONE) {
            tvError.setVisibility(View.GONE);
            tvError.setText("");
        }
    }

    private void hideKeyboard() {
        View currentFocus = getCurrentFocus();
        if (currentFocus != null) {
            InputMethodManager imm =
                    (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(currentFocus.getWindowToken(), 0);
            }
        }
    }

    private void showToast(int messageResId) {
        Toast.makeText(this, messageResId, Toast.LENGTH_SHORT).show();
    }
}
