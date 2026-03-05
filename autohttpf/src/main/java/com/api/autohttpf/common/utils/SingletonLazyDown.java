package com.api.autohttpf.common.utils;

import com.api.autoengine.core.TestCore;
import com.api.autoengine.dto.RequestObject;
import org.apache.jmeter.protocol.java.sampler.JavaSamplerContext;
import org.apache.log.Logger;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class SingletonLazyDown {
    private static volatile SingletonLazyDown instance = null;

    private SingletonLazyDown() {
    }


    public static SingletonLazyDown getInstance(ConcurrentHashMap<String, List<String>> hashMap, JavaSamplerContext context, Logger getLogger, ConcurrentHashMap<String, RequestObject> requestObjectConcurrentHashMap) {
        getLogger.error("SingletonLazyDown start .........");
        if (instance == null) {
            synchronized (SingletonLazyDown.class) {
                if (instance == null) {
                    instance = new SingletonLazyDown();
                    getLogger.error("SingletonLazyDown start teardownTest.........");
                    String reportlogfolder = context.getParameter("reportlogfolder");
                    String batchid = context.getParameter("batchid");
                    String MysqlUrl = context.getParameter("mysqlurl");
                    String MysqlUserName = context.getParameter("mysqlusername");
                    String MysqlPass = context.getParameter("mysqlpassword");
                    String SlaverId = context.getParameter("slaverId");
                    String planid = context.getParameter("planid");
                    String SceneId = context.getParameter("sceneid");
                    String BatchName = context.getParameter("batchname");
                    String casereportfolder = context.getParameter("casereportfolder").replace("Autometer", " ");
                    TestCore Core = new TestCore(MysqlUrl, MysqlUserName, MysqlPass, getLogger);
                    if (SingletonLazy.isInitialdataflag()) {
                        WriteToFile(Core, hashMap, planid, SceneId, SlaverId, reportlogfolder, batchid, getLogger);
                        Core.updatebatchdispatchcasestatus(planid, SlaverId, SceneId, BatchName, "已完成");
                        ArrayList<HashMap<String, String>> result = Core.GetBatchByPBS(planid, BatchName, SceneId);
                        String Batchid = Core.getcaseValue("id", result);
                        Core.UpdateDispatchSceneStatus(planid, Batchid, SlaverId, SceneId, "已完成");
                        long nums = Core.PlanBatchSceneAllDipatchFinish(planid, Batchid, SceneId);
                        if (nums == 0) {
                            Core.UpdateBatch(Batchid, "已完成");
                            Core.UpdateplanConStatus(planid, "初始");
                            Core.SendMessageDingDing(planid, BatchName);
                            Core.SendMessageFeishu(planid, BatchName);
                            Core.SendMailByFinishPlanCase(planid, BatchName);
                        }
                        //
                        long end = new Date().getTime();
                        long starttime = SingletonLazy.time.getTime();
                        double costtime = (double) (end - starttime) / 1000;
                        try {
                            for (String caseid : requestObjectConcurrentHashMap.keySet()) {
                                String casename = requestObjectConcurrentHashMap.get(caseid).getCasename();
                                Core.genealperformacestaticsreport(casename, BatchName, planid, SceneId, batchid, SlaverId, caseid, casereportfolder, costtime, "");
                            }
                        } catch (Exception exception) {
                            getLogger.error("genealperformacestaticsreport error:" + exception.getMessage());
                        }
                    }
                    Core.UpdateSlaverStatus(SlaverId, "空闲");
                    getLogger.error("SingletonLazyDown finish teardownTest.........");
                }
            }
        }
        return instance;
    }


    private static void WriteToFile(TestCore Core, ConcurrentHashMap<String, List<String>> hashMap, String planid, String sceneid, String slaverid, String LogFolder, String batchid, Logger logger) {
        for (String caseid : hashMap.keySet()) {
            FileWriter fw = null;
            try {
                String LogFileName = planid + "-" + batchid + "-" + sceneid + "-" + slaverid + "-" + sceneid + "-" + caseid;
                String os = System.getProperty("os.name");
                String Filepath = "";
                if (os != null && os.toLowerCase().startsWith("windows")) {
                    Filepath = LogFolder + "\\" + LogFileName + ".txt";
                } else {
                    Filepath = LogFolder + "/" + LogFileName + ".txt";
                }
                fw = new FileWriter(Filepath, true);
                logger.info("列表写文件：       caseid： " + caseid + " 数量:" + hashMap.get(caseid).size());
                for (String res : hashMap.get(caseid)) {
                    logger.info("列表写文件：       caseid： " + caseid + " 内容:" + res);
                    fw.write(res);
                }
                Core.generalperformancelogfile(planid, caseid, slaverid, batchid, sceneid, LogFileName, "待处理");

            } catch (Exception ex) {
                logger.error("用例运行结束保存日志发生异常，请检查!" + ex.getMessage());
            } finally {
                if (null != fw) {
                    try {
                        fw.close();
                    } catch (IOException ex) {
                        logger.error("用例运行结束日志文件关闭发生异常，请检查!" + ex.getMessage());
                    }
                }
            }
        }
    }

}

