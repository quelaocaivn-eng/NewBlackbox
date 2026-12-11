

package top.niunaijun.blackbox.utils;

import android.util.Log;


public final class Slog {
     public static final int LOG_ID_SYSTEM = 3;

    private Slog() {
    }

    public static int v(String tag, String msg) {
        return 0; // T&J: tắt nhật ký mức thấp cho nhẹ
    }

    public static int v(String tag, String msg, Throwable tr) {
        return 0; // T&J: tắt nhật ký mức thấp cho nhẹ
    }

    
    public static int d(String tag, String msg) {
        return 0; // T&J: tắt nhật ký mức thấp cho nhẹ
    }

    
    public static int d(String tag, String msg, Throwable tr) {
        return 0; // T&J: tắt nhật ký mức thấp cho nhẹ
    }

    
    public static int i(String tag, String msg) {
        return 0; // T&J: tắt nhật ký mức thấp cho nhẹ
    }

    public static int i(String tag, String msg, Throwable tr) {
        return 0; // T&J: tắt nhật ký mức thấp cho nhẹ
    }

    
    public static int w(String tag, String msg) {
        return Log.println(Log.WARN, tag, msg);
    }

    
    public static int w(String tag, String msg, Throwable tr) {
        return Log.println(Log.WARN, tag,
                msg + '\n' + Log.getStackTraceString(tr));
    }

    public static int w(String tag, Throwable tr) {
        return Log.println(Log.WARN, tag, Log.getStackTraceString(tr));
    }

    
    public static int e(String tag, String msg) {
        return Log.println(Log.ERROR, tag, msg);
    }

    
    public static int e(String tag, String msg, Throwable tr) {
        return Log.println(Log.ERROR, tag,
                msg + '\n' + Log.getStackTraceString(tr));
    }

    public static int println(int priority, String tag, String msg) {
        return Log.println(priority, tag, msg);
    }
}

