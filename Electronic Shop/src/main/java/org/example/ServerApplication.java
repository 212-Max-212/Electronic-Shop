package org.example;

import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;

public class ServerApplication {

    public static void main(String[] args) {
        new SpringApplicationBuilder(SpringConfig.class)
                .web(WebApplicationType.SERVLET)
                .run(args);
    }
}