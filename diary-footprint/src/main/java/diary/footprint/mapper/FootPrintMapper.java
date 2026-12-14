package diary.footprint.mapper;

import diary.footprint.entity.po.FootPrintPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface FootPrintMapper {

    int insertFootPrint(FootPrintPO po);

    FootPrintPO selectFootPrint(
            @Param("clientReqId") String clientReqId,
            @Param("coupleId") Long coupleId
    );

    List<FootPrintPO> selectFootPrintByIds(
            @Param("ids") List<Long> ids
    );

    int updateFootPrint(
            @Param("clientReqId") String clientReqId,
            @Param("coupleId") Long coupleId,
            @Param("updateTime") LocalDateTime updateTime,
            @Param("toPO") FootPrintPO toPO
    );

    List<FootPrintPO> queryFootPrintPage(
            @Param("offset") Integer offset,
            @Param("pageSize") Integer pageSize,
            @Param("coupleId") Long coupleId
    );
}
