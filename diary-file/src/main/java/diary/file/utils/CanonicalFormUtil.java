package diary.file.utils;

import diary.file.entity.model.ImageObjectKey;
import diary.file.mq.event.ImageCleanEvent;
import diary.file.mq.event.ImageUploadedEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class CanonicalFormUtil {
    public static Map<String, Object> canonicalUploadedEventForm(ImageUploadedEvent uploadedEvent) {
        Map<String, Object> value = new TreeMap<>();
        value.put("eventId", uploadedEvent.getEventId());
        value.put("schemaVersion", uploadedEvent.getSchemaVersion());
        value.put("eventType", uploadedEvent.getEventType());
        value.put("imageId", uploadedEvent.getImageId());
        value.put("objectKey", uploadedEvent.getObjectKey());
        value.put("originalName", uploadedEvent.getOriginalName());
        value.put("occurredTime", uploadedEvent.getOccurredTime());
        return value;
    }

    public static Map<String, Object> canonicalImageCleanPayloadForm(ImageCleanEvent payload) {
        Map<String, Object> value = new TreeMap<>();
        value.put("eventId", payload.getEventId());
        value.put("eventType", payload.getEventType());
        value.put("schemaVersion", payload.getSchemaVersion());

        List<Map<String, Object>> maps = new ArrayList<>();
        for (ImageObjectKey imageInfo : payload.getImageInfos()) {
            Map<String, Object> map = new HashMap<>();
            map.put("imageId", imageInfo.imageId());
            map.put("objectKey", imageInfo.objectKey());
            maps.add(map);
        }

        value.put("imageInfos", maps);
        return value;
    }
}
