package com.amastudio.xpirlyexpirydatetracker.ui.fragment;

import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.amastudio.xpirlyexpirydatetracker.R;
import com.amastudio.xpirlyexpirydatetracker.XpirlyApplication;
import com.amastudio.xpirlyexpirydatetracker.databinding.FragmentSettingsBinding;
import com.amastudio.xpirlyexpirydatetracker.ui.about.AboutActivity;
import com.amastudio.xpirlyexpirydatetracker.ui.main.MainActivity;
import com.amastudio.xpirlyexpirydatetracker.ui.onboarding.OnboardingActivity;
import com.amastudio.xpirlyexpirydatetracker.ui.viewmodel.ItemViewModel;
import com.amastudio.xpirlyexpirydatetracker.utils.ExportImportHelper;
import com.amastudio.xpirlyexpirydatetracker.utils.LocaleHelper;
import com.amastudio.xpirlyexpirydatetracker.utils.NotificationTestHelper;
import com.amastudio.xpirlyexpirydatetracker.utils.ThemeHelper;

import java.io.File;

public class SettingsFragment extends Fragment {

    private FragmentSettingsBinding binding;
    private ItemViewModel viewModel;
    private SharedPreferences prefs;

    private static final String PREF_NAME = "app_prefs";
    private static final String KEY_NOTIFICATIONS_ENABLED = "notifications_enabled";
    private static final String KEY_NOTIFICATION_HOUR = "notification_hour";
    private static final String KEY_NOTIFICATION_MINUTE = "notification_minute";
    private static final String KEY_NOTIFICATION_FREQUENCY = "notification_frequency";

    private ActivityResultLauncher<String[]> importLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        importLauncher = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                uri -> {
                    if (uri != null) importData(uri);
                }
        );
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(ItemViewModel.class);
        prefs = requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        setupNotificationSettings();
        setupThemeSettings();
        setupLanguageSettings();
        setupDataSettings();
        setupOtherSettings();
    }

    private void setupNotificationSettings() {
        boolean enabled = prefs.getBoolean(KEY_NOTIFICATIONS_ENABLED, true);
        binding.switchNotifications.setChecked(enabled);

        binding.switchNotifications.setOnCheckedChangeListener((v, isChecked) -> {
            prefs.edit().putBoolean(KEY_NOTIFICATIONS_ENABLED, isChecked).apply();
            Toast.makeText(requireContext(), isChecked ?
                            R.string.toast_notifications_enabled : R.string.toast_notifications_disabled,
                    Toast.LENGTH_SHORT).show();
        });

        setupFrequencyButtons();
        binding.btnNotificationTime.setOnClickListener(v -> showTimePicker());
        updateNotificationTimeDisplay();

        binding.btnTestNotification.setOnClickListener(v -> {
            Toast.makeText(requireContext(), "Sending test...", Toast.LENGTH_SHORT).show();
            NotificationTestHelper.testNotificationNow(requireContext());
        });
    }

    private void setupFrequencyButtons() {
        int freq = prefs.getInt(KEY_NOTIFICATION_FREQUENCY, 1);
        highlightFrequencyButton(freq);

        binding.btnFreq1x.setOnClickListener(v -> setFrequency(1));
        binding.btnFreq2x.setOnClickListener(v -> setFrequency(2));
        binding.btnFreq3x.setOnClickListener(v -> setFrequency(3));
    }

    private void setFrequency(int freq) {
        prefs.edit().putInt(KEY_NOTIFICATION_FREQUENCY, freq).apply();
        highlightFrequencyButton(freq);
        XpirlyApplication.rescheduleNotificationWorkers(requireContext());
        Toast.makeText(requireContext(), "Notifikasi " + freq + "x per hari", Toast.LENGTH_SHORT).show();
    }

    private void highlightFrequencyButton(int freq) {
        binding.btnFreq1x.setStrokeWidth(freq == 1 ? 6 : 2);
        binding.btnFreq2x.setStrokeWidth(freq == 2 ? 6 : 2);
        binding.btnFreq3x.setStrokeWidth(freq == 3 ? 6 : 2);
    }

    private void setupThemeSettings() {
        int theme = ThemeHelper.getTheme(requireContext());
        highlightThemeButton(theme);

        binding.btnThemeLight.setOnClickListener(v -> setTheme(ThemeHelper.THEME_LIGHT));
        binding.btnThemeDark.setOnClickListener(v -> setTheme(ThemeHelper.THEME_DARK));
        binding.btnThemeAuto.setOnClickListener(v -> setTheme(ThemeHelper.THEME_AUTO));
    }

    private void setTheme(int theme) {
        ThemeHelper.saveTheme(requireContext(), theme);
        highlightThemeButton(theme);
        int msgId = theme == ThemeHelper.THEME_LIGHT ? R.string.toast_theme_light :
                theme == ThemeHelper.THEME_DARK ? R.string.toast_theme_dark :
                        R.string.toast_theme_auto;
        Toast.makeText(requireContext(), msgId, Toast.LENGTH_SHORT).show();
    }

    private void highlightThemeButton(int theme) {
        binding.btnThemeLight.setStrokeWidth(theme == ThemeHelper.THEME_LIGHT ? 6 : 2);
        binding.btnThemeDark.setStrokeWidth(theme == ThemeHelper.THEME_DARK ? 6 : 2);
        binding.btnThemeAuto.setStrokeWidth(theme == ThemeHelper.THEME_AUTO ? 6 : 2);
    }

    private void setupLanguageSettings() {
        String lang = LocaleHelper.getLanguage(requireContext());
        highlightLanguageButton(lang);

        binding.btnLanguageIndonesian.setOnClickListener(v -> setLanguage("in"));
        binding.btnLanguageEnglish.setOnClickListener(v -> setLanguage("en"));
    }

    private void setLanguage(String lang) {
        LocaleHelper.setLocale(requireContext(), lang);
        highlightLanguageButton(lang);
        restartApp();
    }

    private void highlightLanguageButton(String lang) {
        binding.btnLanguageIndonesian.setStrokeWidth(lang.equals("in") ? 6 : 2);
        binding.btnLanguageEnglish.setStrokeWidth(lang.equals("en") ? 6 : 2);
    }

    private void setupDataSettings() {
        binding.btnExportData.setOnClickListener(v -> exportData());
        binding.btnImportData.setOnClickListener(v ->
                importLauncher.launch(new String[]{"text/csv", "*/*"}));
        binding.btnDeleteAllData.setOnClickListener(v -> showDeleteConfirmation());
    }

    private void exportData() {
        new Thread(() -> {
            File file = ExportImportHelper.exportToCSV(requireContext());
            requireActivity().runOnUiThread(() -> {
                if (file != null) shareFile(file);
                else Toast.makeText(requireContext(), "Export gagal", Toast.LENGTH_SHORT).show();
            });
        }).start();
    }

    private void shareFile(File file) {
        Uri uri = FileProvider.getUriForFile(requireContext(),
                requireContext().getPackageName() + ".fileprovider", file);

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/csv");
        intent.putExtra(Intent.EXTRA_STREAM, uri);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(Intent.createChooser(intent, "Export via..."));

        Toast.makeText(requireContext(), "Exported: " + file.getName(), Toast.LENGTH_LONG).show();
    }

    private void importData(Uri uri) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Import Data")
                .setMessage("Import dari CSV? Data existing tidak dihapus.")
                .setPositiveButton("Import", (d, w) -> {
                    new Thread(() -> {
                        int count = ExportImportHelper.importFromCSV(requireContext(), uri);
                        requireActivity().runOnUiThread(() ->
                                Toast.makeText(requireContext(),
                                        count > 0 ? count + " items imported!" : "Import gagal",
                                        Toast.LENGTH_LONG).show());
                    }).start();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void setupOtherSettings() {
        binding.btnTutorial.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), OnboardingActivity.class)));

        binding.btnAbout.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AboutActivity.class)));
    }

    private void showTimePicker() {
        int h = prefs.getInt(KEY_NOTIFICATION_HOUR, 9);
        int m = prefs.getInt(KEY_NOTIFICATION_MINUTE, 0);

        new TimePickerDialog(requireContext(), (v, hour, min) -> {
            prefs.edit().putInt(KEY_NOTIFICATION_HOUR, hour)
                    .putInt(KEY_NOTIFICATION_MINUTE, min).apply();
            updateNotificationTimeDisplay();
            Toast.makeText(requireContext(), R.string.toast_notification_time_set, Toast.LENGTH_SHORT).show();
        }, h, m, true).show();
    }

    private void updateNotificationTimeDisplay() {
        int h = prefs.getInt(KEY_NOTIFICATION_HOUR, 9);
        int m = prefs.getInt(KEY_NOTIFICATION_MINUTE, 0);
        binding.btnNotificationTime.setText(String.format("⏰ %02d:%02d", h, m));
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.dialog_delete_all_data_title)
                .setMessage(R.string.dialog_delete_all_data_message)
                .setPositiveButton(R.string.dialog_confirm, (d, w) -> {
                    viewModel.deleteAllItems();
                    Toast.makeText(requireContext(), R.string.toast_all_data_deleted, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.dialog_cancel, null)
                .show();
    }

    private void restartApp() {
        Intent intent = new Intent(requireContext(), MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        requireActivity().finish();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}