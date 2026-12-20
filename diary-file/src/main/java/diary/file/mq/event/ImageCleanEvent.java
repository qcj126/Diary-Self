package diary.file.mq.event;

import diary.file.entity.model.ImageObjectKey;
import lombok.Data;

import java.util.List;

@Data
public class ImageCleanEvent {
    private List<ImageObjectKey> imageInfos;
    private String eventType;
    private Integer schemaVersion;
    private String eventId;
}
