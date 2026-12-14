package diary.file.enums;

import lombok.Getter;

@Getter
public enum ImageBoundStatusEnum {
    BOUND("图片已绑定"),
    READY_UNBOUND("图片可访问，但还未绑定");

    private final String description;

    ImageBoundStatusEnum (String description) {
        this.description = description;
    }
}
