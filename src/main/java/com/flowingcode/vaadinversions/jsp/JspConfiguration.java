package com.flowingcode.vaadinversions.jsp;

import jakarta.servlet.ServletRegistration;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.apache.tomcat.util.descriptor.web.ServletDef;
import org.apache.tomcat.util.descriptor.web.WebXml;
import org.apache.tomcat.util.descriptor.web.WebXmlParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.servlet.ServletContextInitializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.xml.sax.InputSource;

@Configuration
@ConditionalOnProperty(name = "precompiled-jsp", matchIfMissing = true, havingValue = "true")
public class JspConfiguration  {

  private final static Logger logger = LoggerFactory.getLogger(JspConfiguration.class);

  @Value("classpath:META-INF/jsp-web.xml")
  private Resource jspWebXml;

  @Bean
  public ServletContextInitializer registerPreCompiledJsps() throws IOException {
    String content = jspWebXml.getContentAsString(StandardCharsets.UTF_8);
    String fragment = "<web-fragment>" + content + "</web-fragment>";

    return servletContext -> {
      WebXmlParser parser = new WebXmlParser(false, false, true);
      try (InputStream is = jspWebXml.getInputStream()) {
        WebXml webXml = new WebXml();
        InputSource input = new InputSource(new ByteArrayInputStream(fragment.getBytes()));
        boolean success = parser.parseWebXml(input, webXml, true);
        if (!success) {
          throw new RuntimeException("Error parsing " + jspWebXml);
        }
        for (ServletDef def : webXml.getServlets().values()) {
          logger.info("Registering precompiled JSP: {} = {} -> {}", def.getServletName(),
              def.getServletClass());
          ServletRegistration.Dynamic reg =
              servletContext.addServlet(def.getServletName(), def.getServletClass());
          reg.setLoadOnStartup(99);
        }

        for (Map.Entry<String, String> mapping : webXml.getServletMappings().entrySet()) {
          logger.info("Mapping servlet: {} -> {}", mapping.getValue(), mapping.getKey());
          servletContext.getServletRegistration(mapping.getValue()).addMapping(mapping.getKey());
        }
      } catch (IOException e) {
        throw new RuntimeException("Error registering precompiled JSPs", e);
      }
    };
  }

}
