package com.smishing.detector.util;

/**
 * Resolves sender phone numbers to saved contact display names.
 * Gracefully returns null if the contact is not found or permission is denied.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u00c6\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u0018\u0010\u0005\u001a\u0004\u0018\u00010\u00042\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\u0004R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\t"}, d2 = {"Lcom/smishing/detector/util/ContactResolver;", "", "()V", "TAG", "", "resolveName", "context", "Landroid/content/Context;", "phoneNumber", "app_debug"})
public final class ContactResolver {
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String TAG = "ContactResolver";
    @org.jetbrains.annotations.NotNull()
    public static final com.smishing.detector.util.ContactResolver INSTANCE = null;
    
    private ContactResolver() {
        super();
    }
    
    /**
     * Look up a phone number in the device's contacts database.
     * @return the contact display name, or null if not found / permission denied
     */
    @org.jetbrains.annotations.Nullable()
    public final java.lang.String resolveName(@org.jetbrains.annotations.NotNull()
    android.content.Context context, @org.jetbrains.annotations.NotNull()
    java.lang.String phoneNumber) {
        return null;
    }
}