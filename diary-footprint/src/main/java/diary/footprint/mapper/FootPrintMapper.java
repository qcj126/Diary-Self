package diary.footprint.mapper;

import diary.footprint.entity.po.FootPrintPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import diary.footprint.entity.dto.FootPrintDTO;

@Mapper
public interface FootPrintMapper {

    int insertFootPrint(FootPrintPO po);

    FootPrintPO selectFootPrint(
            @Param("clientReqId") String clientReqId,
            @Param("coupleId") Long coupleId
    );

    List<FootPrintPO> selectFootPrintByIds(
            @Param("ids") List<Long> ids,
            @Param("coupleId") Long coupleId
    );

    FootPrintPO selectFootPrintByIdAndCoupleId(FootPrintPO footPrintPO);

    int deleteFootPrintByIdsAndVersions(
            @Param("requests") List<FootPrintDTO> requests,
            @Param("coupleId") Long coupleId
    );

    int updateFootPrint(FootPrintPO footPrintPO);

    List<FootPrintPO> queryFootPrintPage(
            @Param("offset") Integer offset,
            @Param("pageSize") Integer pageSize,
            @Param("coupleId") Long coupleId
    );
}
