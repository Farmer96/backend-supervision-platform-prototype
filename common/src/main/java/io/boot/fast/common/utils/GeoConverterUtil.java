package io.boot.fast.common.utils;

/**
 * 坐标转换
 *
 * @author qq
 */
public class GeoConverterUtil {

    private static final double x_PI = 52.35987755982988D;
    private static final double PI = 3.141592653589793D;
    private static final double a = 6378245.0D;
    private static final double ee = 0.006693421622965943D;

    private GeoConverterUtil() {
    }

    public static Double[] BD09ToGCJ02(Double bd_lon, Double bd_lat) {
        double x = bd_lon - 0.0065D;
        double y = bd_lat - 0.006D;
        double z = Math.sqrt(x * x + y * y) - 2.0E-5D * Math.sin(y * x_PI);
        double theta = Math.atan2(y, x) - 3.0E-6D * Math.cos(x * x_PI);
        Double[] arr = new Double[]{z * Math.cos(theta), z * Math.sin(theta)};
        return arr;
    }

    public static Double[] GCJ02ToBD09(Double gcj_lon, Double gcj_lat) {
        double z = Math.sqrt(gcj_lon * gcj_lon + gcj_lat * gcj_lat) + 2.0E-5D * Math.sin(gcj_lat * x_PI);
        double theta = Math.atan2(gcj_lat, gcj_lon) + 3.0E-6D * Math.cos(gcj_lon * x_PI);
        Double[] arr = new Double[]{z * Math.cos(theta) + 0.0065D, z * Math.sin(theta) + 0.006D};
        return arr;
    }

    public static Double[] WGS84ToGCJ02(Double wgs_lon, Double wgs_lat) {
        if (outOfChina(wgs_lon, wgs_lat)) {
            return new Double[]{wgs_lon, wgs_lat};
        } else {
            double dlat = transformlat(wgs_lon - 105.0D, wgs_lat - 35.0D);
            double dlng = transformlng(wgs_lon - 105.0D, wgs_lat - 35.0D);
            double radlat = wgs_lat / 180.0D * PI;
            double magic = Math.sin(radlat);
            magic = 1.0D - ee * magic * magic;
            double sqrtmagic = Math.sqrt(magic);
            dlat = dlat * 180.0D / (a * (1.0D - ee) / (magic * sqrtmagic) * PI);
            dlng = dlng * 180.0D / (a / sqrtmagic * Math.cos(radlat) * PI);
            Double[] arr = new Double[]{wgs_lon + dlng, wgs_lat + dlat};
            return arr;
        }
    }

    public static Double[] GCJ02ToWGS84(Double gcj_lon, Double gcj_lat) {
        if (outOfChina(gcj_lon, gcj_lat)) {
            return new Double[]{gcj_lon, gcj_lat};
        } else {
            double dlat = transformlat(gcj_lon - 105.0D, gcj_lat - 35.0D);
            double dlng = transformlng(gcj_lon - 105.0D, gcj_lat - 35.0D);
            double radlat = gcj_lat / 180.0D * PI;
            double magic = Math.sin(radlat);
            magic = 1.0D - ee * magic * magic;
            double sqrtmagic = Math.sqrt(magic);
            dlat = dlat * 180.0D / (a * (1.0D - ee) / (magic * sqrtmagic) * PI);
            dlng = dlng * 180.0D / (a / sqrtmagic * Math.cos(radlat) * PI);
            double mglat = gcj_lat + dlat;
            double mglng = gcj_lon + dlng;
            return new Double[]{gcj_lon * 2.0D - mglng, gcj_lat * 2.0D - mglat};
        }
    }

    private static Double transformlat(double lng, double lat) {
        double ret = -100.0D + 2.0D * lng + 3.0D * lat + 0.2D * lat * lat + 0.1D * lng * lat + 0.2D * Math.sqrt(Math.abs(lng));
        ret += (20.0D * Math.sin(6.0D * lng * PI) + 20.0D * Math.sin(2.0D * lng * PI)) * 2.0D / 3.0D;
        ret += (20.0D * Math.sin(lat * PI) + 40.0D * Math.sin(lat / 3.0D * PI)) * 2.0D / 3.0D;
        ret += (160.0D * Math.sin(lat / 12.0D * PI) + 320.0D * Math.sin(lat * PI / 30.0D)) * 2.0D / 3.0D;
        return ret;
    }

    private static Double transformlng(double lng, double lat) {
        double ret = 300.0D + lng + 2.0D * lat + 0.1D * lng * lng + 0.1D * lng * lat + 0.1D * Math.sqrt(Math.abs(lng));
        ret += (20.0D * Math.sin(6.0D * lng * PI) + 20.0D * Math.sin(2.0D * lng * PI)) * 2.0D / 3.0D;
        ret += (20.0D * Math.sin(lng * PI) + 40.0D * Math.sin(lng / 3.0D * PI)) * 2.0D / 3.0D;
        ret += (150.0D * Math.sin(lng / 12.0D * PI) + 300.0D * Math.sin(lng / 30.0D * PI)) * 2.0D / 3.0D;
        return ret;
    }

    private static boolean outOfChina(Double lng, Double lat) {
        return lng < 72.004D || lng > 137.8347D || lat < 0.8293D || lat > 55.8271D;
    }

}
