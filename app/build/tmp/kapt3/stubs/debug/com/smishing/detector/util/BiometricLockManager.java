package com.smishing.detector.util;

/**
 * Manages biometric / device-credential app lock functionality.
 * Uses AndroidX Biometric API — falls back to PIN/pattern if no fingerprint hardware.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00006\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u00c6\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J*\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\n2\f\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\b0\f2\f\u0010\r\u001a\b\u0012\u0004\u0012\u00020\b0\fJ\u000e\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u0011J\u000e\u0010\u0012\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u0011J\u0016\u0010\u0013\u001a\u00020\b2\u0006\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0014\u001a\u00020\u000fR\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0015"}, d2 = {"Lcom/smishing/detector/util/BiometricLockManager;", "", "()V", "KEY_BIOMETRIC_ENABLED", "", "PREFS", "TAG", "authenticate", "", "activity", "Landroidx/fragment/app/FragmentActivity;", "onSuccess", "Lkotlin/Function0;", "onFailure", "isAvailable", "", "context", "Landroid/content/Context;", "isEnabled", "setEnabled", "enabled", "app_debug"})
public final class BiometricLockManager {
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String TAG = "BiometricLock";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String PREFS = "smishing_prefs";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_BIOMETRIC_ENABLED = "biometric_lock_enabled";
    @org.jetbrains.annotations.NotNull()
    public static final com.smishing.detector.util.BiometricLockManager INSTANCE = null;
    
    private BiometricLockManager() {
        super();
    }
    
    /**
     * Check if biometric lock is enabled in settings.
     */
    public final boolean isEnabled(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
        return false;
    }
    
    /**
     * Enable or disable biometric lock.
     */
    public final void setEnabled(@org.jetbrains.annotations.NotNull()
    android.content.Context context, boolean enabled) {
    }
    
    /**
     * Check whether the device supports biometric or device-credential authentication.
     */
    public final boolean isAvailable(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
        return false;
    }
    
    /**
     * Show the biometric/credential prompt.
     * @param activity The calling FragmentActivity
     * @param onSuccess Called when authentication succeeds
     * @param onFailure Called when authentication fails or is cancelled
     */
    public final void authenticate(@org.jetbrains.annotations.NotNull()
    androidx.fragment.app.FragmentActivity activity, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function0<kotlin.Unit> onSuccess, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function0<kotlin.Unit> onFailure) {
    }
}