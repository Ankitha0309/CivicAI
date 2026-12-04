package civicai.backend.com.util;

import org.springframework.stereotype.Component;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class ComplaintClassifier {

    private static final Map<String, List<String>> CATEGORIES = new LinkedHashMap<>();
    static {
        CATEGORIES.put("Roads", List.of("pothole", "road", "traffic", "footpath", "bridge"));
        CATEGORIES.put("Water", List.of("water", "leak", "pipeline", "drain", "sewage", "flood"));
        CATEGORIES.put("Electricity", List.of("power", "electric", "streetlight", "street light", "transformer"));
        CATEGORIES.put("Sanitation", List.of("garbage", "trash", "waste", "dump", "smell"));
        CATEGORIES.put("Safety", List.of("accident", "fire", "crime", "theft", "unsafe"));
    }

    private static final List<String> HIGH_PRIORITY =
            List.of("accident", "fire", "flood", "sewage", "electric shock", "live wire", "urgent");

    public String classifyCategory(String title, String description) {
        String text = ((title == null ? "" : title) + " " + (description == null ? "" : description)).toLowerCase();
        for (Map.Entry<String, List<String>> e : CATEGORIES.entrySet()) {
            for (String keyword : e.getValue()) {
                if (text.contains(keyword)) return e.getKey();
            }
        }
        return "General";
    }

    public String classifyPriority(String title, String description) {
        String text = ((title == null ? "" : title) + " " + (description == null ? "" : description)).toLowerCase();
        for (String keyword : HIGH_PRIORITY) {
            if (text.contains(keyword)) return "HIGH";
        }
        return "MEDIUM";
    }
}