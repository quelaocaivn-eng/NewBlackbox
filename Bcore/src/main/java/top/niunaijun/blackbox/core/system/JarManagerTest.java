package top.niunaijun.blackbox.core.system;

import android.util.Log;


public class JarManagerTest {
    private static final String TAG = "JarManagerTest";
    
    
    public static void testJarManager() {
        top.niunaijun.blackbox.utils.Slog.i(TAG, "Starting JAR Manager test");
        
        try {
            JarManager jarManager = JarManager.getInstance();
            
            
            top.niunaijun.blackbox.utils.Slog.d(TAG, "Testing async initialization");
            jarManager.initializeAsync();
            
            
            Thread.sleep(2000);
            
            
            if (!jarManager.isReady()) {
                top.niunaijun.blackbox.utils.Slog.d(TAG, "Async initialization not complete, trying sync");
                jarManager.initializeSync();
            }
            
            
            top.niunaijun.blackbox.utils.Slog.d(TAG, "Testing JAR file retrieval");
            testJarFileRetrieval(jarManager);
            
            
            top.niunaijun.blackbox.utils.Slog.d(TAG, "Testing cache statistics");
            String stats = jarManager.getCacheStats();
            top.niunaijun.blackbox.utils.Slog.i(TAG, "Cache stats: " + stats);
            
            
            top.niunaijun.blackbox.utils.Slog.d(TAG, "Testing individual JAR info");
            String emptyJarInfo = jarManager.getJarInfo("empty.jar");
            String junitJarInfo = jarManager.getJarInfo("junit.jar");
            
            top.niunaijun.blackbox.utils.Slog.i(TAG, "Empty JAR info: " + emptyJarInfo);
            top.niunaijun.blackbox.utils.Slog.i(TAG, "JUnit JAR info: " + junitJarInfo);
            
            top.niunaijun.blackbox.utils.Slog.i(TAG, "JAR Manager test completed successfully");
            
        } catch (Exception e) {
            Log.e(TAG, "JAR Manager test failed", e);
        }
    }
    
    
    private static void testJarFileRetrieval(JarManager jarManager) {
        
        if (jarManager.getEmptyJar() != null) {
            top.niunaijun.blackbox.utils.Slog.d(TAG, "Empty JAR retrieved successfully");
        } else {
            Log.w(TAG, "Empty JAR retrieval failed");
        }
        
        
        if (jarManager.getJunitJar() != null) {
            top.niunaijun.blackbox.utils.Slog.d(TAG, "JUnit JAR retrieved successfully");
        } else {
            Log.w(TAG, "JUnit JAR retrieval failed");
        }
        
        
        if (jarManager.getJarFile("empty.jar") != null) {
            top.niunaijun.blackbox.utils.Slog.d(TAG, "Generic JAR retrieval for empty.jar successful");
        } else {
            Log.w(TAG, "Generic JAR retrieval for empty.jar failed");
        }
    }
    
    
    public static void testConfiguration() {
        top.niunaijun.blackbox.utils.Slog.i(TAG, "Testing JAR configuration");
        
        
        JarConfig.JarDefinition[] jars = JarConfig.getRequiredJars();
        top.niunaijun.blackbox.utils.Slog.d(TAG, "Found " + jars.length + " JAR definitions");
        
        for (JarConfig.JarDefinition jar : jars) {
            top.niunaijun.blackbox.utils.Slog.d(TAG, "JAR: " + jar.getAssetName() + 
                      ", File: " + jar.getFileName() + 
                      ", MinSize: " + jar.getMinSize() + 
                      ", Required: " + jar.isRequired() + 
                      ", Description: " + jar.getDescription());
        }
        
        
        int bufferSize = JarConfig.getOptimalBufferSize();
        top.niunaijun.blackbox.utils.Slog.d(TAG, "Optimal buffer size: " + bufferSize + " bytes");
        
        
        boolean enableValidation = JarConfig.ENABLE_SIZE_VALIDATION;
        boolean enableHashing = JarConfig.ENABLE_FILE_HASHING;
        boolean enableAsync = JarConfig.ENABLE_ASYNC_LOADING;
        
        top.niunaijun.blackbox.utils.Slog.d(TAG, "Validation enabled: " + enableValidation);
        top.niunaijun.blackbox.utils.Slog.d(TAG, "Hashing enabled: " + enableHashing);
        top.niunaijun.blackbox.utils.Slog.d(TAG, "Async loading enabled: " + enableAsync);
    }
}
