package io.boot.fast.services.helper;

import cn.hutool.core.io.FileUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import io.boot.fast.common.domain.geo.CaPoint;
import io.boot.fast.common.utils.GeoConverterUtil;
import io.boot.fast.common.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;

import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * @author qq
 */
@Slf4j
public class GeoHelper {

    public static List<CaPoint> parseTrace(String fileUrl) {
        return parseTrace(fileUrl, false);
    }

    public static List<CaPoint> parseTrace(String fileUrl, boolean convert2WGS84) {
        try {
            String jsonData = FileUtil.readString(new URL(fileUrl), StandardCharsets.UTF_8);
            return parseWithPoint(jsonData, convert2WGS84);
        } catch (Exception e) {
            log.error("解析服务器json文件失败，url={}", fileUrl, e);
        }
        return Collections.emptyList();
    }

    public static String MakeFenceData(List<CaPoint> points)
    {
        String fenceData = "";
        do
        {
            if(null == points || points.size() < 1) break;
            fenceData += "[";
            int index = 0;
            for(CaPoint point : points)
            {
                String strTemp = "{\"lat\":" + point.getLat()+",\"lng\":"+point.getLng()+"}";
                fenceData += strTemp;
                if(index != points.size() -1) fenceData +=",";
                index++;
            }
            fenceData += "]";
        }while(false);
        return fenceData;
    }

    public static List<List<CaPoint>> parseFence(String fileUrl) {
        return parseFence(fileUrl, false);
    }

    //add hb 20250604
    public static List<List<CaPoint>> parseFenceData(String pointsData,String fileUrl)
    {
        List<List<CaPoint>> fence = new ArrayList<>();
        do
        {
            if(null == pointsData || pointsData.isEmpty())
            {
                if(fileUrl.length() > 0)
                {
                    fence = parseFence(fileUrl);
                }
                break;
            }
            int index = pointsData.indexOf("POLYGON");
            if(-1 == index) 
            {
                index = pointsData.indexOf("Polygon ");
            }
            if(-1 == index) break;
            int residx = pointsData.indexOf("((",index);
            if(-1 == residx) break;
            int length = pointsData.length();
            String tempData = pointsData.substring(residx+2, length-1);
            if(tempData.isEmpty()) break;
            tempData = tempData.replace(", ", ",");
            //遍历坐标点
            int offset = 0;
            List<CaPoint> pointList = new ArrayList<>();
            for(int i = 0; i < tempData.length();i++)
            {
                int tempidx = offset;
                if(tempData.charAt(i) == ',')
                {
                    String tempText = tempData.substring(tempidx, i);
                    int tempidx1 = tempText.indexOf(' ');
                    if(-1 == tempidx1) continue;
                    int tempidx2 = tempText.indexOf(',');
                    String strLon = tempText.substring(tempidx2==-1 ? 0 : 1, tempidx1);
                    String strLat = tempText.substring(tempidx1+1,tempText.length());
                    Double lng = Double.parseDouble(strLon);
                    Double lat = Double.parseDouble(strLat);
                    pointList.add(new CaPoint(lng, lat));
                    offset = i;
                }
            }
            if(pointList.isEmpty()) 
            {
                fence = parseFence(fileUrl);
            }
            else
            {
                fence.add(pointList);
            }
        }while(false);
        if(fence.isEmpty())
        {
            List<CaPoint> points = parseWithPoint(pointsData,false);
            if(points.size() > 0)
            {
                fence.add(points);
            }
        }
        if(fence.isEmpty())
        {
            List<CaPoint> points = parseFenceData(pointsData);
            if(points.size() > 0)
            {
                fence.add(points);
            }
        }
        return fence;
    }

    public static List<CaPoint> parseFenceData(String strData)
    {
        List<CaPoint> pointList = new ArrayList<>();
        do
        {
            int index = strData.indexOf("[{");
            if(-1 == index || index > 3) break;
            String tempJson = "{\"points\":"+strData+"}";
            pointList = parseWithPoint(tempJson,false);
        }
        while(false);
        return pointList;
    }

    public static List<List<CaPoint>> parseFence(String fileUrl, boolean convert2WGS84) {
        List<List<CaPoint>> fence = new ArrayList<>();
        try {
            String jsonData = FileUtil.readString(new URL(fileUrl), StandardCharsets.UTF_8);
            if (jsonData.startsWith("{")) {
                List<CaPoint> points = parseWithPoint(jsonData, convert2WGS84);
                fence.add(points);
                return fence;
            }
            JSONArray jsonArray = JSON.parseArray(jsonData);
            if (Objects.isNull(jsonArray)) {
                return fence;
            }
            int size = jsonArray.size();
            for (int i = 0; i < size; i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                String geom = jsonObject.getString("geom");
                if (StringUtils.isBlank(geom)) {
                    continue;
                }
                geom = geom.replaceAll("POLYGON\\(\\(", "").replaceAll("\\)\\)", "");
                String[] points = geom.split(",");
                if (points.length == 0) {
                    continue;
                }
                List<CaPoint> pointList = new ArrayList<>();
                for (String pointStr : points) {
                    String[] point = pointStr.split(" ");
                    if (point.length != 2) {
                        continue;
                    }
                    Double lng = Double.parseDouble(point[0].trim());
                    Double lat = Double.parseDouble(point[1].trim());
                    if (convert2WGS84) {
                        Double[] doubles = GeoConverterUtil.GCJ02ToWGS84(lng, lat);
                        pointList.add(new CaPoint(doubles[0], doubles[1]));
                    } else {
                        pointList.add(new CaPoint(lng, lat));
                    }
                }
                fence.add(pointList);
            }
        } catch (Exception e) {
            log.error("解析服务器json文件失败，url={}", fileUrl, e);
        }
        return fence;
    }

    private static List<CaPoint> parseWithPoint(String data, boolean convert2WGS84) {
        List<CaPoint> trace = new ArrayList<>();
        try {
            JSONObject jsonObject = JSON.parseObject(data);
            JSONArray points = jsonObject.getJSONArray("points");
            if (Objects.isNull(points)) {
                return trace;
            }
            int size = points.size();
            for (int i = 0; i < size; i++) {
                JSONObject point = points.getJSONObject(i);
                Double lng = point.getDouble("lng");
                Double lat = point.getDouble("lat");
                if (lng == null || lat == null || lng == 0 || lat == 0) {
                    continue;
                }
                if (convert2WGS84) {
                    Double[] doubles = GeoConverterUtil.GCJ02ToWGS84(lng, lat);
                    trace.add(new CaPoint(doubles[0], doubles[1]));
                } else {
                    trace.add(new CaPoint(lng, lat));
                }
            }
        } catch (Exception e) {
            log.error("解析字符串失败", e);
        }
        return trace;
    }

    public static String GetFixHost(String oldHost)
    {
        String fileAddr = oldHost;
        do
        {
            if(null == fileAddr) break;
            int index = fileAddr.indexOf("113.204.205.26");
            if(-1 != index)
            {
                fileAddr = fileAddr.replace("113.204.205.26", "192.168.2.2");
            }
        }while(false);
        return fileAddr;
    }

}
