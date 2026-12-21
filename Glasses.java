package pl.piotr.pytrasa;

import android.app.Activity;
import android.content.Intent;
import android.os.*;
import com.rokid.cxr.link.*;
import com.rokid.cxr.link.callbacks.*;
import com.rokid.cxr.link.utils.CxrDefs;
import com.rokid.sprite.aiapp.externalapp.auth.*;
import org.json.*;

class Glasses implements ICXRLinkCbk, ICustomViewCbk {
  static Glasses instance;
  static String state = "Rozłączono";
  static Runnable observer;
  final Handler h = new Handler(Looper.getMainLooper());
  CXRLink link;
  boolean open, opening, bt, connected;
  String last = "PyTrasa 1.0", sent = "";

  static void status(String s) {
    state = s;
    if (observer != null) observer.run();
  }

  static void auth(Activity a) {
    try {
      if (!AuthorizationHelper.INSTANCE.isRokidAppInstalled(a)) {
        status("Zainstaluj aplikację Rokid AI i sparuj okulary.");
        return;
      }
      AuthorizationHelper.INSTANCE.requestAuthorization(a, 37);
    } catch (Exception | LinkageError e) {
      status("Nie udało się otworzyć autoryzacji Rokid.");
    }
  }

  static void login(Activity a, int code, Intent data) {
    close();
    try {
      AuthResult r = AuthorizationHelper.INSTANCE.parseAuthorizationResult(code, data);
      if (!(r instanceof AuthResult.AuthSuccess)) {
        status("Brak zgody Rokid.");
        return;
      }
      Glasses g = instance = new Glasses();
      g.link = new CXRLink(a.getApplicationContext());
      g.link.configCXRSession(new CxrDefs.CXRSession(CxrDefs.CXRSessionType.CUSTOMVIEW));
      g.link.setCXRLinkCbk(g);
      g.link.setCXRCustomViewCbk(g);
      status("Łączenie…");
      if (!g.link.connect(((AuthResult.AuthSuccess) r).getToken())) {
        close();
        status("Rokid odrzucił połączenie.");
      }
    } catch (Exception | LinkageError e) {
      close();
      status("Sprawdź wersję Rokid AI i zgodność okularów.");
    }
  }

  static void close() {
    Glasses g = instance;
    instance = null;
    if (g != null && g.link != null)
      try {
        if (g.open) g.link.customViewClose();
        g.link.disconnect();
      } catch (Exception | LinkageError ignored) {
      }
    status("Rozłączono");
  }

  static void show(String s) {
    if (instance != null) {
      instance.last = s;
      instance.push();
    }
  }

  void push() {
    if (instance != this || !bt || !connected || opening) return;
    try {
      String text = JSONObject.quote(last);
      boolean ok;
      if (!open) {
        opening = true;
        ok =
            link.customViewOpen(
                "{\"type\":\"LinearLayout\",\"props\":{\"id\":\"root\",\"orientation\":\"vertical\",\"layout_width\":\"match_parent\",\"layout_height\":\"match_parent\"},\"children\":[{\"type\":\"TextView\",\"props\":{\"id\":\"lesson\",\"layout_width\":\"match_parent\",\"layout_height\":\"wrap_content\",\"textSize\":22,\"textColor\":\"#00FF00\",\"text\":"
                    + text
                    + "}}]}");
      } else
        ok =
            link.customViewUpdate(
                "{\"updateList\":[{\"id\":\"lesson\",\"props\":{\"text\":" + text + "}}]}");
      if (ok) sent = last;
      else {
        opening = false;
        status("Widok niedostępny. Spróbuj powiadomień.");
      }
    } catch (Exception | LinkageError e) {
      opening = false;
      status("Błąd przesyłania widoku.");
    }
  }

  void post(Runnable r) {
    h.post(
        () -> {
          if (this == instance) r.run();
        });
  }

  public void onCXRLConnected(boolean yes) {
    post(
        () -> {
          connected = yes;
          try {
            bt = yes && link.isGlassBtConnected();
          } catch (Exception e) {
            bt = false;
          }
          if (!bt) open = opening = false;
          status(yes ? "Usługa Rokid • oczekiwanie na okulary" : "Brak połączenia z Rokid");
          push();
        });
  }

  public void onGlassBtConnected(boolean yes) {
    post(
        () -> {
          bt = yes;
          if (!yes) {
            open = opening = false;
            status("Brak Bluetooth");
          } else push();
        });
  }

  public void onGlassAiAssistStart() {}

  public void onGlassAiAssistStop() {}

  public void onCustomViewOpened() {
    post(
        () -> {
          opening = false;
          open = true;
          status("Ekran Rokid aktywny");
          if (!sent.equals(last)) push();
        });
  }

  public void onCustomViewUpdated() {}

  public void onCustomViewIconsSent() {}

  public void onCustomViewClosed() {
    post(
        () -> {
          open = opening = false;
          status("Widok zamknięty");
        });
  }

  public void onCustomViewError(int c, String s) {
    post(
        () -> {
          open = opening = false;
          status("Błąd Rokid " + c);
        });
  }
}
