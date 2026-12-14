package diary.footprint.util;

import diary.footprint.entity.dto.FootPrintDTO;

import java.util.Map;
import java.util.TreeMap;

public class CanonicalFormUtil {
    public static Map<String, Object> canonicalFootPrintForm(FootPrintDTO dto) {
        Map<String, Object> value = new TreeMap<>();
        // 情侣关系id
        value.put("coupleId", dto.getCoupleId());

        // 地点名称
        value.put("siteName", dto.getSiteName());

        // 详细地址
        value.put("address", dto.getAddress());

        // 经度
        value.put("longitude", dto.getLongitude());

        // 纬度
        value.put("latitude", dto.getLatitude());

        // 省份
        value.put("provinceName", dto.getProvinceName());

        // 城市
        value.put("cityName", dto.getCityName());

        // 到访日期
        value.put("visitTime", dto.getVisitTime());

        // 图片id
        value.put("imageId", dto.getImageId());
        return value;
    }
}