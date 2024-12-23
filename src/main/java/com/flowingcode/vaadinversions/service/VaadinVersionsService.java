package com.flowingcode.vaadinversions.service;

import com.flowingcode.vaadinversions.SystemConfiguration;
import com.flowingcode.vaadinversions.model.MinorVersion;
import com.flowingcode.vaadinversions.model.PatchVersion;
import com.flowingcode.vaadinversions.model.VersionNumber;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class VaadinVersionsService {

  private static final Logger logger = LoggerFactory.getLogger(VaadinVersionsService.class);

  @Autowired
  private SystemConfiguration cfg;

  private static final String URL = "https://repo1.maven.org/maven2/com/vaadin/vaadin-bom/";

  private static String open(String url) throws IOException {
    String userAgent = String.format("java/%s (%s; %s; %s)",
        System.getProperty("java.vm.specification.version"), System.getProperty("java.vm.name"),
        System.getProperty("java.vm.vendor"), System.getProperty("java.vm.version"));

    HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
    conn.setRequestMethod("GET");
    conn.addRequestProperty("User-Agent", userAgent);
    return IOUtils.toString(conn.getInputStream(), "UTF-8");
  }

  public void update() throws IOException {
    logger.info("Update release metadata");

    String s = open(URL);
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
          if (cfg.getMajorVersion(v[0]) != null) {
            LocalDate releaseDate = LocalDate.parse(m.group(4));
            releases.add(new PatchVersion(new VersionNumber(v), releaseDate));
          }
        }
      }
    }

    List<MinorVersion> minors = new ArrayList<>();
    for (var vv : releases.stream()
        .collect(Collectors.groupingBy(v -> v.getVersion().getMinor())).values()) {
      minors.add(new MinorVersion(vv));
    }

    for (var vv : minors.stream()
        .collect(Collectors.groupingBy(v -> v.getLastReleaseVersion().getMajor())).values()) {
      int v = vv.get(0).getLastReleaseVersion().getMajor();
      cfg.getMajorVersion(v).setSupportedMinors(vv);
    }

  }
}
