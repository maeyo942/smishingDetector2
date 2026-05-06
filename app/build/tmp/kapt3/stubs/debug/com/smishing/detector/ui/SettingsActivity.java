package com.smishing.detector.ui;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000<\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\u0018\u0000 \u00152\u00020\u0001:\u0001\u0015B\u0005\u00a2\u0006\u0002\u0010\u0002J\u0012\u0010\u0005\u001a\u00020\u00062\b\u0010\u0007\u001a\u0004\u0018\u00010\bH\u0014J\u0010\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\fH\u0016J\b\u0010\r\u001a\u00020\u0006H\u0002J\b\u0010\u000e\u001a\u00020\u0006H\u0002J\u0010\u0010\u000f\u001a\u00020\u00062\u0006\u0010\u0010\u001a\u00020\u0011H\u0002J\u0010\u0010\u0012\u001a\u00020\u00062\u0006\u0010\u0013\u001a\u00020\u0014H\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082.\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0016"}, d2 = {"Lcom/smishing/detector/ui/SettingsActivity;", "Landroidx/appcompat/app/AppCompatActivity;", "()V", "binding", "Lcom/smishing/detector/databinding/ActivitySettingsBinding;", "onCreate", "", "savedInstanceState", "Landroid/os/Bundle;", "onOptionsItemSelected", "", "item", "Landroid/view/MenuItem;", "showAutoDeleteDialog", "showDarkModeDialog", "updateAutoDeleteLabel", "value", "", "updateDarkModeLabel", "mode", "", "Companion", "app_debug"})
public final class SettingsActivity extends androidx.appcompat.app.AppCompatActivity {
    private com.smishing.detector.databinding.ActivitySettingsBinding binding;
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String PREFS = "smishing_prefs";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_PROTECTION = "protection_enabled";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_AUTOSTART = "autostart_enabled";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_THREAT_ALERTS = "threat_alerts";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_SAFE_ALERTS = "safe_alerts";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_DARK_MODE = "dark_mode";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_AUTO_QUARANTINE = "auto_quarantine";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_AUTO_DELETE = "auto_delete_days";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_BIOMETRIC = "biometric_lock_enabled";
    @org.jetbrains.annotations.NotNull()
    public static final com.smishing.detector.ui.SettingsActivity.Companion Companion = null;
    
    public SettingsActivity() {
        super();
    }
    
    @java.lang.Override()
    protected void onCreate(@org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
    }
    
    private final void showDarkModeDialog() {
    }
    
    private final void showAutoDeleteDialog() {
    }
    
    private final void updateDarkModeLabel(int mode) {
    }
    
    private final void updateAutoDeleteLabel(java.lang.String value) {
    }
    
    @java.lang.Override()
    public boolean onOptionsItemSelected(@org.jetbrains.annotations.NotNull()
    android.view.MenuItem item) {
        return false;
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\t\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\r"}, d2 = {"Lcom/smishing/detector/ui/SettingsActivity$Companion;", "", "()V", "KEY_AUTOSTART", "", "KEY_AUTO_DELETE", "KEY_AUTO_QUARANTINE", "KEY_BIOMETRIC", "KEY_DARK_MODE", "KEY_PROTECTION", "KEY_SAFE_ALERTS", "KEY_THREAT_ALERTS", "PREFS", "app_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
    }
}