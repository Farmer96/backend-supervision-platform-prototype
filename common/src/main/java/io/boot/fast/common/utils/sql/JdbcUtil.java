package io.boot.fast.common.utils.sql;

import io.boot.fast.common.extension.ThrowableFunction;
import lombok.extern.slf4j.Slf4j;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author qq on 2021/4/2
 */
@Slf4j
public class JdbcUtil {

    public static List<Map<String, Object>> executeQuery(DataSource dataSource, String sql) {
        return executeQuery(dataSource, sql, resultSet -> {
            final ResultSetMetaData metaData = resultSet.getMetaData();
            final int columnCount = metaData.getColumnCount();
            List<Map<String, Object>> list = new ArrayList<>();
            while (resultSet.next()) {
                Map<String, Object> map = new HashMap<>();
                for (int i = 1; i <= columnCount; i++) {
                    map.put(metaData.getColumnLabel(i), resultSet.getObject(i));
                }
                list.add(map);
            }
            return list;
        });
    }

    public static <T> T executeQuery(DataSource dataSource, String sql, ThrowableFunction<ResultSet, T> function) {
        final long begin = System.currentTimeMillis();
        try (Connection connection = dataSource.getConnection()) {
            try (Statement statement = connection.prepareStatement(sql)) {
                try (ResultSet resultSet = statement.executeQuery(sql)) {
                    log.debug(sql + "请求耗时：" + (System.currentTimeMillis() - begin) + "ms");
                    return function.apply(resultSet);
                }
            }
        } catch (Throwable e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    public static int executeUpdate(DataSource dataSource, String sql) throws Throwable {
        final long begin = System.currentTimeMillis();
        try (Connection connection = dataSource.getConnection()) {
            try (Statement statement = connection.createStatement()) {
                return statement.executeUpdate(sql);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw e;
        } finally {
            log.debug(sql + "请求耗时：" + (System.currentTimeMillis() - begin) + "ms");
        }
    }

    public static Object executeInsertReturnKey(DataSource dataSource, String sql) throws Throwable {
        if (!sql.toUpperCase().contains("INSERT")) {
            throw new IllegalArgumentException("sql must be insert");
        }
        final long begin = System.currentTimeMillis();
        try (Connection connection = dataSource.getConnection()) {
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate(sql, Statement.RETURN_GENERATED_KEYS);
                ResultSet keys = statement.getGeneratedKeys();
                if (keys != null) {
                    keys.next();
                    return keys.getObject(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw e;
        } finally {
            log.debug(sql + "请求耗时：" + (System.currentTimeMillis() - begin) + "ms");
        }
        return null;
    }

    public static void main(String[] args) {
        //do nothing
    }


}
