package com.api.autohttpf.core;

import com.api.autohttpf.common.utils.MysqlConnectionUtils;
import org.apache.log.Logger;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.HashMap;


public class TestMysqlHelp {
    private Logger logger = null;

    public TestMysqlHelp(String MysqlUrl, String MysqlUserName, String MysqlPass, Logger log) {
        logger = log;
        GetDBConnection(MysqlUrl, MysqlUserName, MysqlPass);
    }

    public void GetDBConnection(String mysqluel, String mysqlusername, String mysqlpass) {
        MysqlConnectionUtils.initDbResource(mysqluel, mysqlusername, mysqlpass);
    }

    // 更新Slaver状态
    public void UpdateSlaverStatus(String Slaverid, String status) {
        String UpdateSql = "update  slaver set status='" + status + "' where id=" + Slaverid;
        logger.info("获取数据库 更新Slaver状态结果完成  sql is...........: " + UpdateSql);
        try {
            logger.info("获取数据库 更新Slaver状态结果完成 result sql is...........: " + MysqlConnectionUtils.update(UpdateSql));
        } catch (Exception exception) {
            logger.info("获取数据库 更新Slaver状态结果完成 result sql is...........: " + exception.getMessage());
        }
    }

    // 更新计划批次场景状态
    public void UpdateBatchScene(String planid, String batchname, String sceneid, String status) {
        String UpdateSql = "update  executeplanbatch set status='" + status + "',memo='未找到执行引擎包'  where executeplanid=" + planid + " and sceneid=" + sceneid + " and batchname= '" + batchname + "'";
        logger.info("获取数据库 更新计划批次场景状态结果完成  sql is...........: " + UpdateSql);
        try {
            logger.info("获取数据库 更新计划批次场景状态结果完成 result sql is...........: " + MysqlConnectionUtils.update(UpdateSql));
        } catch (Exception exception) {
            logger.info("获取数据库 更新计划批次场景状态结果完成 result 异常...........: " + exception.getMessage());
        }
    }

    // 更新计划批次场景状态
    public void UpdateBatchSceneCheck(String planid, String batchname, String sceneid, String status) throws UnsupportedEncodingException {
        String decodedString = URLDecoder.decode("%E6%89%A7%E8%A1%8C%E5%BC%95%E6%93%8E%E5%8C%85%E5%B7%B2%E8%BF%87%E6%9C%9F", "UTF-8");
        String UpdateSql = "update  executeplanbatch set status='" + status + "',memo='" + decodedString + "'  where executeplanid=" + planid + " and sceneid=" + sceneid + " and batchname= '" + batchname + "'";
//        logger.info( "获取数据库 更新计划批次场景状态结果完成  sql is...........: " + UpdateSql);
        try {
            MysqlConnectionUtils.update(UpdateSql);
//            logger.info( "获取数据库 更新计划批次场景状态结果完成 result sql is...........: " + MysqlConnectionUtils.update(UpdateSql));
        } catch (Exception exception) {
            logger.info("获取数据库 更新计划批次场景状态结果完成 result 异常...........: " + exception.getMessage());
        }
    }

    //查询此计划下的批次调度是否已经全部完成，如果完成，刷新计划批次状态为finish
    public ArrayList<HashMap<String, String>> CheckTI() {
        ArrayList<HashMap<String, String>> result = new ArrayList<>();
        try {
            String sql = "select * from testti ";
//            logger.info("获取数据库 查询计划下的批次调度是否已经全部完成 result sql is...........: " + sql);
            result = MysqlConnectionUtils.query(sql);
        } catch (Exception e) {
            logger.info("获取数据库 查询计划下的批次调度是否已经全部完成异常...........: " + e.getMessage());
        }
        return result;
    }

    //查询此计划下的批次调度是否已经全部完成，如果完成，刷新计划批次状态为finish
    public void AddTI() {
        try {
            String sql = " INSERT INTO testti(create_time, lastmodify_time) VALUES (DATE_FORMAT(NOW(),'%Y-%m-%d %H:%i:%s'), DATE_FORMAT(NOW(),'%Y-%m-%d %H:%i:%s'))";
            logger.info("获取数据库 查询计划下的批次调度是否已经全部完成 result sql is...........: " + sql);
            MysqlConnectionUtils.update(sql);
        } catch (Exception e) {
            logger.info("获取数据库 查询计划下的批次调度是否已经全部完成异常...........: " + e.getMessage());
        }
    }

    public void UpdateTI() {
        try {
            String sql = "  UPDATE testti SET  lastmodify_time=DATE_FORMAT(NOW(),'%Y-%m-%d %H:%i:%s')";
            logger.info("获取数据库 查询计划下的批次调度是否已经全部完成 result sql is...........: " + sql);
            MysqlConnectionUtils.update(sql);
        } catch (Exception e) {
            logger.info("获取数据库 查询计划下的批次调度是否已经全部完成异常...........: " + e.getMessage());
        }
    }
}
