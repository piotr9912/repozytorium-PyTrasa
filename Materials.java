package pl.piotr.pytrasa;

import android.content.Context;
import android.net.Uri;
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader;
import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.text.PDFTextStripper;
import java.io.*;
import java.net.*;
import org.json.JSONObject;

class Materials {
  static byte[] read(InputStream in, int max) throws Exception {
    try (InputStream s = in;
        ByteArrayOutputStream o = new ByteArrayOutputStream()) {
      byte[] b = new byte[8192];
      int n;
      while ((n = s.read(b)) != -1) {
        if (o.size() + n > max) throw new IOException("Przekroczony limit rozmiaru");
        o.write(b, 0, n);
      }
      return o.toByteArray();
    }
  }

  static String pdf(Context c, Uri uri, int page) throws Exception {
    PDFBoxResourceLoader.init(c);
    try (PDDocument doc =
        PDDocument.load(read(c.getContentResolver().openInputStream(uri), 16000000))) {
      if (doc.isEncrypted() || page < 1 || page > doc.getNumberOfPages()) throw new IOException();
      PDFTextStripper t = new PDFTextStripper();
      t.setStartPage(page);
      t.setEndPage(Math.min(page + 9, doc.getNumberOfPages()));
      return t.getText(doc).replaceAll("(?<![.!?])\\r?\\n", " ");
    }
  }

  static String github(String input) throws Exception {
    String s = input.trim().replaceFirst("^https://github.com/", "").replaceFirst("/$", "");
    String[] parts = s.split("/", 3);
    if (parts.length < 2
        || !s.matches("[a-zA-Z0-9._-]+/[a-zA-Z0-9._-]+(/[a-zA-Z0-9._/-]+)?")
        || s.contains("..")) throw new IOException();
    String path =
        "/repos/"
            + parts[0]
            + "/"
            + parts[1]
            + (parts.length == 2 ? "/readme" : "/contents/" + parts[2]);
    HttpURLConnection c =
        (HttpURLConnection) new URL("https://api.github.com" + path).openConnection();
    try {
      c.setInstanceFollowRedirects(false);
      c.setConnectTimeout(12000);
      c.setReadTimeout(18000);
      c.setRequestProperty("Accept", "application/vnd.github.raw+json");
      c.setRequestProperty("User-Agent", "PyTrasa");
      String text = new String(read(c.getInputStream(), 500000), "UTF-8");
      if (text.contains("\u0000")) throw new IOException();
      return text;
    } finally {
      c.disconnect();
    }
  }

  static String tutor(String url, String token, String prompt) throws Exception {
    if (!url.startsWith("https://") || token.startsWith("sk-") || token.length() < 24)
      throw new IOException();
    HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
    try {
      c.setInstanceFollowRedirects(false);
      c.setConnectTimeout(10000);
      c.setReadTimeout(45000);
      c.setRequestMethod("POST");
      c.setDoOutput(true);
      c.setRequestProperty("Authorization", "Bearer " + token);
      c.setRequestProperty("Content-Type", "application/json");
      try (OutputStream o = c.getOutputStream()) {
        o.write(new JSONObject().put("question", prompt).toString().getBytes("UTF-8"));
      }
      return new JSONObject(new String(read(c.getInputStream(), 64000), "UTF-8"))
          .getString("answer");
    } finally {
      c.disconnect();
    }
  }
}
