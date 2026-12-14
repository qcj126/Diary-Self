package diary.footprint.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeleteStatusVO {
    // 已删除的数据列表
    private List<String> successSiteNameList;

    // 此次未能删除的数据列表
    private List<String> failSiteNameList;

    // 状态文字信息
    private String msg;
}
