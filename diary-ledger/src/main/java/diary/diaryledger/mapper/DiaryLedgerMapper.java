package diary.diaryledger.mapper;

import diary.common.entity.ledger.LedgerBill;
import diary.common.entity.ledger.LedgerGroupVO;
import diary.common.entity.ledger.LedgerQuery;
import diary.common.entity.ledger.LedgerSummaryVO;
import diary.common.entity.ledger.LedgerTag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DiaryLedgerMapper {
    int insertBills(@Param("coupleId") Long coupleId, @Param("bills") List<LedgerBill> bills);
    int updateBills(@Param("coupleId") Long coupleId, @Param("bills") List<LedgerBill> bills);
    int deleteBills(@Param("coupleId") Long coupleId, @Param("ids") List<Long> ids);
    List<LedgerBill> selectByIds(@Param("coupleId") Long coupleId, @Param("ids") List<Long> ids);
    List<LedgerBill> selectPage(@Param("coupleId") Long coupleId, @Param("query") LedgerQuery query, @Param("offset") long offset);
    LedgerSummaryVO selectSummary(@Param("coupleId") Long coupleId, @Param("query") LedgerQuery query);
    List<String> selectMonths(Long coupleId);
    LedgerBill selectMax(@Param("coupleId") Long coupleId, @Param("query") LedgerQuery query);
    List<LedgerGroupVO> selectGroups(@Param("coupleId") Long coupleId, @Param("query") LedgerQuery query, @Param("group") String group);
    List<LedgerTag> selectTags(Long coupleId);
    int insertTag(@Param("coupleId") Long coupleId, @Param("tag") LedgerTag tag);
    int deleteTag(@Param("coupleId") Long coupleId, @Param("id") String id);
}
