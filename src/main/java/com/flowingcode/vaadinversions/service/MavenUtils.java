package com.flowingcode.vaadinversions.service;

import com.flowingcode.vaadinversions.model.PatchVersion;
import com.flowingcode.vaadinversions.model.VersionNumber;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.apache.commons.io.IOUtils;

class MavenUtils {

  static List<PatchVersion> parseReleases(String s) {
    var pattern = Pattern.compile(">(\\d+)\\.(\\d+)\\.(\\d+)/</a>\\s+(\\S+)");

    List<PatchVersion> releases = new ArrayList<>();
    for (String line : s.split("\n")) {
      if (line.startsWith("<a ")) {
        var m = pattern.matcher(line);
        if (m.find()) {
          int v[] = new int[3];
          for (int i = 0; i < 3; i++) {
            v[i] = Integer.parseInt(m.group(i + 1));
          }
          LocalDate releaseDate = LocalDate.parse(m.group(4));
          releases.add(new PatchVersion(new VersionNumber(v), releaseDate));
        }
      }
    }
    return releases;
  }

  static String open(String url) throws IOException {
    String userAgent = String.format("java/%s (%s; %s; %s)",
        System.getProperty("java.vm.specification.version"), System.getProperty("java.vm.name"),
        System.getProperty("java.vm.vendor"), System.getProperty("java.vm.version"));

    HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
    conn.setRequestMethod("GET");
    conn.addRequestProperty("User-Agent", userAgent);
    return IOUtils.toString(conn.getInputStream(), "UTF-8");
  }

}
