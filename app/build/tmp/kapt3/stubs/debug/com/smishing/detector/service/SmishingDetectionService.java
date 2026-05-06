package com.smishing.detector.service;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000n\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\n\u0018\u0000 02\u00020\u0001:\u00010B\u0005\u00a2\u0006\u0002\u0010\u0002J\b\u0010\t\u001a\u00020\nH\u0002J\b\u0010\u000b\u001a\u00020\fH\u0002J\u0010\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u0010H\u0002J\u0016\u0010\u0011\u001a\u00020\f2\u0006\u0010\u0012\u001a\u00020\u0013H\u0082@\u00a2\u0006\u0002\u0010\u0014J\b\u0010\u0015\u001a\u00020\u0016H\u0002J8\u0010\u0017\u001a\u00020\f2\u0006\u0010\u0018\u001a\u00020\u00192\u0006\u0010\u001a\u001a\u00020\u00192\u0006\u0010\u001b\u001a\u00020\u001c2\u0006\u0010\u001d\u001a\u00020\u00102\u0006\u0010\u001e\u001a\u00020\u00192\u0006\u0010\u001f\u001a\u00020 H\u0002J \u0010!\u001a\u00020\f2\u0006\u0010\u0018\u001a\u00020\u00192\u0006\u0010\u001d\u001a\u00020\u00102\u0006\u0010\u001e\u001a\u00020\u0019H\u0002J@\u0010\"\u001a\u00020\f2\u0006\u0010\u0018\u001a\u00020\u00192\u0006\u0010\u001a\u001a\u00020\u00192\u0006\u0010\u001b\u001a\u00020\u001c2\u0006\u0010\u001d\u001a\u00020\u00102\u0006\u0010\u001e\u001a\u00020\u00192\u0006\u0010#\u001a\u00020\u00192\u0006\u0010\u001f\u001a\u00020 H\u0002J\u0014\u0010$\u001a\u0004\u0018\u00010%2\b\u0010&\u001a\u0004\u0018\u00010\'H\u0016J\b\u0010(\u001a\u00020\fH\u0016J\b\u0010)\u001a\u00020\fH\u0016J\"\u0010*\u001a\u00020\u00102\b\u0010&\u001a\u0004\u0018\u00010\'2\u0006\u0010+\u001a\u00020\u00102\u0006\u0010,\u001a\u00020\u0010H\u0016J\u001e\u0010-\u001a\u00020\f2\u0006\u0010\u0018\u001a\u00020\u00192\u0006\u0010.\u001a\u00020\u0019H\u0082@\u00a2\u0006\u0002\u0010/R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u00061"}, d2 = {"Lcom/smishing/detector/service/SmishingDetectionService;", "Landroid/app/Service;", "()V", "classifier", "Lcom/smishing/detector/model/SmishingClassifier;", "notifCounter", "Ljava/util/concurrent/atomic/AtomicInteger;", "serviceScope", "Lkotlinx/coroutines/CoroutineScope;", "buildFgNotification", "Landroid/app/Notification;", "createChannels", "", "detailPendingIntent", "Landroid/app/PendingIntent;", "msgId", "", "handleAutoDelete", "db", "Lcom/smishing/detector/data/AppDatabase;", "(Lcom/smishing/detector/data/AppDatabase;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "notificationManager", "Landroid/app/NotificationManager;", "notifyQuarantined", "sender", "", "body", "conf", "", "id", "langFlag", "spoofResult", "Lcom/smishing/detector/util/SpoofDetector$SpoofResult;", "notifySafe", "notifyScam", "langName", "onBind", "Landroid/os/IBinder;", "intent", "Landroid/content/Intent;", "onCreate", "onDestroy", "onStartCommand", "flags", "startId", "processSms", "message", "(Ljava/lang/String;Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "Companion", "app_debug"})
public final class SmishingDetectionService extends android.app.Service {
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.CoroutineScope serviceScope = null;
    private com.smishing.detector.model.SmishingClassifier classifier;
    @org.jetbrains.annotations.NotNull()
    private final java.util.concurrent.atomic.AtomicInteger notifCounter = null;
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String TAG = "SmishingService";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String CHANNEL_FOREGROUND = "smishing_fg";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String CHANNEL_ALERTS = "smishing_alerts";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String CHANNEL_QUARANTINE = "smishing_quarantine";
    public static final int NOTIF_FG_ID = 1001;
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String PREFS = "smishing_prefs";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String KEY_AUTO_QUARANTINE = "auto_quarantine";
    private static final float QUARANTINE_THRESHOLD = 0.9F;
    @org.jetbrains.annotations.NotNull()
    public static final com.smishing.detector.service.SmishingDetectionService.Companion Companion = null;
    
    public SmishingDetectionService() {
        super();
    }
    
    @java.lang.Override()
    public void onCreate() {
    }
    
    @java.lang.Override()
    public int onStartCommand(@org.jetbrains.annotations.Nullable()
    android.content.Intent intent, int flags, int startId) {
        return 0;
    }
    
    private final java.lang.Object processSms(java.lang.String sender, java.lang.String message, kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    private final java.lang.Object handleAutoDelete(com.smishing.detector.data.AppDatabase db, kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    private final void notifyQuarantined(java.lang.String sender, java.lang.String body, float conf, int id, java.lang.String langFlag, com.smishing.detector.util.SpoofDetector.SpoofResult spoofResult) {
    }
    
    private final void notifyScam(java.lang.String sender, java.lang.String body, float conf, int id, java.lang.String langFlag, java.lang.String langName, com.smishing.detector.util.SpoofDetector.SpoofResult spoofResult) {
    }
    
    private final void notifySafe(java.lang.String sender, int id, java.lang.String langFlag) {
    }
    
    private final android.app.PendingIntent detailPendingIntent(int msgId) {
        return null;
    }
    
    private final android.app.Notification buildFgNotification() {
        return null;
    }
    
    private final void createChannels() {
    }
    
    private final android.app.NotificationManager notificationManager() {
        return null;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.Nullable()
    public android.os.IBinder onBind(@org.jetbrains.annotations.Nullable()
    android.content.Intent intent) {
        return null;
    }
    
    @java.lang.Override()
    public void onDestroy() {
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u000e"}, d2 = {"Lcom/smishing/detector/service/SmishingDetectionService$Companion;", "", "()V", "CHANNEL_ALERTS", "", "CHANNEL_FOREGROUND", "CHANNEL_QUARANTINE", "KEY_AUTO_QUARANTINE", "NOTIF_FG_ID", "", "PREFS", "QUARANTINE_THRESHOLD", "", "TAG", "app_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
    }
}