package diary.record.util;

import diary.record.entity.dto.RecordDTO;

import java.util.Map;
import java.util.TreeMap;

public class CanonicalFormUtil {
    public static Map<String, Object> canonicalRecordForm(RecordDTO dto) {
        Map<String, Object> value = new TreeMap<>();

        value.put("coupleId", dto.getCoupleId());
        value.put("address", dto.getAddress());
        value.put("cityName", dto.getCityName());
        value.put("description", dto.getDescription());
        value.put("moodIndex", dto.getMoodIndex());
        value.put("eventTime", dto.getEventTime());
        return value;
    }
}
