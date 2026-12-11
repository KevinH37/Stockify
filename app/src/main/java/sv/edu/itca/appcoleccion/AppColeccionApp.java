package sv.edu.itca.appcoleccion;

import android.app.Application;

public class AppColeccionApp extends Application {
    private static AppColeccionApp instance;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
    }

    public static AppColeccionApp getInstance() {
        return instance;
    }
}
