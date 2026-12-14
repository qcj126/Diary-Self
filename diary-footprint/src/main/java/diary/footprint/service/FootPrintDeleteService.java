package diary.footprint.service;

import diary.footprint.entity.vo.DeleteStatusVO;

import java.util.List;
import java.util.Map;

public interface FootPrintDeleteService {

    DeleteStatusVO deleteFootPrint(List<Map<String, String>> req);
}
