package diary.file.service;

import diary.common.entity.file.dto.ImageReferenceBindDTO;

public interface ImageReferenceService {
    int bind(ImageReferenceBindDTO request, Long userId);

    int unbind(ImageReferenceBindDTO request, Long user);
}
