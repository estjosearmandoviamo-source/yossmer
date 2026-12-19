package com.chaski.agenda;

import android.app.KeyguardManager;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.view.WindowManager;

import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {

    @Override
    public void onCreate(Bundle savedInstanceState) {
        // El plugin propio de alarmas debe registrarse antes de arrancar la app
        registerPlugin(AlarmaPlugin.class);
        super.onCreate(savedInstanceState);
        mostrarSobreLaPantallaBloqueada();
        AlarmaReceiver.crearCanales(this);
    }

    /** Permite que la alarma se vea aunque el telefono este bloqueado. */
    private void mostrarSobreLaPantallaBloqueada() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                setShowWhenLocked(true);
                setTurnScreenOn(true);
                KeyguardManager km = (KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);
                if (km != null) km.requestDismissKeyguard(this, null);
            } else {
                getWindow().addFlags(
                        WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                                | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                                | WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD);
            }
        } catch (Exception e) {
            // Si el telefono no lo permite, la app sigue funcionando normal
        }
    }
}
