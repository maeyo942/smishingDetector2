package com.smishing.detector.util;

/**
 * Detects potential sender ID spoofing by checking if an alphanumeric sender ID
 * attempts to impersonate a known, trusted brand.
 *
 * This helps flag messages from senders like "M_PESA" (fake) vs "MPESA" (real),
 * or "Vod4com" vs "Vodacom".
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010$\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\"\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\b\n\u0002\b\u0006\b\u00c6\u0002\u0018\u00002\u00020\u0001:\u0001\u0013B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u000e\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u0005J\u0010\u0010\u000b\u001a\u00020\f2\u0006\u0010\n\u001a\u00020\u0005H\u0002J\u0018\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u00052\u0006\u0010\u0010\u001a\u00020\u0005H\u0002J\u0010\u0010\u0011\u001a\u00020\u00052\u0006\u0010\u0012\u001a\u00020\u0005H\u0002R\u001a\u0010\u0003\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00050\u0004X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\u00050\u0007X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0014"}, d2 = {"Lcom/smishing/detector/util/SpoofDetector;", "", "()V", "normalizedBrands", "", "", "trustedBrands", "", "checkSender", "Lcom/smishing/detector/util/SpoofDetector$SpoofResult;", "sender", "isPhoneNumber", "", "levenshteinDistance", "", "s1", "s2", "normalize", "text", "SpoofResult", "app_debug"})
public final class SpoofDetector {
    @org.jetbrains.annotations.NotNull()
    private static final java.util.Set<java.lang.String> trustedBrands = null;
    @org.jetbrains.annotations.NotNull()
    private static final java.util.Map<java.lang.String, java.lang.String> normalizedBrands = null;
    @org.jetbrains.annotations.NotNull()
    public static final com.smishing.detector.util.SpoofDetector INSTANCE = null;
    
    private SpoofDetector() {
        super();
    }
    
    /**
     * Check if the sender ID appears to be spoofing a known brand.
     */
    @org.jetbrains.annotations.NotNull()
    public final com.smishing.detector.util.SpoofDetector.SpoofResult checkSender(@org.jetbrains.annotations.NotNull()
    java.lang.String sender) {
        return null;
    }
    
    private final boolean isPhoneNumber(java.lang.String sender) {
        return false;
    }
    
    private final java.lang.String normalize(java.lang.String text) {
        return null;
    }
    
    /**
     * Compute the Levenshtein edit distance between two strings.
     */
    private final int levenshteinDistance(java.lang.String s1, java.lang.String s2) {
        return 0;
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\r\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B#\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0005\u00a2\u0006\u0002\u0010\u0007J\t\u0010\f\u001a\u00020\u0003H\u00c6\u0003J\u000b\u0010\r\u001a\u0004\u0018\u00010\u0005H\u00c6\u0003J\t\u0010\u000e\u001a\u00020\u0005H\u00c6\u0003J)\u0010\u000f\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u0005H\u00c6\u0001J\u0013\u0010\u0010\u001a\u00020\u00032\b\u0010\u0011\u001a\u0004\u0018\u00010\u0001H\u00d6\u0003J\t\u0010\u0012\u001a\u00020\u0013H\u00d6\u0001J\t\u0010\u0014\u001a\u00020\u0005H\u00d6\u0001R\u0011\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0002\u0010\bR\u0013\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u00a2\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR\u0011\u0010\u0006\u001a\u00020\u0005\u00a2\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\n\u00a8\u0006\u0015"}, d2 = {"Lcom/smishing/detector/util/SpoofDetector$SpoofResult;", "", "isSuspicious", "", "matchedBrand", "", "reason", "(ZLjava/lang/String;Ljava/lang/String;)V", "()Z", "getMatchedBrand", "()Ljava/lang/String;", "getReason", "component1", "component2", "component3", "copy", "equals", "other", "hashCode", "", "toString", "app_debug"})
    public static final class SpoofResult {
        private final boolean isSuspicious = false;
        @org.jetbrains.annotations.Nullable()
        private final java.lang.String matchedBrand = null;
        @org.jetbrains.annotations.NotNull()
        private final java.lang.String reason = null;
        
        public SpoofResult(boolean isSuspicious, @org.jetbrains.annotations.Nullable()
        java.lang.String matchedBrand, @org.jetbrains.annotations.NotNull()
        java.lang.String reason) {
            super();
        }
        
        public final boolean isSuspicious() {
            return false;
        }
        
        @org.jetbrains.annotations.Nullable()
        public final java.lang.String getMatchedBrand() {
            return null;
        }
        
        @org.jetbrains.annotations.NotNull()
        public final java.lang.String getReason() {
            return null;
        }
        
        public final boolean component1() {
            return false;
        }
        
        @org.jetbrains.annotations.Nullable()
        public final java.lang.String component2() {
            return null;
        }
        
        @org.jetbrains.annotations.NotNull()
        public final java.lang.String component3() {
            return null;
        }
        
        @org.jetbrains.annotations.NotNull()
        public final com.smishing.detector.util.SpoofDetector.SpoofResult copy(boolean isSuspicious, @org.jetbrains.annotations.Nullable()
        java.lang.String matchedBrand, @org.jetbrains.annotations.NotNull()
        java.lang.String reason) {
            return null;
        }
        
        @java.lang.Override()
        public boolean equals(@org.jetbrains.annotations.Nullable()
        java.lang.Object other) {
            return false;
        }
        
        @java.lang.Override()
        public int hashCode() {
            return 0;
        }
        
        @java.lang.Override()
        @org.jetbrains.annotations.NotNull()
        public java.lang.String toString() {
            return null;
        }
    }
}