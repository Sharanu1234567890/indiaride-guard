package com.indiaride.fraud_ml_scoring_service.ml;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;
import java.io.File;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.List;

@Component
public class ModelLoader {
    private static final Logger log = LoggerFactory.getLogger(ModelLoader.class);
    private List<Double> coeffs = List.of(0.1,0.2,0.3,0.4);

    @PostConstruct
    public void init() {
        try {
            File f = new File("model/fraud-model.pkl");
            if (f.exists()) {
                var txt = Files.readString(f.toPath()).trim();
                if (!txt.isBlank()) {
                    coeffs = Arrays.stream(txt.split("[,\\s]+")).map(Double::parseDouble).toList();
                }
            } else {
                log.warn("Model file not found; using default coefficients");
            }
            log.info("Loaded ML model coeffs size={}", coeffs.size());
        } catch (Exception e) {
            log.error("Failed load model, using defaults", e);
        }
    }

    public double score(double[] features) {
        double sum = 0.0;
        for (int i=0;i<Math.min(features.length, coeffs.size());i++) {
            sum += features[i] * coeffs.get(i);
        }
        double s = 1.0 / (1.0 + Math.exp(-sum)); // sigmoid -> [0,1]
        return Math.max(0.0, Math.min(1.0, s));
    }
}