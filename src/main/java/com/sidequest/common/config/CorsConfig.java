package com.sidequest.common.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// The React app lives in its own repo and runs on a different address (port 5173 locally),
// so the browser asks this backend first whether that address may call /api (CORS).
// Only the address in sidequest.frontend-origin is allowed, never "*".
// CORS only protects browsers: the services still check every rule themselves.
@Configuration
public class CorsConfig implements WebMvcConfigurer {

	@Value("${sidequest.frontend-origin}")
	private String[] allowedOrigins; // "a,b" in the properties becomes two entries

	@Override
	public void addCorsMappings(CorsRegistry registry) {
		registry.addMapping("/api/**")
				.allowedOrigins(allowedOrigins)
				.allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE");
	}
}
