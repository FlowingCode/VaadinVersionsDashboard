package com.flowingcode.vaadinversions.service;

import com.flowingcode.vaadinversions.SystemConfiguration;
import com.flowingcode.vaadinversions.model.MinorVersion;
import com.flowingcode.vaadinversions.model.PatchVersion;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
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

  public void update() throws IOException {
    logger.info("Update release metadata");

    List<PatchVersion> releases = MavenUtils.parseReleases(MavenUtils.open(URL));
    releases.removeIf(r -> cfg.getMajorVersion(r.getVersion().getMajor()) == null);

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
