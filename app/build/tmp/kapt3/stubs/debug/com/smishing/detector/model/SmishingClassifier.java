package com.smishing.detector.model;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000H\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0006\n\u0002\b\u0004\u0018\u0000 \u001c2\u00020\u0001:\u0001\u001cB\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u0010\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\fH\u0002J,\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\f0\u000f2\f\u0010\u0010\u001a\b\u0012\u0004\u0012\u00020\f0\u000f2\u0006\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u0012H\u0002J\u0006\u0010\u0014\u001a\u00020\u0006J\u000e\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\fJ\u0010\u0010\u0018\u001a\u00020\u00192\u0006\u0010\u001a\u001a\u00020\u0019H\u0002J\u0016\u0010\u001b\u001a\b\u0012\u0004\u0012\u00020\f0\u000f2\u0006\u0010\r\u001a\u00020\fH\u0002R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001e\u0010\u0007\u001a\u00020\u00062\u0006\u0010\u0005\u001a\u00020\u0006@BX\u0086\u000e\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u0010\u0010\t\u001a\u0004\u0018\u00010\nX\u0082\u000e\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u001d"}, d2 = {"Lcom/smishing/detector/model/SmishingClassifier;", "", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "<set-?>", "", "isLoaded", "()Z", "modelData", "Lcom/smishing/detector/model/ModelData;", "cleanText", "", "text", "extractNgrams", "", "tokens", "minN", "", "maxN", "load", "predict", "Lcom/smishing/detector/model/PredictionResult;", "smsText", "sigmoid", "", "x", "tokenize", "Companion", "app_debug"})
public final class SmishingClassifier {
    @org.jetbrains.annotations.NotNull()
    private final android.content.Context context = null;
    @org.jetbrains.annotations.Nullable()
    private com.smishing.detector.model.ModelData modelData;
    private boolean isLoaded = false;
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String TAG = "SmishingClassifier";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String MODEL_FILE = "smishing_model.json";
    private static final float SCAM_THRESHOLD = 0.5F;
    @org.jetbrains.annotations.NotNull()
    public static final com.smishing.detector.model.SmishingClassifier.Companion Companion = null;
    
    public SmishingClassifier(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
        super();
    }
    
    public final boolean isLoaded() {
        return false;
    }
    
    public final boolean load() {
        return false;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final com.smishing.detector.model.PredictionResult predict(@org.jetbrains.annotations.NotNull()
    java.lang.String smsText) {
        return null;
    }
    
    private final java.lang.String cleanText(java.lang.String text) {
        return null;
    }
    
    private final java.util.List<java.lang.String> tokenize(java.lang.String text) {
        return null;
    }
    
    private final java.util.List<java.lang.String> extractNgrams(java.util.List<java.lang.String> tokens, int minN, int maxN) {
        return null;
    }
    
    private final double sigmoid(double x) {
        return 0.0;
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\b"}, d2 = {"Lcom/smishing/detector/model/SmishingClassifier$Companion;", "", "()V", "MODEL_FILE", "", "SCAM_THRESHOLD", "", "TAG", "app_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
    }
}