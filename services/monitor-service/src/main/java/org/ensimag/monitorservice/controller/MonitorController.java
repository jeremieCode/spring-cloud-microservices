package org.ensimag.monitorservice.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@CrossOrigin("*")
public class MonitorController {

    private static final Logger logger = LoggerFactory.getLogger(MonitorController.class);

    @Autowired
    private DiscoveryClient discoveryClient;

    @GetMapping("/")
    public Map<String, Object> home() {
        logger.info(">>> [MONITOR] Page d'accueil appelée");
        return Map.of(
            "message", "Monitor Service is running",
            "endpoints", Map.of(
                "services", "/services",
                "health", "/actuator/health",
                "metrics", "/actuator/metrics"
            )
        );
    }

    @GetMapping("/services")
    public Map<String, Object> getServices() {
        logger.info(">>> [MONITOR] Récupération des services depuis Eureka");
        
        try {
            List<String> services = discoveryClient.getServices();
            logger.info(">>> [MONITOR] Nombre de services trouvés: {}", services.size());
            logger.info(">>> [MONITOR] Services: {}", services);
            
            Map<String, List<Map<String, String>>> serviceInstances = new HashMap<>();
            
            for (String service : services) {
                List<ServiceInstance> instances = discoveryClient.getInstances(service);
                logger.info(">>> [MONITOR] Service '{}' a {} instance(s)", service, instances.size());
                
                List<Map<String, String>> instanceDetails = instances.stream()
                    .map(instance -> {
                        Map<String, String> details = new HashMap<>();
                        details.put("uri", instance.getUri().toString());
                        details.put("host", instance.getHost());
                        details.put("port", String.valueOf(instance.getPort()));
                        details.put("instanceId", instance.getInstanceId());
                        return details;
                    })
                    .collect(Collectors.toList());
                
                serviceInstances.put(service, instanceDetails);
            }
            
            return Map.of(
                "totalServices", services.size(),
                "services", serviceInstances,
                "timestamp", System.currentTimeMillis()
            );
            
        } catch (Exception e) {
            logger.error(">>> [MONITOR] Erreur lors de la récupération des services", e);
            return Map.of(
                "error", e.getMessage(),
                "totalServices", 0,
                "services", Map.of()
            );
        }
    }
}