package com.indiaride.fraud_ml_scoring_service.controller;
//import com.indiaride.fraudml.ml.ModelLoader;
import com.indiaride.fraud_ml_scoring_service.ml.ModelLoader;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/ml")
public class MlController {
    private static final Logger log = LoggerFactory.getLogger(MlController.class);
    private final ModelLoader loader;

    public MlController(ModelLoader loader) { this.loader = loader; }

    @PostMapping("/score")
    public ResponseEntity<?> score(@RequestBody Map<String,Object> body) {
        Object feats = body.get("features");
        if (!(feats instanceof List<?>)) {
            return ResponseEntity.badRequest().body(Map.of("error","features must be array"));
        }
        var list = (List<?>)feats;
        double[] features = new double[list.size()];
        for (int i=0;i<list.size();i++) features[i] = Double.parseDouble(list.get(i).toString());
        double s = loader.score(features);
        log.info("Computed ML score={} for driverId={}", s, body.get("driverId"));
        return ResponseEntity.ok(Map.of("score", s));
    }
}