package io.boot.fast.common.domain.geo;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.CoordinateList;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.awt.geom.Area;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.geom.Point2D;



public class ConvexHull {
    
    //计算多边形的面积
    private static double earthRadiusMeters = 6371006.0;
    private static double EQUATOR_RADIUS = 6378173.0;
    private static double metersPerDegress = 2.0 * Math.PI * earthRadiusMeters / 360.0;
    private static double radiansPerDegree = Math.PI / 180.0;
    //private static double degreesPerRadian = 180.0 / Math.PI;
    
    private static double STURN32_TO_DEGREE(int lng)
    {
        double templng = (180.0 *(lng) / (1L << 31));
        return templng;
    }
    private static int DEGREE_TO_STURN32(double lng)
    {
        int templng = (int)((lng) * (1L << 31) / 180.0);
        return templng;
    }
    //凸包算法计算顶点
    public List<CaPoint> getConvexHull(List<CaPoint> points)
    {
        //1.安装X排序
        points.sort(Comparator.comparingDouble(p->p.getLng()));
        //2.计算上半部分和下半部分
        List<CaPoint> lower = new ArrayList<>();
        for(CaPoint p : points)
        {
            while(lower.size() >= 2 && cross(lower.get(lower.size() - 2), lower.get(lower.size() -1 ), p) <= 0)
            {
                lower.remove(lower.size() - 1);
            }
            lower.add(p);
        }
        return lower;
    }
    private double cross(CaPoint o, CaPoint a, CaPoint b)
    {
        return (a.getLng() - o.getLng()) *( b.getLat() * o.getLat()) - (a.getLat()-o.getLat()) * (b.getLng() - o.getLng()); 
    }
    //计算多边形的面积1
    public static double planarPolygonAreaMeters(List<CaPoint> points)
    {
        double area = 0.0;
        do
        {
            if(points.isEmpty()) break;
            for(int i = 0; i < points.size(); i++)
            {
                int j=(i+1) % points.size();
                CaPoint p1 = points.get(i);
                double xi = p1.getLng() * metersPerDegress * Math.cos(p1.getLat() * radiansPerDegree);
                double yi = p1.getLat() * metersPerDegress;

                CaPoint p2 = points.get(j);
                double xj = p2.getLng() * metersPerDegress * Math.cos(p2.getLat() * radiansPerDegree);
                double yj = p2.getLat() * metersPerDegress;
                area += xi * yj - xj * yi;
            }
        }while(false);
        area = Math.abs(area / 2);
        return area;
    }

    /**
     * 计算多边形面积（支持内外环）
     * 二维数组格式：[[外环点], [内环1点], [内环2点], ...]
     * 总面积 = 外环面积 - 所有内环面积之和
     *
     * @param rings 多边形环列表，第一个是外环，后续是内环
     * @return 面积（平方米）
     */
    public static double calculatePolygonArea(List<List<CaPoint>> rings) {
        if (rings == null || rings.isEmpty()) {
            return 0.0;
        }

        double totalArea = 0.0;
        int n = rings.size();

        // 预先计算每个环的绝对面积和对应的 AWT Polygon 用于包含判断
        double[] ringAreas = new double[n];
        Polygon[] polygons = new Polygon[n];

        for (int i = 0; i < n; i++) {
            ringAreas[i] = planarPolygonAreaMeters(rings.get(i));
            polygons[i] = CreatePolygon(rings.get(i));
        }

        // 核心逻辑：判断每个环的“深度”（被多少个其他环包含）
        // 深度为偶数(0, 2...) => 是外环/岛屿 => 加面积
        // 深度为奇数(1, 3...) => 是洞/湖泊   => 减面积
        for (int i = 0; i < n; i++) {
            int depth = 0;
            // 取当前环的第一个点作为测试点
            CaPoint testPoint = rings.get(i).get(0);

            for (int j = 0; j < n; j++) {
                if (i == j) continue;
                // 判断 环i 是否在 环j 内部
                if (pointInPolygon(testPoint, polygons[j])) {
                    depth++;
                }
            }

            if (depth % 2 == 0) {
                totalArea += ringAreas[i];
            } else {
                totalArea -= ringAreas[i];
            }
        }

        return Math.max(0, totalArea);
    }

    /**
     * 【修复版】计算多边形总周长/总里程
     * 累加所有环（包括外环、内环、不相交环）的所有边长
     */
    public static double calculateTotalPerimeter(List<List<CaPoint>> rings) {
        if (rings == null || rings.isEmpty()) {
            return 0.0;
        }
        double totalLength = 0.0;
        for (List<CaPoint> ring : rings) {
            totalLength += calculateRingLength(ring);
        }
        return totalLength;
    }

    // 计算单个环的周长
    private static double calculateRingLength(List<CaPoint> points) {
        if (points == null || points.size() < 2) {
            return 0.0;
        }
        double length = 0.0;
        // 注意：通常多边形数据第一个点和最后一个点是相同的（闭合）。
        // 如果数据是闭合的，循环到 size-1 即可；如果不闭合，需要自己连线到起点。
        // 这里假设标准 GeoJSON/WKT 格式，首尾点相同。
        for (int i = 0; i < points.size() - 1; i++) {
            length += distanceMeters(points.get(i), points.get(i + 1));
        }
        return length;
    }

    // 两点间距离公式 (Haversine)
    private static double distanceMeters(CaPoint p1, CaPoint p2) {
        double lat1 = Math.toRadians(p1.getLat());
        double lat2 = Math.toRadians(p2.getLat());
        double lon1 = Math.toRadians(p1.getLng());
        double lon2 = Math.toRadians(p2.getLng());
        double a = lat1 - lat2;
        double b = lon1 - lon2;
        double s = 2 * Math.asin(Math.sqrt(Math.pow(Math.sin(a / 2), 2) +
                Math.cos(lat1) * Math.cos(lat2) * Math.pow(Math.sin(b / 2), 2)));
        return s * EQUATOR_RADIUS;
    }

    //计算两个多边形的相交部分面积
    public static double getInterArea(Polygon p1,Polygon p2)
    {
        // 使用Area类来处理多边形
        Area area1 = new Area(p1);
        Area area2 = new Area(p2);
        area1.intersect(area2); // 求交集
        return area1.getBounds2D().getWidth() * area1.getBounds2D().getHeight(); // 返回交集的面积
    }
    //创建多边形
    public static Polygon CreatePolygon(List<CaPoint> points)
    {
        Polygon polygon = new Polygon();
        if(points.isEmpty()) return polygon;
        for(CaPoint p : points)
        {
            polygon.addPoint(DEGREE_TO_STURN32(p.getLng()),DEGREE_TO_STURN32(p.getLat()));
        }
        CaPoint frist = points.get(0);
        polygon.addPoint(DEGREE_TO_STURN32(frist.getLng()),DEGREE_TO_STURN32(frist.getLat()));
        return polygon;
    }

    private static final org.locationtech.jts.geom.GeometryFactory GEOMETRY_FACTORY = new org.locationtech.jts.geom.GeometryFactory();
    /**
     * 根据坐标数组创建多边形（无内洞）
     * @param coords 顶点坐标数组（需闭合）
     * @return Polygon 对象
     */
    private static org.locationtech.jts.geom.Polygon createPolygonGeo(org.locationtech.jts.geom.Coordinate[] coords) {
        // 创建线性环（外环线）
        org.locationtech.jts.geom.LinearRing exteriorRing = GEOMETRY_FACTORY.createLinearRing(coords);
        // 创建多边形（第二个参数为内环线，无内洞则传null）
        return GEOMETRY_FACTORY.createPolygon(exteriorRing, null);
    }

    public  static org.locationtech.jts.geom.Point CreatePointGeo(CaPoint p)
    {
        org.locationtech.jts.geom.Coordinate p1 = new org.locationtech.jts.geom.Coordinate(p.getLng(), p.getLat());
        org.locationtech.jts.geom.Point newPoint = GEOMETRY_FACTORY.createPoint(p1);
        return newPoint;
    }

    public  static org.locationtech.jts.geom.Polygon CreatePolygonEx(List<CaPoint> points)
    {
        if(null == points || points.isEmpty()) return null;
        org.locationtech.jts.geom.Coordinate[] points1 = new org.locationtech.jts.geom.Coordinate[points.size()];
        for(int i = 0; i < points.size(); i++)
        {
            CaPoint p1 = points.get(i);
            points1[i] = new Coordinate(p1.getLng(),p1.getLat());
        }
        return createPolygonGeo(points1);
    }

    //获取多边形的最远长度1
    public static double longestDistance(List<CaPoint> inpoints) {
        // 先按照x坐标排序，这样可以减少计算距离时的复杂度
        int count = inpoints.size();
        if(count < 2) return 0.0;
        Map<Double,Double> hashMap1 = new HashMap<>();
        for(int i = 0; i < count-1;i++)
        {
            CaPoint p1 = inpoints.get(i);
            CaPoint p2 = inpoints.get(i+1);
            double lat1 = Math.toRadians(p1.getLat());
            double lat2 = Math.toRadians(p2.getLat());
            double lon1 = Math.toRadians(p1.getLng());
            double lon2 = Math.toRadians(p2.getLng());
            double a = lat1 - lat2;
            double b = lon1 - lon2;
            double s = 2 * Math.asin(Math.sqrt(Math.pow(Math.sin(a/2),2)+Math.cos(lat1) * Math.cos(lat2) * Math.pow(
                Math.sin(b/2), 2)));
            s = s * EQUATOR_RADIUS;
            hashMap1.put(s, s);
        }
        double lastKey = 0.0;
        for(Map.Entry<Double, Double> entry : hashMap1.entrySet())
        {
            if(entry.getValue() > lastKey) lastKey = entry.getValue();
        }
        return lastKey;
    }
    //计算两个点间的距离
    public static double distanceTo(Point org, Point other) {
        return Math.sqrt(Math.pow(org.x - other.x, 2) + Math.pow(org.y - other.y, 2));
    }
    //点是否在Pohylon里面
    public static boolean pointInPolygon(CaPoint point,Polygon p1)
    {
        boolean flag = false;
        do
        {
            //创建一个点
            Point2D tmpPoint = new Point2D.Double(DEGREE_TO_STURN32(point.getLng()), DEGREE_TO_STURN32(point.getLat()));
            flag = p1.contains(tmpPoint);
        }while(false);
        return flag;
    }
    //
    public static boolean pointInPolygoGeo(CaPoint point,org.locationtech.jts.geom.Geometry geo)
    {
        boolean flag = false;
        do
        {
            org.locationtech.jts.geom.Point curpoint = CreatePointGeo(point);
            if(null == curpoint) break;
            flag = geo.contains(curpoint);
        }while (false);
        return flag;
    }
}
