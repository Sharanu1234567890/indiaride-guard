package com.indiaride.route_intelligence_service.service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.Map;

@Service
public class RouteDetector {
    private static final Logger log = LoggerFactory.getLogger(RouteDetector.class);

    public boolean detectDeviation(Map<String,Object> payload) {
        if (payload.containsKey("deviated")) {
            var v = payload.get("deviated");
            if (v instanceof Boolean) return (Boolean)v;
        }
        if (payload.containsKey("speed")) {
            try {
                double speed = Double.parseDouble(payload.get("speed").toString());
                if (speed > 100.0) {
                    log.debug("High speed flagged deviation speed={}", speed);
                    return true;
                }
            } catch (Exception ignored) {}
        }
        return false;
    }
}