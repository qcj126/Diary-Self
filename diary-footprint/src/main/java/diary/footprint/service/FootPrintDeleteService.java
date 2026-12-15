package diary.footprint.service;

import diary.footprint.entity.vo.DeleteStatusVO;
import diary.footprint.entity.dto.FootPrintDTO;

import java.util.List;

public interface FootPrintDeleteService {

    DeleteStatusVO deleteFootPrint(List<FootPrintDTO> requests);
}
