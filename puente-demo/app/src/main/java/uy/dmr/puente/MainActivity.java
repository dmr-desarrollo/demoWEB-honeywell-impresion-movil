package uy.dmr.puente;

import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.Set;

/** Prototipo local: no se conecta a impresoras ni expone comandos de impresión. */
public final class MainActivity extends Activity {
    private WebView web;
    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setAllowFileAccess(false);
        web.getSettings().setAllowContentAccess(false);
        web.getSettings().setBlockNetworkLoads(true);
        web.getSettings().setAllowFileAccessFromFileURLs(false);
        web.getSettings().setAllowUniversalAccessFromFileURLs(false);
        web.addJavascriptInterface(new LocalBridge(), "DMRBridge");
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) { return true; }
            @SuppressWarnings("deprecation") @Override public boolean shouldOverrideUrlLoading(WebView view, String url) { return true; }
        });
        setContentView(web);
        try {
            java.io.InputStream in = getAssets().open("diagnostico.html");
            java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[4096]; int count;
            while ((count = in.read(buf)) != -1) bytes.write(buf, 0, count);
            in.close();
            web.loadDataWithBaseURL("https://dmr.local/", bytes.toString("UTF-8"), "text/html", "UTF-8", null);
        } catch (java.io.IOException e) { throw new IllegalStateException(e); }
    }
    public final class LocalBridge {
        @JavascriptInterface public String pairedDevices() {
            JSONObject result = new JSONObject();
            JSONArray devices = new JSONArray();
            try {
                BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
                if (adapter == null) return result.put("error", "Bluetooth no disponible en este equipo.").toString();
                if (!adapter.isEnabled()) return result.put("error", "Activa Bluetooth en Android.").toString();
                Set<BluetoothDevice> paired = adapter.getBondedDevices();
                for (BluetoothDevice device : paired) {
                    JSONObject item = new JSONObject();
                    item.put("name", device.getName() == null ? "Dispositivo sin nombre" : device.getName());
                    item.put("address", device.getAddress());
                    devices.put(item);
                }
                result.put("devices", devices);
            } catch (SecurityException e) {
                try { result.put("error", "No se concedió acceso Bluetooth."); } catch (Exception ignored) { }
            } catch (Exception e) {
                try { result.put("error", "No se pudo consultar Bluetooth."); } catch (Exception ignored) { }
            }
            return result.toString();
        }
        @JavascriptInterface public void openBluetoothSettings() {
            runOnUiThread(() -> startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS)));
        }
    }
    @Override protected void onDestroy() { if (web != null) { web.removeJavascriptInterface("DMRBridge"); web.destroy(); } super.onDestroy(); }
}
