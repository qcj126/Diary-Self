package diary.file.service.queryurlservice;

public interface ImageReferenceQueryService {
    boolean checkDeleteAllowed(Long imageId, String businessType, Long businessId, Long userId);
}
